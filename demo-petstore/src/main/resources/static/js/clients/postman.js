import { clientTargets } from './target.js';

clientTargets.register('postman', {
  id: 'postman',
  label: 'Open in Postman',
  accent: 'bg-amber-500 hover:bg-amber-400',
  render(serverUrl, ctx) {
    const count = ctx && ctx.toolCount ? ctx.toolCount : 0;
    const specName = (ctx && ctx.specName) || 'spec';
    return {
      title: 'Connect from Postman',
      body:
        'In Postman: New → MCP Request → set the URL below and the transport to "Streamable HTTP". ' +
        'Postman handles the initialise / notifications-initialised handshake for you. ' +
        `Once connected, the ${count} tools currently generated from ${specName} are listed on the left and each one is callable from a form.`,
      snippet: serverUrl,
      snippetLang: 'text',
    };
  },
});
