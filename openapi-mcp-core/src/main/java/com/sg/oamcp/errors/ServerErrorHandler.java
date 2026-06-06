package com.sg.oamcp.errors;

import java.util.Optional;

public final class ServerErrorHandler implements ErrorMappingHandler {

    @Override
    public Optional<McpError> map(HttpResponse response) {
        int s = response.status();
        if (s >= 500 && s <= 599) {
            return Optional.of(
                    new McpError(
                            "BACKEND_ERROR",
                            "Backend returned a server error",
                            s,
                            response.body()));
        }
        return Optional.empty();
    }
}
