package com.sg.oamcp.errors;

/**
 * Structured MCP error payload. Agents can branch on {@code code} programmatically instead of
 * scraping the message text.
 */
public record McpError(String code, String message, int httpStatus, String backendBody) {

    public String toJson() {
        return "{\"error\":{\"code\":\""
                + escape(code)
                + "\",\"message\":\""
                + escape(message)
                + "\",\"httpStatus\":"
                + httpStatus
                + ",\"backendBody\":\""
                + escape(backendBody == null ? "" : backendBody)
                + "\"}}";
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
