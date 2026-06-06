package com.sg.oamcp.demo.api.dto;

import java.util.List;

public record GenerateResultDto(
        List<ToolDto> tools,
        int operationCount,
        int toolCount,
        long durationMs,
        String specName,
        String prefix,
        String baseUrl) {}
