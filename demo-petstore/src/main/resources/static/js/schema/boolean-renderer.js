import { fieldRenderers } from './field-renderer.js';
import { el, labelRow, helpFor } from './dom.js';

function booleanRenderer(ctx) {
  const select = el('select', { class: 'field-select' },
    el('option', { value: '', text: '(unset)' }),
    el('option', { value: 'true',  text: 'true'  }),
    el('option', { value: 'false', text: 'false' }),
  );
  if (ctx.value === true) select.value = 'true';
  else if (ctx.value === false) select.value = 'false';
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required), select, helpFor(ctx.schema));
  return {
    el: wrap,
    getValue() {
      if (select.value === '') return undefined;
      return select.value === 'true';
    },
    setValue(v) { select.value = v == null ? '' : String(v); },
    validate() {
      if (ctx.required && select.value === '') return `${ctx.name} is required`;
      return null;
    },
  };
}

fieldRenderers.register('boolean', booleanRenderer);
