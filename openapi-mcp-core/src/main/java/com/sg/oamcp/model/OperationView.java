package com.sg.oamcp.model;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;

public record OperationView(String pathTemplate, PathItem.HttpMethod method, Operation operation) {

    public String httpMethod() {
        return method.name();
    }
}
