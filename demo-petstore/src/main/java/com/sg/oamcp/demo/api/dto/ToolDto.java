package com.sg.oamcp.demo.api.dto;

import java.util.Map;

public record ToolDto(
        String name,
        String description,
        String httpMethod,
        String pathTemplate,
        Map<String, Object> inputSchema) {}
