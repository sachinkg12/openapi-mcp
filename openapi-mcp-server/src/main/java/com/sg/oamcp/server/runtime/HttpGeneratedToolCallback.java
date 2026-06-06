package com.sg.oamcp.server.runtime;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.errors.ErrorMappingChain;
import com.sg.oamcp.errors.HttpResponse;
import com.sg.oamcp.errors.McpError;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.model.ParameterBinding;
import com.sg.oamcp.paramloc.HttpRequestSpec;
import com.sg.oamcp.paramloc.ParameterLocationRegistry;
import com.sg.oamcp.paramloc.ParameterLocationStrategy;
import com.sg.oamcp.server.http.HttpBackendInvoker;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

/**
 * Template Method tool callback. Each generated MCP tool is one instance. The execute pipeline is
 * fixed (parse, bind parameters, decorate auth, invoke, map errors). Each step is delegated to a
 * single-responsibility collaborator that can be replaced from the outside.
 */
public final class HttpGeneratedToolCallback implements ToolCallback {

    private static final Logger log = LoggerFactory.getLogger(HttpGeneratedToolCallback.class);

    private final GeneratedTool tool;
    private final ToolDefinition definition;
    private final ParameterLocationRegistry parameterRegistry;
    private final AuthDecorator authDecorator;
    private final HttpBackendInvoker backendInvoker;
    private final ErrorMappingChain errorChain;
    private final ObjectMapper objectMapper;

    public HttpGeneratedToolCallback(
            GeneratedTool tool,
            ParameterLocationRegistry parameterRegistry,
            AuthDecorator authDecorator,
            HttpBackendInvoker backendInvoker,
            ErrorMappingChain errorChain,
            ObjectMapper objectMapper) {
        this.tool = tool;
        this.parameterRegistry = parameterRegistry;
        this.authDecorator = authDecorator;
        this.backendInvoker = backendInvoker;
        this.errorChain = errorChain;
        this.objectMapper = objectMapper;
        this.definition =
                ToolDefinition.builder()
                        .name(tool.name())
                        .description(tool.description() == null ? "" : tool.description())
                        .inputSchema(serializeSchema(tool.inputSchema(), objectMapper))
                        .build();
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return definition;
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return ToolMetadata.builder().returnDirect(false).build();
    }

    @Override
    public String call(String toolInput) {
        return call(toolInput, null);
    }

    @Override
    public String call(String toolInput, ToolContext context) {
        try {
            Map<String, Object> args = parseArgs(toolInput);
            HttpRequestSpec request =
                    new HttpRequestSpec(
                            tool.httpPlan().httpMethod(), tool.httpPlan().pathTemplate());
            bindParameters(args, request);
            authDecorator.decorate(request);
            HttpResponse response = backendInvoker.invoke(request);
            Optional<McpError> err = errorChain.map(response);
            if (err.isPresent()) {
                log.info("Tool {} -> error {}", tool.name(), err.get().code());
                return err.get().toJson();
            }
            return response.body();
        } catch (RuntimeException e) {
            log.warn("Tool {} threw {}", tool.name(), e.toString());
            McpError err = new McpError("TOOL_INVOCATION_ERROR", e.getMessage(), 0, "");
            return err.toJson();
        }
    }

    private Map<String, Object> parseArgs(String toolInput) {
        if (toolInput == null || toolInput.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(toolInput, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Tool input was not valid JSON: " + e.getMessage(), e);
        }
    }

    private void bindParameters(Map<String, Object> args, HttpRequestSpec request) {
        for (ParameterBinding binding : tool.httpPlan().parameters()) {
            Object value = args.get(binding.name());
            if (value == null && binding.required()) {
                throw new IllegalArgumentException("Missing required parameter: " + binding.name());
            }
            ParameterLocationStrategy strategy = parameterRegistry.strategyFor(binding.location());
            strategy.apply(request, binding.name(), value);
        }
    }

    private static String serializeSchema(Map<String, Object> schema, ObjectMapper mapper) {
        try {
            return mapper.writeValueAsString(schema);
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize input schema", e);
        }
    }
}
