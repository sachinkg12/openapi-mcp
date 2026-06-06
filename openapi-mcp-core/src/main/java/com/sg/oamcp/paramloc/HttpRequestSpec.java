package com.sg.oamcp.paramloc;

import java.util.LinkedHashMap;
import java.util.Map;

/** Mutable assembly target. Parameter strategies write into this; the executor reads from it. */
public final class HttpRequestSpec {

    private final String method;
    private String pathTemplate;
    private final Map<String, String> pathValues = new LinkedHashMap<>();
    private final Map<String, String> queryValues = new LinkedHashMap<>();
    private final Map<String, String> headerValues = new LinkedHashMap<>();
    private Object body;

    public HttpRequestSpec(String method, String pathTemplate) {
        this.method = method;
        this.pathTemplate = pathTemplate;
    }

    public String method() {
        return method;
    }

    public String pathTemplate() {
        return pathTemplate;
    }

    public Map<String, String> pathValues() {
        return pathValues;
    }

    public Map<String, String> queryValues() {
        return queryValues;
    }

    public Map<String, String> headerValues() {
        return headerValues;
    }

    public Object body() {
        return body;
    }

    public void setBody(Object body) {
        this.body = body;
    }
}
