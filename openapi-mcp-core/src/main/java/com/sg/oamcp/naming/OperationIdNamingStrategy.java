package com.sg.oamcp.naming;

import com.sg.oamcp.model.OperationView;

/** Uses operationId verbatim if present, otherwise falls back to verb+path. */
public final class OperationIdNamingStrategy implements ToolNamingStrategy {

    private final ToolNamingStrategy fallback;

    public OperationIdNamingStrategy(ToolNamingStrategy fallback) {
        this.fallback = fallback;
    }

    @Override
    public String nameFor(OperationView view) {
        String id = view.operation().getOperationId();
        if (id == null || id.isBlank()) {
            return fallback.nameFor(view);
        }
        return sanitize(id);
    }

    static String sanitize(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_' || c == '-') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }
}
