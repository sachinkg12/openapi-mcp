package com.sg.oamcp.auth;

import com.sg.oamcp.paramloc.HttpRequestSpec;

/** Null object. Useful default for unauthenticated demo backends like petstore3. */
public final class NoAuthDecorator implements AuthDecorator {

    @Override
    public void decorate(HttpRequestSpec request) {}
}
