package com.sg.oamcp.auth;

import com.sg.oamcp.paramloc.HttpRequestSpec;
import java.util.function.Supplier;

/** Adds an Authorization: Bearer header. Token supplier is called per request. */
public final class BearerTokenDecorator implements AuthDecorator {

    private final Supplier<String> tokenSupplier;

    public BearerTokenDecorator(Supplier<String> tokenSupplier) {
        this.tokenSupplier = tokenSupplier;
    }

    @Override
    public void decorate(HttpRequestSpec request) {
        String token = tokenSupplier.get();
        if (token != null && !token.isBlank()) {
            request.headerValues().put("Authorization", "Bearer " + token);
        }
    }
}
