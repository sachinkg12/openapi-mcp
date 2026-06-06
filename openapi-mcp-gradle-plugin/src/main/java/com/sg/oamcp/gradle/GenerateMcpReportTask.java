package com.sg.oamcp.gradle;

import com.sg.oamcp.McpGenerator;
import com.sg.oamcp.collisions.ToolNameDeduplicator;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.naming.OperationIdNamingStrategy;
import com.sg.oamcp.naming.PrefixedNamingStrategy;
import com.sg.oamcp.naming.ToolNamingStrategy;
import com.sg.oamcp.naming.VerbPathNamingStrategy;
import com.sg.oamcp.parser.OpenApiSpecLoader;
import com.sg.oamcp.parser.OperationCollector;
import com.sg.oamcp.spec.NotDeprecatedSpec;
import com.sg.oamcp.tools.OperationToToolAdapter;
import com.sg.oamcp.tools.SchemaToJsonSchemaAdapter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.gradle.api.DefaultTask;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;

/**
 * Runs the generator at build time and writes a tool catalogue report. CI can fail the build if the
 * count drops, if collisions are present, or if a required operation disappeared.
 */
public abstract class GenerateMcpReportTask extends DefaultTask {

    @Input
    public abstract Property<String> getSpecLocation();

    @Input
    public abstract Property<String> getBaseUrl();

    @Input
    public abstract Property<String> getToolNamePrefix();

    @OutputFile
    public abstract org.gradle.api.file.RegularFileProperty getReportFile();

    @TaskAction
    public void generate() throws IOException {
        String spec = getSpecLocation().get();
        String baseUrl = getBaseUrl().getOrElse("");
        String prefix = getToolNamePrefix().getOrElse("");

        ToolNamingStrategy naming = new OperationIdNamingStrategy(new VerbPathNamingStrategy());
        if (!prefix.isBlank()) {
            naming = new PrefixedNamingStrategy(prefix, naming);
        }

        McpGenerator generator =
                new McpGenerator(
                        new OpenApiSpecLoader(),
                        new OperationCollector(),
                        new NotDeprecatedSpec(),
                        new OperationToToolAdapter(
                                naming,
                                new SchemaToJsonSchemaAdapter(),
                                new ToolNameDeduplicator()));

        List<GeneratedTool> tools = generator.generate(spec);

        StringBuilder out = new StringBuilder();
        out.append("OpenAPI -> MCP tool report\n");
        out.append("spec: ").append(spec).append('\n');
        out.append("baseUrl: ").append(baseUrl).append('\n');
        out.append("toolCount: ").append(tools.size()).append("\n\n");
        for (GeneratedTool tool : tools) {
            out.append(tool.httpPlan().httpMethod())
                    .append(' ')
                    .append(tool.httpPlan().pathTemplate())
                    .append(" -> ")
                    .append(tool.name())
                    .append('\n');
        }

        Path report = getReportFile().getAsFile().get().toPath();
        Files.createDirectories(report.getParent());
        Files.writeString(report, out.toString());
        getLogger().lifecycle("Wrote MCP tool report ({} tools) to {}", tools.size(), report);
    }
}
