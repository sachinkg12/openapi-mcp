package com.sg.oamcp.model;

import java.util.List;

public record HttpPlan(String httpMethod, String pathTemplate, List<ParameterBinding> parameters) {}
