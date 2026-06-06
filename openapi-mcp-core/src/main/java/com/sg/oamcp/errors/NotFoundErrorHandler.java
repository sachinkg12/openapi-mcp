package com.sg.oamcp.errors;

import java.util.Optional;

public final class NotFoundErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        if (response.status() == 404) {
            return Optional.of(
                    new McpError("NOT_FOUND", "Resource not found", 404, response.body()));
        }
        return Optional.empty();
    }
}
