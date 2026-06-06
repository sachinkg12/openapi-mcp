package com.sg.oamcp;

import com.sg.oamcp.collisions.ToolNameDeduplicator;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.model.OperationView;
import com.sg.oamcp.naming.OperationIdNamingStrategy;
import com.sg.oamcp.naming.ToolNamingStrategy;
import com.sg.oamcp.naming.VerbPathNamingStrategy;
import com.sg.oamcp.parser.OpenApiSpecLoader;
import com.sg.oamcp.parser.OperationCollector;
import com.sg.oamcp.spec.NotDeprecatedSpec;
import com.sg.oamcp.spec.OperationSpecification;
import com.sg.oamcp.tools.OperationToToolAdapter;
import com.sg.oamcp.tools.SchemaToJsonSchemaAdapter;
import io.swagger.v3.oas.models.OpenAPI;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point that orchestrates the conversion pipeline. Composition only; every step is delegated
 * to a single-responsibility collaborator that can be swapped from the outside (OCP).
 */
public final class McpGenerator {

    private static final Logger log = LoggerFactory.getLogger(McpGenerator.class);

    private final OpenApiSpecLoader loader;
    private final OperationCollector collector;
    private final OperationSpecification filter;
    private final OperationToToolAdapter adapter;

    public McpGenerator(
            OpenApiSpecLoader loader,
            OperationCollector collector,
            OperationSpecification filter,
            OperationToToolAdapter adapter) {
        this.loader = loader;
        this.collector = collector;
        this.filter = filter;
        this.adapter = adapter;
    }

    public List<GeneratedTool> generate(String specLocation) {
        return runPipeline(loader.load(specLocation), specLocation);
    }

    /** Generate tools from an OpenAPI document already in memory (JSON or YAML). */
    public List<GeneratedTool> generateFromContents(String contents) {
        return runPipeline(loader.loadContents(contents), "(inline)");
    }

    /**
     * Generate tools from an already-parsed OpenAPI object. Callers that need to inspect spec
     * metadata (servers, info.title) before generation use this to avoid parsing twice.
     */
    public List<GeneratedTool> generateFromApi(OpenAPI api, String label) {
        return runPipeline(api, label);
    }

    private List<GeneratedTool> runPipeline(OpenAPI api, String label) {
        List<OperationView> all = collector.collect(api);
        adapter.beginGeneration();
        List<GeneratedTool> tools = new ArrayList<>(all.size());
        for (OperationView view : all) {
            if (!filter.isSatisfiedBy(view)) {
                continue;
            }
            tools.add(adapter.adapt(view));
        }
        log.info(
                "Generated {} MCP tools from {} operations in {}", tools.size(), all.size(), label);
        return tools;
    }

    /** Out of the box wiring with defaults; callers can replace any collaborator. */
    public static McpGenerator defaults() {
        ToolNamingStrategy naming = new OperationIdNamingStrategy(new VerbPathNamingStrategy());
        return new McpGenerator(
                new OpenApiSpecLoader(),
                new OperationCollector(),
                new NotDeprecatedSpec(),
                new OperationToToolAdapter(
                        naming, new SchemaToJsonSchemaAdapter(), new ToolNameDeduplicator()));
    }
}
