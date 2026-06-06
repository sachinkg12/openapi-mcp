package com.sg.oamcp.server.config;

import com.sg.oamcp.auth.ApiKeyHeaderDecorator;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.auth.BearerTokenDecorator;
import com.sg.oamcp.auth.NoAuthDecorator;

/**
 * Factory that turns the configured auth properties into a concrete {@link AuthDecorator}. New auth
 * schemes register a new case here, no edits in tool callback code.
 */
public final class AuthDecoratorFactory {

    public AuthDecorator from(OpenApiMcpProperties.Auth auth) {
        if (auth == null) {
            return new NoAuthDecorator();
        }
        return switch (auth.getType() == null ? "none" : auth.getType().toLowerCase()) {
            case "bearer" -> new BearerTokenDecorator(auth::getBearerToken);
            case "api-key", "apikey" ->
                    new ApiKeyHeaderDecorator(
                            auth.getApiKeyHeader() == null ? "X-Api-Key" : auth.getApiKeyHeader(),
                            auth::getApiKeyValue);
            default -> new NoAuthDecorator();
        };
    }
}
