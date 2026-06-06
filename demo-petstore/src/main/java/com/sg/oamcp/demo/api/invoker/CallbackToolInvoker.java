package com.sg.oamcp.demo.api.invoker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.demo.api.dto.InvokeResultDto;
import com.sg.oamcp.demo.api.registry.LiveToolRegistry;
import java.util.Map;
import org.springframework.ai.tool.ToolCallback;

/**
 * Resolves the tool name against the {@link LiveToolRegistry} so calls always hit the latest set.
 */
public final class CallbackToolInvoker implements ToolInvoker {

    private final LiveToolRegistry registry;
    private final ObjectMapper objectMapper;

    public CallbackToolInvoker(LiveToolRegistry registry, ObjectMapper objectMapper) {
        this.registry = registry;
        this.objectMapper = objectMapper;
    }

    @Override
    public InvokeResultDto invoke(String toolName, Map<String, Object> arguments) {
        ToolCallback callback = registry.callback(toolName);
        if (callback == null) {
            return InvokeResultDto.error(
                    "TOOL_NOT_FOUND", "No tool named " + toolName, null, "", 0);
        }
        String argsJson;
        try {
            argsJson = objectMapper.writeValueAsString(arguments == null ? Map.of() : arguments);
        } catch (Exception e) {
            return InvokeResultDto.error(
                    "BAD_ARGUMENTS",
                    "Could not serialize arguments: " + e.getMessage(),
                    null,
                    "",
                    0);
        }

        long start = System.nanoTime();
        String result = callback.call(argsJson);
        long durationMs = (System.nanoTime() - start) / 1_000_000L;

        return classify(result, durationMs);
    }

    private InvokeResultDto classify(String result, long durationMs) {
        if (result == null || result.isBlank()) {
            return InvokeResultDto.success("", durationMs);
        }
        try {
            JsonNode root = objectMapper.readTree(result);
            JsonNode err = root.get("error");
            if (err != null && err.isObject() && err.has("code")) {
                return InvokeResultDto.error(
                        err.path("code").asText(""),
                        err.path("message").asText(""),
                        err.has("httpStatus") ? err.get("httpStatus").asInt() : null,
                        err.path("backendBody").asText(""),
                        durationMs);
            }
        } catch (Exception ignored) {
            // not JSON, treat as a success payload
        }
        return InvokeResultDto.success(result, durationMs);
    }
}
