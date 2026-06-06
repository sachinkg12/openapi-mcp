package com.sg.oamcp.tools;

import com.sg.oamcp.collisions.ToolNameDeduplicator;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.model.OperationView;
import com.sg.oamcp.model.ParameterBinding;
import com.sg.oamcp.model.ParameterLocation;
import com.sg.oamcp.naming.ToolNamingStrategy;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Adapter pattern. Converts an OpenAPI {@link OperationView} into a {@link GeneratedTool} using the
 * configured naming strategy, schema adapter, and name deduplicator.
 */
public final class OperationToToolAdapter {

    private final ToolNamingStrategy namingStrategy;
    private final SchemaToJsonSchemaAdapter schemaAdapter;
    private final ToolNameDeduplicator deduplicator;

    public OperationToToolAdapter(
            ToolNamingStrategy namingStrategy,
            SchemaToJsonSchemaAdapter schemaAdapter,
            ToolNameDeduplicator deduplicator) {
        this.namingStrategy = namingStrategy;
        this.schemaAdapter = schemaAdapter;
        this.deduplicator = deduplicator;
    }

    /** Called by {@code McpGenerator} at the start of each generation so dedup state is fresh. */
    public void beginGeneration() {
        deduplicator.reset();
    }

    public GeneratedTool adapt(OperationView view) {
        Operation operation = view.operation();
        String rawName = namingStrategy.nameFor(view);
        String uniqueName = deduplicator.unique(rawName);

        ToolDefinitionBuilder builder =
                new ToolDefinitionBuilder()
                        .name(uniqueName)
                        .description(describe(operation))
                        .httpMethod(view.httpMethod())
                        .pathTemplate(view.pathTemplate());

        List<Parameter> declared = operation.getParameters();
        if (declared != null) {
            for (Parameter p : declared) {
                builder.addParameter(toBinding(p));
            }
        }

        RequestBody body = operation.getRequestBody();
        if (body != null && body.getContent() != null) {
            MediaType json = body.getContent().get("application/json");
            if (json != null) {
                Map<String, Object> schema = schemaAdapter.adapt(json.getSchema());
                boolean required = Boolean.TRUE.equals(body.getRequired());
                builder.addParameter(
                        new ParameterBinding("body", ParameterLocation.BODY, required, schema));
            }
        }

        return builder.build();
    }

    private String describe(Operation operation) {
        if (operation.getSummary() != null && !operation.getSummary().isBlank()) {
            return operation.getSummary();
        }
        return Objects.toString(operation.getDescription(), "");
    }

    private ParameterBinding toBinding(Parameter p) {
        ParameterLocation location =
                switch (p.getIn()) {
                    case "query" -> ParameterLocation.QUERY;
                    case "path" -> ParameterLocation.PATH;
                    case "header" -> ParameterLocation.HEADER;
                    default -> ParameterLocation.QUERY;
                };
        Schema<?> schema = p.getSchema();
        Map<String, Object> jsonSchema = schemaAdapter.adapt(schema);
        boolean required =
                Boolean.TRUE.equals(p.getRequired()) || location == ParameterLocation.PATH;
        return new ParameterBinding(p.getName(), location, required, jsonSchema);
    }
}
