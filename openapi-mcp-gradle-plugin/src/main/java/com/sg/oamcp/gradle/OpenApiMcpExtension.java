package com.sg.oamcp.gradle;

import org.gradle.api.provider.Property;

/** Build-time configuration block: {@code openApiMcp { specLocation = ..., baseUrl = ... }}. */
public interface OpenApiMcpExtension {

    Property<String> getSpecLocation();

    Property<String> getBaseUrl();

    Property<String> getToolNamePrefix();
}
