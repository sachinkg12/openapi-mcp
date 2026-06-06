package com.sg.oamcp.naming;

import com.sg.oamcp.model.OperationView;

/** Decorator that prefixes every generated name with a fixed string. */
public final class PrefixedNamingStrategy implements ToolNamingStrategy {

    private final String prefix;
    private final ToolNamingStrategy delegate;

    public PrefixedNamingStrategy(String prefix, ToolNamingStrategy delegate) {
        this.prefix = prefix;
        this.delegate = delegate;
    }

    @Override
    public String nameFor(OperationView view) {
        return prefix + delegate.nameFor(view);
    }
}
