// SchemaFieldRenderer registry. Each renderer is a function:
//   (ctx) -> { el, getValue, setValue, validate }
//
// ctx = { name, schema, required, path, value }
//
// The registry is keyed first by a synthetic key derived from (type, enum?, format?).
// Adding a renderer for a new shape means a new file that imports the registry
// and calls `register(key, renderer)`. No edits to existing renderers.

import { Registry } from '../registry.js';

export const fieldRenderers = new Registry('SchemaFieldRenderer');

export function keyFor(schema) {
  if (!schema || typeof schema !== 'object') return 'unknown';
  if (Array.isArray(schema.enum)) return 'enum';
  const type = schema.type || (schema.properties ? 'object' : 'unknown');
  if (type === 'array') {
    const itemType = (schema.items && schema.items.type) || 'unknown';
    return `array:${itemType}`;
  }
  return type;
}

export function renderField(ctx) {
  const key = keyFor(ctx.schema);
  const renderer = fieldRenderers.get(key);
  if (!renderer) {
    throw new Error(`no renderer registered for key="${key}" and no fallback set`);
  }
  return renderer(ctx);
}
