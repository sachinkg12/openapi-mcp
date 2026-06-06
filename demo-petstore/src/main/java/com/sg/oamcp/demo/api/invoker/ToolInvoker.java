package com.sg.oamcp.demo.api.invoker;

import com.sg.oamcp.demo.api.dto.InvokeResultDto;
import java.util.Map;

/**
 * Strategy that turns a tool name plus user-supplied arguments into a structured response. The
 * default impl forwards to the Spring AI {@code ToolCallback}, which is the same path Claude or
 * Postman would hit. Tests or replay tools can supply their own bean.
 */
public interface ToolInvoker {

    InvokeResultDto invoke(String toolName, Map<String, Object> arguments);
}
