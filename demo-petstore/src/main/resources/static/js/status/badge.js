// StatusBadgeRegistry. Keyed by error code from McpError.code (or "OK" for
// success). Each entry is { tone, label }. Adding a new badge for a new error
// code is one line. Existing entries do not change.

import { Registry } from '../registry.js';

export const statusBadges = new Registry('StatusBadge');

statusBadges.setFallback({ tone: 'slate', label: 'unknown' });

statusBadges.register('OK',                    { tone: 'green', label: 'success' });
statusBadges.register('NOT_FOUND',             { tone: 'amber', label: 'not found' });
statusBadges.register('VALIDATION_FAILED',     { tone: 'amber', label: 'validation' });
statusBadges.register('UNAUTHORIZED',          { tone: 'rust',  label: 'auth required' });
statusBadges.register('RATE_LIMITED',          { tone: 'amber', label: 'rate limited' });
statusBadges.register('BACKEND_ERROR',         { tone: 'rust',  label: 'backend error' });
statusBadges.register('UNEXPECTED_STATUS',     { tone: 'rust',  label: 'unexpected status' });
statusBadges.register('TOOL_INVOCATION_ERROR', { tone: 'rust',  label: 'invocation error' });
statusBadges.register('TOOL_NOT_FOUND',        { tone: 'rust',  label: 'no such tool' });
statusBadges.register('BAD_ARGUMENTS',         { tone: 'amber', label: 'bad arguments' });

export function badgeFor(result) {
  if (!result) return { tone: 'slate', label: 'pending' };
  if (result.status === 'success') return statusBadges.get('OK');
  return statusBadges.get(result.errorCode);
}
