package com.sg.oamcp.tools;

import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.model.HttpPlan;
import com.sg.oamcp.model.ParameterBinding;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builder: assembles a {@link GeneratedTool} field by field. */
public final class ToolDefinitionBuilder {

    private String name;
    private String description;
    private String httpMethod;
    private String pathTemplate;
    private final List<ParameterBinding> parameters = new ArrayList<>();

    public ToolDefinitionBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ToolDefinitionBuilder description(String description) {
        this.description = description;
        return this;
    }

    public ToolDefinitionBuilder httpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
        return this;
    }

    public ToolDefinitionBuilder pathTemplate(String pathTemplate) {
        this.pathTemplate = pathTemplate;
        return this;
    }

    public ToolDefinitionBuilder addParameter(ParameterBinding parameter) {
        this.parameters.add(parameter);
        return this;
    }

    public GeneratedTool build() {
        Map<String, Object> inputSchema = new LinkedHashMap<>();
        inputSchema.put("type", "object");

        Map<String, Object> properties = new LinkedHashMap<>();
        List<String> required = new ArrayList<>();
        for (ParameterBinding p : parameters) {
            properties.put(p.name(), p.jsonSchema());
            if (p.required()) {
                required.add(p.name());
            }
        }
        inputSchema.put("properties", properties);
        if (!required.isEmpty()) {
            inputSchema.put("required", required);
        }

        HttpPlan plan = new HttpPlan(httpMethod, pathTemplate, List.copyOf(parameters));
        return new GeneratedTool(name, description, inputSchema, plan);
    }
}
