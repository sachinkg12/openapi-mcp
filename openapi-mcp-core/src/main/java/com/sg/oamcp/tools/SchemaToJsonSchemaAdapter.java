package com.sg.oamcp.tools;

import io.swagger.v3.oas.models.media.Schema;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter that converts an OpenAPI {@link Schema} subtree into a plain JSON Schema map. The output
 * is a {@code Map<String, Object>} that downstream tooling serialises directly.
 */
public final class SchemaToJsonSchemaAdapter {

    public Map<String, Object> adapt(Schema<?> schema) {
        if (schema == null) {
            return Map.of("type", "object");
        }
        Map<String, Object> node = new LinkedHashMap<>();
        copyIfPresent(schema.getType(), node, "type");
        copyIfPresent(schema.getFormat(), node, "format");
        copyIfPresent(schema.getDescription(), node, "description");
        copyIfPresent(schema.getDefault(), node, "default");
        copyIfPresent(schema.getEnum(), node, "enum");
        copyIfPresent(schema.getMinimum(), node, "minimum");
        copyIfPresent(schema.getMaximum(), node, "maximum");
        copyIfPresent(schema.getMinLength(), node, "minLength");
        copyIfPresent(schema.getMaxLength(), node, "maxLength");
        copyIfPresent(schema.getPattern(), node, "pattern");

        if (schema.getProperties() != null) {
            Map<String, Object> properties = new LinkedHashMap<>();
            for (Map.Entry<String, Schema> entry : schema.getProperties().entrySet()) {
                properties.put(entry.getKey(), adapt(entry.getValue()));
            }
            node.put("properties", properties);
        }
        if (schema.getRequired() != null && !schema.getRequired().isEmpty()) {
            node.put("required", List.copyOf(schema.getRequired()));
        }
        if (schema.getItems() != null) {
            node.put("items", adapt(schema.getItems()));
        }
        if (schema.getOneOf() != null && !schema.getOneOf().isEmpty()) {
            node.put("oneOf", adaptList(schema.getOneOf()));
        }
        if (schema.getAnyOf() != null && !schema.getAnyOf().isEmpty()) {
            node.put("anyOf", adaptList(schema.getAnyOf()));
        }
        if (schema.getAllOf() != null && !schema.getAllOf().isEmpty()) {
            node.put("allOf", adaptList(schema.getAllOf()));
        }
        return node;
    }

    private List<Object> adaptList(List<? extends Schema> list) {
        List<Object> out = new ArrayList<>(list.size());
        for (Schema<?> s : list) {
            out.add(adapt(s));
        }
        return out;
    }

    private void copyIfPresent(Object value, Map<String, Object> target, String key) {
        if (value != null) {
            target.put(key, value);
        }
    }
}
