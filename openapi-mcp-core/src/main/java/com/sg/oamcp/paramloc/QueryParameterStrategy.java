package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;

public final class QueryParameterStrategy implements ParameterLocationStrategy {

    @Override
    public ParameterLocation handles() {
        return ParameterLocation.QUERY;
    }

    @Override
    public void apply(HttpRequestSpec request, String parameterName, Object value) {
        if (value == null) {
            return;
        }
        request.queryValues().put(parameterName, String.valueOf(value));
    }
}
