package com.sg.oamcp.errors;

import java.util.Optional;

/** Catch-all. Runs last in the chain. */
public final class DefaultErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        if (response.isSuccess()) {
            return Optional.empty();
        }
        return Optional.of(
                new McpError(
                        "UNEXPECTED_STATUS",
                        "Unmapped non-2xx response",
                        response.status(),
                        response.body()));
    }
}
