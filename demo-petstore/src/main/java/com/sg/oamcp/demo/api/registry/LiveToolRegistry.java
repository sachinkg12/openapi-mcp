package com.sg.oamcp.demo.api.registry;

import com.sg.oamcp.demo.api.generation.GenerationResult;
import com.sg.oamcp.model.GeneratedTool;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;

/**
 * Holds the latest generation: tools, callbacks, the resolved backend base URL, the derived prefix,
 * and the spec name. Replaced atomically when the user POSTs a new spec to {@code /api/generate}.
 * Reads are lock-free and see a consistent snapshot.
 *
 * <p>Optional {@link Listener} hook fires after every replace so an MCP server bridge can keep its
 * own tool set in sync. The listener is invoked with the new callback collection; failures inside
 * the listener never break the replace.
 */
public final class LiveToolRegistry {

    private static final Logger log = LoggerFactory.getLogger(LiveToolRegistry.class);

    public interface Listener {
        void onReplaced(Collection<ToolCallback> newCallbacks);
    }

    private volatile Snapshot snapshot = Snapshot.empty();
    private volatile Listener listener;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public synchronized void replace(GenerationResult result) {
        Snapshot next =
                new Snapshot(
                        List.copyOf(result.tools()),
                        Map.copyOf(result.callbacks()),
                        result.specName(),
                        result.baseUrl(),
                        result.prefix());
        this.snapshot = next;
        Listener l = this.listener;
        if (l != null) {
            try {
                l.onReplaced(next.callbacks().values());
            } catch (RuntimeException e) {
                log.warn("Listener failed during replace: {}", e.toString(), e);
            }
        }
    }

    public List<GeneratedTool> tools() {
        return snapshot.tools;
    }

    public ToolCallback callback(String name) {
        return snapshot.callbacks.get(name);
    }

    public String specName() {
        return snapshot.specName;
    }

    public String baseUrl() {
        return snapshot.baseUrl;
    }

    public String prefix() {
        return snapshot.prefix;
    }

    private record Snapshot(
            List<GeneratedTool> tools,
            Map<String, ToolCallback> callbacks,
            String specName,
            String baseUrl,
            String prefix) {
        static Snapshot empty() {
            return new Snapshot(List.of(), Map.of(), "(none)", "(none)", "");
        }
    }
}
