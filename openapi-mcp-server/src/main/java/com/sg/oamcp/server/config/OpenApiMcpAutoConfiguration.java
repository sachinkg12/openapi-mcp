package com.sg.oamcp.server.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.McpGenerator;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.collisions.ToolNameDeduplicator;
import com.sg.oamcp.errors.ErrorMappingChain;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.naming.OperationIdNamingStrategy;
import com.sg.oamcp.naming.PrefixedNamingStrategy;
import com.sg.oamcp.naming.ToolNamingStrategy;
import com.sg.oamcp.naming.VerbPathNamingStrategy;
import com.sg.oamcp.paramloc.ParameterLocationRegistry;
import com.sg.oamcp.parser.OpenApiSpecLoader;
import com.sg.oamcp.parser.OperationCollector;
import com.sg.oamcp.server.http.HttpBackendInvoker;
import com.sg.oamcp.server.registry.GeneratedToolFactory;
import com.sg.oamcp.spec.CompositeSpec;
import com.sg.oamcp.spec.NotDeprecatedSpec;
import com.sg.oamcp.spec.OperationSpecification;
import com.sg.oamcp.tools.OperationToToolAdapter;
import com.sg.oamcp.tools.SchemaToJsonSchemaAdapter;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Wires the OpenAPI to MCP pipeline as Spring beans. Each step is replaceable via a user-defined
 * bean of the same type. Open for extension, closed for modification.
 */
@Configuration
@EnableConfigurationProperties(OpenApiMcpProperties.class)
public class OpenApiMcpAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(OpenApiMcpAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public OperationSpecification operationSpecification(
            ObjectProvider<List<OperationSpecification>> userSpecs) {
        List<OperationSpecification> merged = new ArrayList<>();
        merged.add(new NotDeprecatedSpec());
        userSpecs.ifAvailable(merged::addAll);
        return new CompositeSpec(merged);
    }

    @Bean
    @ConditionalOnMissingBean
    public ToolNamingStrategy toolNamingStrategy(OpenApiMcpProperties properties) {
        ToolNamingStrategy base = new OperationIdNamingStrategy(new VerbPathNamingStrategy());
        String prefix = properties.getToolNamePrefix();
        if (prefix == null || prefix.isBlank()) {
            return base;
        }
        return new PrefixedNamingStrategy(prefix, base);
    }

    @Bean
    @ConditionalOnMissingBean
    public McpGenerator mcpGenerator(
            ToolNamingStrategy namingStrategy, OperationSpecification specification) {
        return new McpGenerator(
                new OpenApiSpecLoader(),
                new OperationCollector(),
                specification,
                new OperationToToolAdapter(
                        namingStrategy,
                        new SchemaToJsonSchemaAdapter(),
                        new ToolNameDeduplicator()));
    }

    @Bean
    @ConditionalOnMissingBean
    public ParameterLocationRegistry parameterLocationRegistry() {
        return ParameterLocationRegistry.defaults();
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorMappingChain errorMappingChain() {
        return ErrorMappingChain.defaults();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthDecorator authDecorator(OpenApiMcpProperties properties) {
        return new AuthDecoratorFactory().from(properties.getAuth());
    }

    @Bean
    @ConditionalOnMissingBean
    public WebClient backendWebClient(OpenApiMcpProperties properties) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            throw new IllegalStateException(
                    "openapi-mcp.base-url must be configured to call the backend");
        }
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                // Spring's default 256 KB in-memory cap rejects real-world payloads.
                .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public HttpBackendInvoker httpBackendInvoker(WebClient backendWebClient) {
        return new HttpBackendInvoker(backendWebClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public GeneratedToolFactory generatedToolFactory(
            ParameterLocationRegistry parameterLocationRegistry,
            AuthDecorator authDecorator,
            HttpBackendInvoker httpBackendInvoker,
            ErrorMappingChain errorMappingChain,
            ObjectMapper objectMapper) {
        return new GeneratedToolFactory(
                parameterLocationRegistry,
                authDecorator,
                httpBackendInvoker,
                errorMappingChain,
                objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public List<GeneratedTool> generatedTools(
            OpenApiMcpProperties properties, McpGenerator mcpGenerator) {
        if (properties.getSpecLocation() == null || properties.getSpecLocation().isBlank()) {
            throw new IllegalStateException(
                    "openapi-mcp.spec-location must be configured to expose MCP tools");
        }
        List<GeneratedTool> generated = mcpGenerator.generate(properties.getSpecLocation());
        log.info(
                "Generated {} MCP tools from spec {}",
                generated.size(),
                properties.getSpecLocation());
        return List.copyOf(generated);
    }

    @Bean
    public ToolCallbackProvider openApiToolCallbackProvider(
            List<GeneratedTool> generatedTools, GeneratedToolFactory generatedToolFactory) {
        List<ToolCallback> callbacks = new ArrayList<>(generatedTools.size());
        for (GeneratedTool tool : generatedTools) {
            callbacks.add(generatedToolFactory.wrap(tool));
        }
        log.info("Publishing {} MCP tool callbacks", callbacks.size());
        ToolCallback[] arr = callbacks.toArray(new ToolCallback[0]);
        return () -> arr;
    }
}
