package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;

public final class HeaderParameterStrategy implements ParameterLocationStrategy {

    @Override
    public ParameterLocation handles() {
        return ParameterLocation.HEADER;
    }

    @Override
    public void apply(HttpRequestSpec request, String parameterName, Object value) {
        if (value == null) {
            return;
        }
        request.headerValues().put(parameterName, String.valueOf(value));
    }
}
