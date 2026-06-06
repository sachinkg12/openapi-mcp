package com.sg.oamcp.gradle;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

public class OpenApiMcpPlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        OpenApiMcpExtension extension =
                project.getExtensions().create("openApiMcp", OpenApiMcpExtension.class);
        extension.getToolNamePrefix().convention("");

        project.getTasks()
                .register(
                        "generateMcpReport",
                        GenerateMcpReportTask.class,
                        task -> {
                            task.setGroup("openapi-mcp");
                            task.setDescription(
                                    "Generates an MCP tool catalogue from the configured OpenAPI"
                                            + " spec.");
                            task.getSpecLocation().set(extension.getSpecLocation());
                            task.getBaseUrl().set(extension.getBaseUrl());
                            task.getToolNamePrefix().set(extension.getToolNamePrefix());
                            task.getReportFile()
                                    .set(
                                            project.getLayout()
                                                    .getBuildDirectory()
                                                    .file("openapi-mcp/tools.txt"));
                        });
    }
}
