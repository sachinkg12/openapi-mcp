package com.sg.oamcp.errors;

import java.util.Optional;

/**
 * Chain of Responsibility link. Returns a mapped error or empty to delegate to the next handler.
 */
public interface ErrorMappingHandler {

    Optional<McpError> map(HttpResponse response);
}
