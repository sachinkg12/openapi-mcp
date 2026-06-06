package com.sg.oamcp.spec;

import com.sg.oamcp.model.OperationView;
import java.util.List;

/** Logical AND over a list of specifications. */
public final class CompositeSpec implements OperationSpecification {

    private final List<OperationSpecification> children;

    public CompositeSpec(List<OperationSpecification> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean isSatisfiedBy(OperationView view) {
        for (OperationSpecification s : children) {
            if (!s.isSatisfiedBy(view)) {
                return false;
            }
        }
        return true;
    }
}
