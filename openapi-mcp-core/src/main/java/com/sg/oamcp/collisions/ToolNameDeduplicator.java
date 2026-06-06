package com.sg.oamcp.collisions;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks names seen so far and returns a unique variant by appending _N when needed. State is
 * per-generation; {@link #reset()} is called by the orchestrator at the start of each {@code
 * McpGenerator.generate(...)} call so repeated runs produce identical names.
 */
public final class ToolNameDeduplicator {

    private final Map<String, Integer> counts = new HashMap<>();

    public String unique(String proposed) {
        Integer seen = counts.get(proposed);
        if (seen == null) {
            counts.put(proposed, 1);
            return proposed;
        }
        int next = seen + 1;
        counts.put(proposed, next);
        return proposed + "_" + next;
    }

    public void reset() {
        counts.clear();
    }
}
