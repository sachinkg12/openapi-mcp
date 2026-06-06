import { scenarios } from './scenario.js';

// "Custom" is the user-paste path. We clear the editor and let them
// drop in any OpenAPI document.
scenarios.register('custom', {
  id: 'custom',
  label: 'Your spec',
  subtitle: 'Paste or upload your own OpenAPI document',
  accent: 'navy',
  icon: '📋',
  specUrl: null,
  specName: 'custom-spec',
  clearEditor: true,
  quickCalls: [],
});
