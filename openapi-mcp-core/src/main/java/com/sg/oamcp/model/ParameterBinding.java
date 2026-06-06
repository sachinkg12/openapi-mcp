package com.sg.oamcp.model;

import java.util.Map;

public record ParameterBinding(
        String name,
        ParameterLocation location,
        boolean required,
        Map<String, Object> jsonSchema) {}
