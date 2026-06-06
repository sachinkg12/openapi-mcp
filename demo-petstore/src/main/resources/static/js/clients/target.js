// ClientTarget registry. Each entry describes a way to use this MCP server
// from an external client. Adding a new client (Cursor, Goose, mcp-cli, …) is
// a new file that calls `register(...)`. The header reads the registry and
// renders one button per target.

import { Registry } from '../registry.js';

export const clientTargets = new Registry('ClientTarget');

// Each entry shape: { id, label, accent, render(serverUrl) -> {title, body, snippet, snippetLang} }
