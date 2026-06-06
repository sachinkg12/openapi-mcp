import { fieldRenderers } from './field-renderer.js';
import { el, labelRow, helpFor } from './dom.js';

function numericRenderer(ctx) {
  const isInt = (ctx.schema && ctx.schema.type) === 'integer';
  const input = el('input', {
    type: 'number',
    step: isInt ? '1' : 'any',
    class: 'field-input',
    placeholder: ctx.schema && ctx.schema.example != null ? String(ctx.schema.example) : '',
    value: ctx.value != null ? String(ctx.value) : '',
  });
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required), input, helpFor(ctx.schema));
  return {
    el: wrap,
    getValue() {
      if (input.value === '') return undefined;
      const n = isInt ? parseInt(input.value, 10) : parseFloat(input.value);
      return Number.isFinite(n) ? n : input.value;
    },
    setValue(v) { input.value = v == null ? '' : String(v); },
    validate() {
      if (ctx.required && input.value === '') return `${ctx.name} is required`;
      if (input.value !== '' && !Number.isFinite(parseFloat(input.value))) return `${ctx.name} must be a number`;
      return null;
    },
  };
}

fieldRenderers.register('integer', numericRenderer);
fieldRenderers.register('number', numericRenderer);
