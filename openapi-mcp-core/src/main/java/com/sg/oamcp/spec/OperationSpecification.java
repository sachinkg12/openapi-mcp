package com.sg.oamcp.spec;

import com.sg.oamcp.model.OperationView;

/** Specification pattern: predicate on whether an operation should be exposed as a tool. */
public interface OperationSpecification {

    boolean isSatisfiedBy(OperationView view);
}
