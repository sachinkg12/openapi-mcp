package com.sg.oamcp.parser;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Loads an OpenAPI 3.x specification. Supports {@code classpath:}, {@code file:}, and {@code
 * http(s)://} sources.
 */
public final class OpenApiSpecLoader {

    private final OpenAPIV3Parser parser;

    public OpenApiSpecLoader() {
        this(new OpenAPIV3Parser());
    }

    OpenApiSpecLoader(OpenAPIV3Parser parser) {
        this.parser = parser;
    }

    public OpenAPI load(String location) {
        ParseOptions options = parseOptions();
        SwaggerParseResult result;
        if (location.startsWith("classpath:")) {
            String resource = location.substring("classpath:".length());
            String contents = readClasspath(resource);
            result = parser.readContents(contents, null, options);
        } else {
            result = parser.readLocation(location, null, options);
        }
        return unwrap(result, location);
    }

    /** Parses an OpenAPI document already in memory (JSON or YAML). */
    public OpenAPI loadContents(String contents) {
        if (contents == null || contents.isBlank()) {
            throw new IllegalArgumentException("Spec contents are empty");
        }
        SwaggerParseResult result = parser.readContents(contents, null, parseOptions());
        return unwrap(result, "(inline)");
    }

    private ParseOptions parseOptions() {
        ParseOptions options = new ParseOptions();
        options.setResolve(true);
        options.setResolveFully(true);
        return options;
    }

    private OpenAPI unwrap(SwaggerParseResult result, String label) {
        if (result == null || result.getOpenAPI() == null) {
            String messages =
                    result == null ? "no result" : String.join("; ", result.getMessages());
            throw new IllegalArgumentException(
                    "Failed to parse OpenAPI specification at " + label + ": " + messages);
        }
        return Objects.requireNonNull(result.getOpenAPI());
    }

    private String readClasspath(String resource) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = OpenApiSpecLoader.class.getClassLoader();
        }
        try (InputStream in = cl.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalArgumentException("Classpath resource not found: " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalArgumentException(
                    "Failed to read classpath resource " + resource + ": " + e.getMessage(), e);
        }
    }
}
