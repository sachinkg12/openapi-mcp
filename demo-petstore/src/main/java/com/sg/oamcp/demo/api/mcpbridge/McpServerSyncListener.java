package com.sg.oamcp.demo.api.mcpbridge;

import com.sg.oamcp.demo.api.registry.LiveToolRegistry;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.ToolCallback;

/**
 * Bridges the dynamic {@link LiveToolRegistry} to the static MCP server. Whenever the registry is
 * replaced (because a user POSTed a new spec to {@code /api/generate}), this listener removes the
 * previous tools from {@link McpSyncServer}, adds the new ones, and fires {@code
 * notifyToolsListChanged()} so connected MCP clients (Claude Desktop, Postman) re-fetch their tool
 * list.
 *
 * <p>At construction time we capture whatever tools the Spring AI auto-config already wired into
 * the MCP server so the first replace can remove them cleanly.
 */
public final class McpServerSyncListener implements LiveToolRegistry.Listener {

    private static final Logger log = LoggerFactory.getLogger(McpServerSyncListener.class);

    private final McpSyncServer mcpServer;
    private final Set<String> tracked = new HashSet<>();

    public McpServerSyncListener(McpSyncServer mcpServer, LiveToolRegistry registry) {
        this.mcpServer = mcpServer;
        for (McpSchema.Tool t : mcpServer.listTools()) {
            tracked.add(t.name());
        }
        registry.setListener(this);
        log.info("McpServerSyncListener attached; boot-time tools tracked: {}", tracked.size());
    }

    @Override
    public synchronized void onReplaced(Collection<ToolCallback> newCallbacks) {
        for (String name : tracked) {
            try {
                mcpServer.removeTool(name);
            } catch (RuntimeException e) {
                log.warn("removeTool({}) failed: {}", name, e.toString());
            }
        }
        tracked.clear();
        for (ToolCallback cb : newCallbacks) {
            String name = cb.getToolDefinition().name();
            try {
                McpServerFeatures.SyncToolSpecification spec =
                        McpToolUtils.toSyncToolSpecification(cb);
                mcpServer.addTool(spec);
                tracked.add(name);
            } catch (RuntimeException e) {
                log.warn("addTool({}) failed: {}", name, e.toString());
            }
        }
        try {
            mcpServer.notifyToolsListChanged();
        } catch (RuntimeException e) {
            log.warn("notifyToolsListChanged failed: {}", e.toString());
        }
        log.info("MCP /mcp endpoint synced: {} tools published, clients notified", tracked.size());
    }
}
