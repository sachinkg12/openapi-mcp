package com.sg.oamcp.spec;

import com.sg.oamcp.model.OperationView;
import java.util.Set;

/** Keeps only side-effect-free HTTP methods. Useful for read-only MCP servers. */
public final class SafeMethodsOnlySpec implements OperationSpecification {

    private static final Set<String> SAFE = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    public boolean isSatisfiedBy(OperationView view) {
        return SAFE.contains(view.httpMethod());
    }
}
