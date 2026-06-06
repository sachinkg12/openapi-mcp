package com.sg.oamcp.naming;

import com.sg.oamcp.model.OperationView;

/** Strategy: assigns the public MCP tool name for a given operation. */
public interface ToolNamingStrategy {

    String nameFor(OperationView view);
}
