import { fieldRenderers } from './field-renderer.js';
import { el, labelRow } from './dom.js';

function fallbackRenderer(ctx) {
  const ta = el('textarea', { class: 'field-textarea', rows: 4 });
  ta.value = ctx.value != null ? JSON.stringify(ctx.value, null, 2) : '';
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required),
    ta,
    el('div', { class: 'field-help', text: 'Unrecognised schema — edit as raw JSON.' })
  );
  return {
    el: wrap,
    getValue() {
      const raw = ta.value.trim();
      if (raw === '') return undefined;
      try { return JSON.parse(raw); } catch { return raw; }
    },
    setValue(v) { ta.value = v == null ? '' : JSON.stringify(v, null, 2); },
    validate() {
      if (ctx.required && ta.value.trim() === '') return `${ctx.name} is required`;
      return null;
    },
  };
}

fieldRenderers.setFallback(fallbackRenderer);
