import { scenarios } from './scenario.js';

scenarios.register('jsonplaceholder', {
  id: 'jsonplaceholder',
  label: 'Write path · JSONPlaceholder',
  subtitle: 'POST body round-trip with typed JSON schema',
  accent: 'violet',
  icon: '✏',
  specUrl: '/sample-specs/01-jsonplaceholder.yaml',
  specName: '01-jsonplaceholder.yaml',
  quickCalls: [
    { label: 'Read post #1',   toolName: 'jsonplaceholder_getPost',    args: { id: 1 } },
    {
      label: 'Create a post',
      toolName: 'jsonplaceholder_createPost',
      args: {
        body: { title: 'Hello from openapi-mcp', body: 'OpenAPI to MCP in 90 seconds', userId: 1 },
      },
    },
    { label: 'List todos (open)',  toolName: 'jsonplaceholder_listTodos', args: { completed: false } },
  ],
});
