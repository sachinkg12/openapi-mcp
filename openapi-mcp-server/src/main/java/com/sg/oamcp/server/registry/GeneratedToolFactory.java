package com.sg.oamcp.server.registry;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sg.oamcp.auth.AuthDecorator;
import com.sg.oamcp.errors.ErrorMappingChain;
import com.sg.oamcp.model.GeneratedTool;
import com.sg.oamcp.paramloc.ParameterLocationRegistry;
import com.sg.oamcp.server.http.HttpBackendInvoker;
import com.sg.oamcp.server.runtime.HttpGeneratedToolCallback;
import org.springframework.ai.tool.ToolCallback;

/** Factory: wraps one generated tool with its execution collaborators. */
public final class GeneratedToolFactory {

    private final ParameterLocationRegistry parameterRegistry;
    private final AuthDecorator authDecorator;
    private final HttpBackendInvoker backendInvoker;
    private final ErrorMappingChain errorChain;
    private final ObjectMapper objectMapper;

    public GeneratedToolFactory(
            ParameterLocationRegistry parameterRegistry,
            AuthDecorator authDecorator,
            HttpBackendInvoker backendInvoker,
            ErrorMappingChain errorChain,
            ObjectMapper objectMapper) {
        this.parameterRegistry = parameterRegistry;
        this.authDecorator = authDecorator;
        this.backendInvoker = backendInvoker;
        this.errorChain = errorChain;
        this.objectMapper = objectMapper;
    }

    public ToolCallback wrap(GeneratedTool tool) {
        return new HttpGeneratedToolCallback(
                tool, parameterRegistry, authDecorator, backendInvoker, errorChain, objectMapper);
    }
}
