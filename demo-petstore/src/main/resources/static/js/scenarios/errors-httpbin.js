import { scenarios } from './scenario.js';

scenarios.register('errors-httpbin', {
  id: 'errors-httpbin',
  label: 'Structured errors · httpbin',
  subtitle: 'Force any HTTP status, watch the error chain map it',
  accent: 'rust',
  icon: '⚠',
  specUrl: '/sample-specs/07-httpbin.yaml',
  specName: '07-httpbin.yaml',
  quickCalls: [
    { label: '404 → NOT_FOUND',         toolName: 'httpbin_returnStatus', args: { code: 404 } },
    { label: '429 → RATE_LIMITED',      toolName: 'httpbin_returnStatus', args: { code: 429 } },
    { label: '500 → BACKEND_ERROR',     toolName: 'httpbin_returnStatus', args: { code: 500 } },
    { label: '200 → success (control)', toolName: 'httpbin_returnStatus', args: { code: 200 } },
  ],
});
