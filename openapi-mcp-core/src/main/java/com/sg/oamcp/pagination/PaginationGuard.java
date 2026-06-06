package com.sg.oamcp.pagination;

import com.sg.oamcp.model.ParameterBinding;
import com.sg.oamcp.model.ParameterLocation;
import java.util.List;
import java.util.Set;

/**
 * Heuristic: if the operation accepts no pagination-style query parameter, return a hint so the
 * caller can decide to add one to the generated input schema. Real life: agents that ask for
 * "everything" against an unpaginated endpoint blow up context budgets.
 */
public final class PaginationGuard {

    private static final Set<String> PAGE_PARAMS =
            Set.of("limit", "page", "pageSize", "offset", "cursor", "perPage");

    public boolean appearsPaginated(List<ParameterBinding> parameters) {
        for (ParameterBinding p : parameters) {
            if (p.location() == ParameterLocation.QUERY && PAGE_PARAMS.contains(p.name())) {
                return true;
            }
        }
        return false;
    }
}
