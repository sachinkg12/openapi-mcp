package com.sg.oamcp.naming;

import com.sg.oamcp.model.OperationView;

/** Synthesises a name from the HTTP verb and path template. Used as a fallback. */
public final class VerbPathNamingStrategy implements ToolNamingStrategy {

    @Override
    public String nameFor(OperationView view) {
        String verb = view.httpMethod().toLowerCase();
        String path = view.pathTemplate();
        StringBuilder sb = new StringBuilder(verb);
        boolean nextUpper = true;
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (c == '/' || c == '{' || c == '}' || c == '-' || c == '_' || c == '.') {
                nextUpper = true;
                continue;
            }
            if (nextUpper) {
                sb.append(Character.toUpperCase(c));
                nextUpper = false;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
