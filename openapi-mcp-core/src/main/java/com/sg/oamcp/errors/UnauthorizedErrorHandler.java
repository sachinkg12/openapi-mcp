package com.sg.oamcp.errors;

import java.util.Optional;

public final class UnauthorizedErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        int s = response.status();
        if (s == 401) {
            return Optional.of(
                    new McpError(
                            "UNAUTHENTICATED",
                            "Authentication credentials missing or invalid",
                            s,
                            response.body()));
        }
        if (s == 403) {
            return Optional.of(
                    new McpError(
                            "FORBIDDEN",
                            "Credentials valid but the operation is not permitted",
                            s,
                            response.body()));
        }
        return Optional.empty();
    }
}
