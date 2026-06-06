package com.sg.oamcp.demo.api.dto;

/**
 * Body for {@code POST /api/generate}. Every field is optional; nulls/blanks trigger defaults:
 * blank {@code spec} falls back to the bundled OpenAPI document, blank {@code prefix} derives one
 * from the spec's title, and blank {@code baseUrl} pulls the first absolute URL out of {@code
 * servers[]} (with a final fallback to {@code openapi-mcp.base-url}).
 */
public record GenerateRequest(String spec, String specName, String prefix, String baseUrl) {}
