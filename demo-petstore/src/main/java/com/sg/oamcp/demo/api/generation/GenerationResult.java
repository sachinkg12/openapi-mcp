package com.sg.oamcp.demo.api.generation;

import com.sg.oamcp.model.GeneratedTool;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.ToolCallback;

/**
 * The outcome of a per-spec generation. Holds the live tool list, the executable callbacks bound to
 * the right backend, plus the metadata the UI surfaces to the user.
 */
public record GenerationResult(
        List<GeneratedTool> tools,
        Map<String, ToolCallback> callbacks,
        String baseUrl,
        String prefix,
        String specName,
        long durationMs) {}
