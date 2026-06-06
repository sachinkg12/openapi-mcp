package com.sg.oamcp.auth;

import com.sg.oamcp.paramloc.HttpRequestSpec;

/** Decorator: enriches a request with credentials. Composable. */
public interface AuthDecorator {

    void decorate(HttpRequestSpec request);
}
