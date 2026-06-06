package com.sg.oamcp.demo.api.generation;

import java.util.Set;

/**
 * Picks a tool-name prefix for a generated MCP. User override wins; otherwise we slugify the spec's
 * {@code info.title} after dropping common stop-words ("api", "swagger", ...). New stop-word sets
 * or alternative slug rules slot in by replacing this bean — no edits needed elsewhere.
 */
public final class PrefixDeriver {

    private static final Set<String> STOPWORDS =
            Set.of("swagger", "openapi", "api", "the", "a", "an", "service", "rest", "spec");

    public String derive(String override, String specTitle) {
        if (override != null && !override.isBlank()) {
            return slugify(override) + "_";
        }
        if (specTitle == null || specTitle.isBlank()) {
            return "";
        }
        String slug = slugify(specTitle);
        return slug.isEmpty() ? "" : slug + "_";
    }

    private static String slugify(String s) {
        String[] words = s.toLowerCase().split("[^a-z0-9]+");
        for (String w : words) {
            if (w.isEmpty()) continue;
            if (STOPWORDS.contains(w)) continue;
            return w;
        }
        return "";
    }
}
