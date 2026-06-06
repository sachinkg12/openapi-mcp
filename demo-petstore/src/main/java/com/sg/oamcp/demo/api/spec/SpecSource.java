package com.sg.oamcp.demo.api.spec;

/**
 * Provides the raw OpenAPI document text that backs this demo. Strategy: swap the impl bean to load
 * from a URL, a database, or in-memory paste without editing the controller.
 */
public interface SpecSource {

    /** Returns the raw spec body (JSON or YAML) and a media type hint. */
    SpecPayload load();

    record SpecPayload(String body, String contentType) {}
}
