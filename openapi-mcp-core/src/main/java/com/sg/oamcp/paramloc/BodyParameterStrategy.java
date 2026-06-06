package com.sg.oamcp.paramloc;

import com.sg.oamcp.model.ParameterLocation;

public final class BodyParameterStrategy implements ParameterLocationStrategy {

    @Override
    public ParameterLocation handles() {
        return ParameterLocation.BODY;
    }

    @Override
    public void apply(HttpRequestSpec request, String parameterName, Object value) {
        request.setBody(value);
    }
}
