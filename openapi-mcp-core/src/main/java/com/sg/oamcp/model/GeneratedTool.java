package com.sg.oamcp.model;

import java.util.Map;

public record GeneratedTool(
        String name, String description, Map<String, Object> inputSchema, HttpPlan httpPlan) {}
