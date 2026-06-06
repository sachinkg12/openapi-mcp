import { clientTargets } from './target.js';

function keyFor(ctx) {
  if (ctx && ctx.prefix) return ctx.prefix.replace(/_$/, '') || 'demo';
  return 'demo';
}

const CONFIG_PATH = '~/Library/Application Support/Claude/claude_desktop_config.json';

clientTargets.register('claude-desktop', {
  id: 'claude-desktop',
  label: 'Open in Claude Desktop',
  accent: 'bg-orange-500 hover:bg-orange-400',
  render(serverUrl, ctx) {
    const key = keyFor(ctx);
    const count = ctx && ctx.toolCount ? ctx.toolCount : 0;
    const specName = (ctx && ctx.specName) || 'spec';

    const jsonSnippet = JSON.stringify(
      { mcpServers: { [key]: { url: serverUrl } } },
      null, 2);

    const tunnelCmd = 'cloudflared tunnel --url http://localhost:8090';

    return {
      title: 'Connect from Claude Desktop',
      intro:
        `Two paths. Both end with the <b>${count} tools currently generated from ${specName}</b> ` +
        `in the conversation tool picker. Pick whichever matches your situation.`,
      sections: [
        {
          heading: 'Option A — JSON config file (works with http://localhost)',
          body:
            `Open <code class="kbd">${CONFIG_PATH}</code>, paste the snippet below, then ` +
            '<b>quit Claude Desktop completely (Cmd+Q)</b> and reopen.',
          snippet: jsonSnippet,
          snippetLang: 'json',
        },
        {
          heading: 'Option B — Settings → Connectors UI (requires HTTPS)',
          body:
            'The Connectors dialog rejects <code class="kbd">http://localhost</code>. ' +
            'Run cloudflared in a terminal to get a public HTTPS URL:',
          snippet: tunnelCmd,
          snippetLang: 'bash',
        },
        {
          body:
            `Copy the printed <code class="kbd">https://*.trycloudflare.com</code> URL, ` +
            `append <code class="kbd">/mcp</code>, then in Claude Desktop: ` +
            `<b>Settings → Connectors → Add custom connector</b>. ` +
            `Name: <code class="kbd">${key}</code>. URL: paste the tunnel URL with <code class="kbd">/mcp</code> appended.`,
        },
      ],
      footer:
        'Ask Claude in plain English: <i>"What tools do you have? Find me a pet with ID 10."</i>',
    };
  },
});
