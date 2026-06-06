package com.sg.oamcp.spec;

import com.sg.oamcp.model.OperationView;

/** Skips operations marked deprecated. */
public final class NotDeprecatedSpec implements OperationSpecification {

    @Override
    public boolean isSatisfiedBy(OperationView view) {
        Boolean deprecated = view.operation().getDeprecated();
        return deprecated == null || !deprecated;
    }
}
