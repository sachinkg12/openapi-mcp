package com.sg.oamcp.errors;

import java.util.Optional;

public final class RateLimitErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        if (response.status() == 429) {
            return Optional.of(
                    new McpError("RATE_LIMITED", "Backend rate limit hit", 429, response.body()));
        }
        return Optional.empty();
    }
}
