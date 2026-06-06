import { clientTargets } from './target.js';

function keyFor(ctx) {
  if (ctx && ctx.prefix) return ctx.prefix.replace(/_$/, '') || 'demo';
  return 'demo';
}

// Per-spec sample prompts so the snippet asks something the current tools can
// actually answer. Falls back to a generic line when the spec is unknown.
const SAMPLE_PROMPTS = {
  petstore:        'Find one pet with status sold and tell me its name.',
  httpbin:         'Return a 200 status, then a 404, and explain the difference.',
  pokeapi:         'Tell me about Pikachu — type, abilities, base experience.',
  countries:       'What countries are in Asia and which use the Indian rupee?',
  jsonplaceholder: 'Read post 1 then create a new post with a tongue-in-cheek title.',
  hello:           'Call sayHello with my name.',
};

clientTargets.register('claude-api', {
  id: 'claude-api',
  label: 'Use from Claude API',
  accent: 'bg-slate-700 hover:bg-slate-600',
  render(serverUrl, ctx) {
    const key = keyFor(ctx);
    const prompt = SAMPLE_PROMPTS[key] || 'Use one of the available tools and summarise the result.';
    const snippet = [
      'curl https://api.anthropic.com/v1/messages \\',
      '  -H "x-api-key: $ANTHROPIC_API_KEY" \\',
      '  -H "anthropic-version: 2023-06-01" \\',
      '  -H "anthropic-beta: mcp-client-2025-04-04" \\',
      '  -H "content-type: application/json" \\',
      '  -d \'{',
      '    "model": "claude-opus-4-7",',
      '    "max_tokens": 1024,',
      '    "mcp_servers": [{',
      `      "type": "url", "name": "${key}", "url": "${serverUrl}"`,
      '    }],',
      '    "messages": [{',
      '      "role": "user",',
      `      "content": "${prompt}"`,
      '    }]',
      '  }\'',
    ].join('\n');
    return {
      title: 'Call from the Claude API (MCP connector beta)',
      body:
        'The Anthropic MCP connector lets a Messages API call register this server inline. ' +
        'Replace $ANTHROPIC_API_KEY with your key. The model picks the right tool, calls it, and folds the result into its answer.',
      snippet,
      snippetLang: 'bash',
    };
  },
});
