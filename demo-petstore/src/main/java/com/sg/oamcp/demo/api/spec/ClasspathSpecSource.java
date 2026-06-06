package com.sg.oamcp.demo.api.spec;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;

/** Reads the spec from the same classpath resource the MCP runtime loads from. */
public final class ClasspathSpecSource implements SpecSource {

    private final String resourcePath;
    private final String contentType;

    public ClasspathSpecSource(String resourcePath, String contentType) {
        this.resourcePath = resourcePath;
        this.contentType = contentType;
    }

    @Override
    public SpecPayload load() {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        try (InputStream in = resource.getInputStream()) {
            String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return new SpecPayload(body, contentType);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read spec from classpath: " + resourcePath, e);
        }
    }
}
