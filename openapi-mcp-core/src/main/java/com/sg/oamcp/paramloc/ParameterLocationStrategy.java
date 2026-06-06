package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;

/** Strategy: applies a single parameter value to an outbound {@link HttpRequestSpec}. */
public interface ParameterLocationStrategy {

    ParameterLocation handles();

    void apply(HttpRequestSpec request, String parameterName, Object value);
}
