package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;

public final class PathParameterStrategy implements ParameterLocationStrategy {

    @Override
    public ParameterLocation handles() {
        return ParameterLocation.PATH;
    }

    @Override
    public void apply(HttpRequestSpec request, String parameterName, Object value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "Path parameter '" + parameterName + "' is required");
        }
        request.pathValues().put(parameterName, String.valueOf(value));
    }
}
