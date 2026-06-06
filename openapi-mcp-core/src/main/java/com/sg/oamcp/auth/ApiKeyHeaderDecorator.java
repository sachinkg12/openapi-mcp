package com.sg.oamcp.auth;

import com.sg.oamcp.paramloc.HttpRequestSpec;
import java.util.function.Supplier;

/** Adds a configurable header name with the API key value. */
public final class ApiKeyHeaderDecorator implements AuthDecorator {

    private final String headerName;
    private final Supplier<String> keySupplier;

    public ApiKeyHeaderDecorator(String headerName, Supplier<String> keySupplier) {
        this.headerName = headerName;
        this.keySupplier = keySupplier;
    }

    @Override
    public void decorate(HttpRequestSpec request) {
        String key = keySupplier.get();
        if (key != null && !key.isBlank()) {
            request.headerValues().put(headerName, key);
        }
    }
}
