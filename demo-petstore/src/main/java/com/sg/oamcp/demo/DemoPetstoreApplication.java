package com.sg.oamcp.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.demo.api.generation.GenerationResult;
import com.sg.oamcp.demo.api.generation.ToolGenerationService;
import com.sg.oamcp.demo.api.invoker.CallbackToolInvoker;
import com.sg.oamcp.demo.api.invoker.ToolInvoker;
import com.sg.oamcp.demo.api.mcpbridge.McpServerSyncListener;
import com.sg.oamcp.demo.api.registry.LiveToolRegistry;
import com.sg.oamcp.demo.api.spec.ClasspathSpecSource;
import com.sg.oamcp.demo.api.spec.SpecSource;
import com.sg.oamcp.errors.ErrorMappingChain;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.paramloc.ParameterLocationRegistry;
import com.sg.oamcp.server.config.OpenApiMcpProperties;
import io.modelcontextprotocol.server.McpSyncServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoPetstoreApplication {

    private static final Logger log = LoggerFactory.getLogger(DemoPetstoreApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(DemoPetstoreApplication.class, args);
    }

    @Bean
    @ConditionalOnMissingBean
    public SpecSource specSource() {
        return new ClasspathSpecSource("petstore-openapi.json", "application/json");
    }

    @Bean
    @ConditionalOnMissingBean
    public ToolGenerationService toolGenerationService(
            ParameterLocationRegistry parameterRegistry,
            AuthDecorator authDecorator,
            ErrorMappingChain errorChain,
            ObjectMapper objectMapper,
            OpenApiMcpProperties properties) {
        return new ToolGenerationService(
                parameterRegistry, authDecorator, errorChain, objectMapper, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public LiveToolRegistry liveToolRegistry(ToolGenerationService service) {
        // Seed the registry with the bundled spec so /api/tools is populated before the user
        // clicks Create MCP. Re-uses the same code path the user will hit.
        LiveToolRegistry registry = new LiveToolRegistry();
        GenerationResult seed =
                service.generate(new ToolGenerationService.Request(null, null, null, null));
        registry.replace(seed);
        log.info(
                "Seeded LiveToolRegistry with {} tools from {} (baseUrl: {})",
                seed.tools().size(),
                seed.specName(),
                seed.baseUrl());
        return registry;
    }

    @Bean
    @ConditionalOnMissingBean
    public ToolInvoker toolInvoker(LiveToolRegistry registry, ObjectMapper objectMapper) {
        return new CallbackToolInvoker(registry, objectMapper);
    }

    /**
     * Keeps the {@code /mcp} endpoint in sync with the dynamic UI registry. Whenever the user
     * regenerates from a new spec, this listener removes the old tools, adds the new ones, and
     * notifies connected MCP clients (Claude Desktop, Postman) so they re-fetch.
     */
    @Bean
    @ConditionalOnMissingBean
    public McpServerSyncListener mcpServerSyncListener(
            McpSyncServer mcpSyncServer, LiveToolRegistry registry) {
        return new McpServerSyncListener(mcpSyncServer, registry);
    }

    @Bean
    public CommandLineRunner toolListPrinter(LiveToolRegistry registry) {
        return args -> {
            log.info("=== Boot-time MCP tools ({}) ===", registry.tools().size());
            for (GeneratedTool t : registry.tools()) {
                log.info("  - {}: {}", t.name(), t.description());
            }
        };
    }
}
