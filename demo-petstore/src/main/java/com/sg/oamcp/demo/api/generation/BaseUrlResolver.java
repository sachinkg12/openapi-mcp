package com.sg.oamcp.demo.api.generation;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;

/**
 * Picks the HTTP base URL the generated tools will call. User override wins; otherwise the first
 * absolute URL in the spec's {@code servers[]}. Returns {@code null} when nothing usable is present
 * so the caller can decide whether to use a fallback or refuse to generate. Relative server URLs in
 * the spec are ignored because we cannot resolve them without the spec's source URL.
 */
public final class BaseUrlResolver {

    public String resolve(String override, OpenAPI api) {
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        if (api != null && api.getServers() != null) {
            for (Server s : api.getServers()) {
                if (s == null) continue;
                String url = s.getUrl();
                if (url == null || url.isBlank()) continue;
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    return url;
                }
            }
        }
        return null;
    }
}
