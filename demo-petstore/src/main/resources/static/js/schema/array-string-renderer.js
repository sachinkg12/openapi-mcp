import { fieldRenderers } from './field-renderer.js';
import { el, labelRow, helpFor } from './dom.js';

// Comma-separated entry for arrays of scalars. Real apps would use chips; the
// demo keeps it terse so the user can see the JSON wire format change.
function arrayScalarRenderer(ctx) {
  const initial = Array.isArray(ctx.value) ? ctx.value.join(', ') : '';
  const input = el('input', {
    type: 'text', class: 'field-input',
    placeholder: 'comma-separated', value: initial,
  });
  const help = el('div', { class: 'field-help', text: 'Comma-separated values.' });
  const wrap = el('div', { class: 'field-row' },
    labelRow(ctx.name, ctx.schema, ctx.required), input, help, helpFor(ctx.schema));
  const itemType = ctx.schema.items && ctx.schema.items.type;
  return {
    el: wrap,
    getValue() {
      const raw = input.value.trim();
      if (raw === '') return undefined;
      return raw.split(',').map((s) => {
        const t = s.trim();
        if (itemType === 'integer') return parseInt(t, 10);
        if (itemType === 'number') return parseFloat(t);
        return t;
      });
    },
    setValue(v) { input.value = Array.isArray(v) ? v.join(', ') : ''; },
    validate() {
      if (ctx.required && input.value.trim() === '') return `${ctx.name} is required`;
      return null;
    },
  };
}

fieldRenderers.register('array:string',  arrayScalarRenderer);
fieldRenderers.register('array:integer', arrayScalarRenderer);
fieldRenderers.register('array:number',  arrayScalarRenderer);
