import { fieldRenderers } from './field-renderer.js';
import { el, labelRow, helpFor } from './dom.js';

function stringRenderer(ctx) {
  const input = el('input', {
    type: 'text', class: 'field-input',
    placeholder: ctx.schema && ctx.schema.example != null ? String(ctx.schema.example) : '',
    value: ctx.value != null ? String(ctx.value) : '',
  });
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required), input, helpFor(ctx.schema));
  return {
    el: wrap,
    getValue() { return input.value === '' ? undefined : input.value; },
    setValue(v) { input.value = v == null ? '' : String(v); },
    validate() {
      if (ctx.required && (input.value == null || input.value === '')) return `${ctx.name} is required`;
      return null;
    },
  };
}

fieldRenderers.register('string', stringRenderer);
