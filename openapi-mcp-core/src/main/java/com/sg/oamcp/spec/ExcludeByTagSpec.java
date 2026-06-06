package com.sg.oamcp.spec;

import com.sg.oamcp.model.OperationView;
import java.util.List;
import java.util.Set;

/** Skips operations that carry any of the excluded tags. */
public final class ExcludeByTagSpec implements OperationSpecification {

    private final Set<String> excludedTags;

    public ExcludeByTagSpec(Set<String> excludedTags) {
        this.excludedTags = Set.copyOf(excludedTags);
    }

    @Override
    public boolean isSatisfiedBy(OperationView view) {
        List<String> tags = view.operation().getTags();
        if (tags == null) {
            return true;
        }
        for (String t : tags) {
            if (excludedTags.contains(t)) {
                return false;
            }
        }
        return true;
    }
}
