package com.sg.oamcp.errors;

import java.util.Optional;

public final class ValidationErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        int s = response.status();
        if (s == 400 || s == 422) {
            return Optional.of(
                    new McpError(
                            "VALIDATION_FAILED",
                            "Backend rejected the parameters",
                            s,
                            response.body()));
        }
        return Optional.empty();
    }
}
