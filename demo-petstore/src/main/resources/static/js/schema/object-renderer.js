import { fieldRenderers, renderField } from './field-renderer.js';
import { el, labelRow } from './dom.js';

// Renders an object schema as a JSON textarea pre-filled from `example` / `default`.
// This intentionally avoids recursive forms — request bodies in the demo are
// edited as raw JSON to keep the flow focused on parameter binding
// and the structured-error story.
function objectRenderer(ctx) {
  const example = ctx.value
    ?? ctx.schema?.example
    ?? buildSkeleton(ctx.schema)
    ?? {};
  const ta = el('textarea', {
    class: 'field-textarea',
    rows: 8,
  });
  ta.value = JSON.stringify(example, null, 2);

  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required),
    ta,
    el('div', { class: 'field-help', text: 'JSON object. Edit before calling.' })
  );
  return {
    el: wrap,
    getValue() {
      const raw = ta.value.trim();
      if (raw === '') return undefined;
      try { return JSON.parse(raw); }
      catch (e) { throw new Error(`${ctx.name}: invalid JSON — ${e.message}`); }
    },
    setValue(v) { ta.value = v == null ? '' : JSON.stringify(v, null, 2); },
    validate() {
      if (ctx.required && ta.value.trim() === '') return `${ctx.name} is required`;
      try { JSON.parse(ta.value || 'null'); return null; }
      catch (e) { return `${ctx.name}: invalid JSON — ${e.message}`; }
    },
  };
}

function buildSkeleton(schema) {
  if (!schema || typeof schema !== 'object') return null;
  if (schema.example != null) return schema.example;
  if (schema.properties) {
    const out = {};
    for (const [k, sub] of Object.entries(schema.properties)) {
      out[k] = sub.example
        ?? sub.default
        ?? (sub.enum && sub.enum[0])
        ?? defaultFor(sub.type);
    }
    return out;
  }
  return defaultFor(schema.type);
}

function defaultFor(t) {
  switch (t) {
    case 'string': return '';
    case 'integer':
    case 'number': return 0;
    case 'boolean': return false;
    case 'array': return [];
    case 'object': return {};
    default: return null;
  }
}

fieldRenderers.register('object', objectRenderer);
fieldRenderers.register('array:object', objectRenderer);
fieldRenderers.register('array:unknown', objectRenderer);
