package com.sg.oamcp.auth;

import com.sg.oamcp.paramloc.HttpRequestSpec;
import java.util.List;

/** Applies a chain of {@link AuthDecorator}s in order. */
public final class CompositeAuthDecorator implements AuthDecorator {

    private final List<AuthDecorator> children;

    public CompositeAuthDecorator(List<AuthDecorator> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public void decorate(HttpRequestSpec request) {
        for (AuthDecorator d : children) {
            d.decorate(request);
        }
    }
}
