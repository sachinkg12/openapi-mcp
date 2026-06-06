package com.sg.oamcp.demo.api.generation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.McpGenerator;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.collisions.ToolNameDeduplicator;
import com.sg.oamcp.errors.ErrorMappingChain;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.naming.OperationIdNamingStrategy;
import com.sg.oamcp.naming.PrefixedNamingStrategy;
import com.sg.oamcp.naming.ToolNamingStrategy;
import com.sg.oamcp.naming.VerbPathNamingStrategy;
import com.sg.oamcp.paramloc.ParameterLocationRegistry;
import com.sg.oamcp.parser.OpenApiSpecLoader;
import com.sg.oamcp.parser.OperationCollector;
import com.sg.oamcp.server.config.OpenApiMcpProperties;
import com.sg.oamcp.server.http.HttpBackendInvoker;
import com.sg.oamcp.server.registry.GeneratedToolFactory;
import com.sg.oamcp.spec.NotDeprecatedSpec;
import com.sg.oamcp.tools.OperationToToolAdapter;
import com.sg.oamcp.tools.SchemaToJsonSchemaAdapter;
import io.swagger.v3.oas.models.OpenAPI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Builds a fresh per-spec generation pipeline: derives the prefix from {@code info.title} (or a
 * user override), resolves the backend base URL from {@code servers[]} (or a user override), and
 * wraps each generated tool in a callback bound to the right backend. The library's auto-config
 * keeps the boot-time MCP server on the bundled spec; this service drives the demo's dynamic path.
 */
public final class ToolGenerationService {

    private final OpenApiSpecLoader loader;
    private final PrefixDeriver prefixDeriver;
    private final BaseUrlResolver baseUrlResolver;
    private final ParameterLocationRegistry parameterRegistry;
    private final AuthDecorator authDecorator;
    private final ErrorMappingChain errorChain;
    private final ObjectMapper objectMapper;
    private final OpenApiMcpProperties bootProperties;

    public ToolGenerationService(
            ParameterLocationRegistry parameterRegistry,
            AuthDecorator authDecorator,
            ErrorMappingChain errorChain,
            ObjectMapper objectMapper,
            OpenApiMcpProperties bootProperties) {
        this.loader = new OpenApiSpecLoader();
        this.prefixDeriver = new PrefixDeriver();
        this.baseUrlResolver = new BaseUrlResolver();
        this.parameterRegistry = parameterRegistry;
        this.authDecorator = authDecorator;
        this.errorChain = errorChain;
        this.objectMapper = objectMapper;
        this.bootProperties = bootProperties;
    }

    public GenerationResult generate(Request req) {
        long t0 = System.nanoTime();
        boolean inline = req.specContents() != null && !req.specContents().isBlank();

        OpenAPI api =
                inline
                        ? loader.loadContents(req.specContents())
                        : loader.load(bootProperties.getSpecLocation());

        String specTitle = api.getInfo() == null ? null : api.getInfo().getTitle();
        String prefix = prefixDeriver.derive(req.prefixOverride(), specTitle);
        String baseUrl = baseUrlResolver.resolve(req.baseUrlOverride(), api);
        if (baseUrl == null) {
            if (inline) {
                throw new IllegalArgumentException(
                        "This spec has no absolute servers[] entry. Fill in the Backend base URL"
                                + " field (e.g. https://api.example.com) and try again.");
            }
            // Bundled spec path: fall back to the application's configured base URL.
            baseUrl = bootProperties.getBaseUrl();
            if (baseUrl == null || baseUrl.isBlank()) {
                throw new IllegalArgumentException(
                        "openapi-mcp.base-url is not configured and the bundled spec has no"
                                + " absolute servers[] entry. Cannot determine a backend URL.");
            }
        }

        ToolNamingStrategy naming = buildNamingStrategy(prefix);
        McpGenerator generator = buildGenerator(naming);
        List<GeneratedTool> tools =
                generator.generateFromApi(
                        api, inline ? "(inline)" : bootProperties.getSpecLocation());

        WebClient webClient =
                WebClient.builder()
                        .baseUrl(baseUrl)
                        // Spring's default 256 KB in-memory cap rejects real-world JSON payloads
                        // (PokeAPI's pokemon endpoint is >256 KB). Bump to 16 MB.
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                        .build();
        GeneratedToolFactory factory =
                new GeneratedToolFactory(
                        parameterRegistry,
                        authDecorator,
                        new HttpBackendInvoker(webClient),
                        errorChain,
                        objectMapper);

        Map<String, ToolCallback> callbacks = new HashMap<>(tools.size());
        for (GeneratedTool t : tools) {
            callbacks.put(t.name(), factory.wrap(t));
        }

        long durationMs = (System.nanoTime() - t0) / 1_000_000L;
        String specName =
                req.specName() != null && !req.specName().isBlank()
                        ? req.specName()
                        : inline ? "(inline)" : bootProperties.getSpecLocation();

        return new GenerationResult(tools, callbacks, baseUrl, prefix, specName, durationMs);
    }

    private static ToolNamingStrategy buildNamingStrategy(String prefix) {
        ToolNamingStrategy base = new OperationIdNamingStrategy(new VerbPathNamingStrategy());
        if (prefix == null || prefix.isBlank()) {
            return base;
        }
        return new PrefixedNamingStrategy(prefix, base);
    }

    private McpGenerator buildGenerator(ToolNamingStrategy naming) {
        // Fresh adapter + deduplicator per generation so dedup state stays per-call. Collectors
        // and the spec filter are stateless and can be re-instantiated cheaply.
        OperationToToolAdapter adapter =
                new OperationToToolAdapter(
                        naming, new SchemaToJsonSchemaAdapter(), new ToolNameDeduplicator());
        return new McpGenerator(loader, new OperationCollector(), new NotDeprecatedSpec(), adapter);
    }

    /**
     * Inputs to {@link #generate(Request)}. All fields optional; nulls trigger sensible defaults.
     */
    public record Request(
            String specContents, String specName, String prefixOverride, String baseUrlOverride) {}
}
