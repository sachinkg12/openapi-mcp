import { fieldRenderers } from './field-renderer.js';
import { el, labelRow, helpFor } from './dom.js';

function enumRenderer(ctx) {
  const options = [el('option', { value: '', text: '(unset)' })];
  for (const v of ctx.schema.enum) {
    options.push(el('option', { value: String(v), text: String(v) }));
  }
  const select = el('select', { class: 'field-select' }, ...options);
  if (ctx.value != null) select.value = String(ctx.value);
  else if (ctx.schema.default != null) select.value = String(ctx.schema.default);
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required), select, helpFor(ctx.schema));
  return {
    el: wrap,
    getValue() {
      if (select.value === '') return undefined;
      const raw = select.value;
      const original = ctx.schema.enum.find((e) => String(e) === raw);
      return original != null ? original : raw;
    },
    setValue(v) { select.value = v == null ? '' : String(v); },
    validate() {
      if (ctx.required && select.value === '') return `${ctx.name} is required`;
      return null;
    },
  };
}

fieldRenderers.register('enum', enumRenderer);
