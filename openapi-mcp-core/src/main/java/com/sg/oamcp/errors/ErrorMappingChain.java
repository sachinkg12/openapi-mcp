package com.sg.oamcp.errors;

import java.util.List;
import java.util.Optional;

/** Iterates over {@link ErrorMappingHandler}s and returns the first non-empty result. */
public final class ErrorMappingChain {

    private final List<ErrorMappingHandler> handlers;

    public ErrorMappingChain(List<ErrorMappingHandler> handlers) {
        this.handlers = List.copyOf(handlers);
    }

    public Optional<McpError> map(HttpResponse response) {
        if (response.isSuccess()) {
            return Optional.empty();
        }
        for (ErrorMappingHandler h : handlers) {
            Optional<McpError> mapped = h.map(response);
            if (mapped.isPresent()) {
                return mapped;
            }
        }
        return Optional.of(
                new McpError(
                        "UNEXPECTED_STATUS",
                        "Unmapped non-2xx response",
                        response.status(),
                        response.body()));
    }

    public static ErrorMappingChain defaults() {
        return new ErrorMappingChain(
                List.of(
                        new ValidationErrorHandler(),
                        new UnauthorizedErrorHandler(),
                        new NotFoundErrorHandler(),
                        new RateLimitErrorHandler(),
                        new ServerErrorHandler(),
                        new DefaultErrorHandler()));
    }
}
