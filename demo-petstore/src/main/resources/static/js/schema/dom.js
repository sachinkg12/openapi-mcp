// Small DOM helpers used by every field renderer. Keeps renderers terse so
// adding a new one stays a single short file.

export function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (v === false || v == null) continue;
    if (k === 'class') node.className = v;
    else if (k === 'text') node.textContent = v;
    else if (k.startsWith('on') && typeof v === 'function') {
      node.addEventListener(k.slice(2).toLowerCase(), v);
    } else node.setAttribute(k, v);
  }
  for (const c of children.flat()) {
    if (c == null) continue;
    node.appendChild(c instanceof Node ? c : document.createTextNode(String(c)));
  }
  return node;
}

export function labelRow(name, schema, required) {
  const label = el('div', { class: 'field-label' }, name);
  if (required) label.appendChild(el('span', { class: 'field-required', text: '*' }));
  if (schema && schema.description) {
    label.appendChild(el('span', { class: 'text-slate-400 font-normal text-[11px]', text: '  ' + schema.description }));
  }
  return label;
}

export function helpFor(schema) {
  if (!schema) return null;
  const bits = [];
  if (schema.format) bits.push(`format: ${schema.format}`);
  if (schema.minimum != null) bits.push(`min: ${schema.minimum}`);
  if (schema.maximum != null) bits.push(`max: ${schema.maximum}`);
  if (schema.minLength != null) bits.push(`minLen: ${schema.minLength}`);
  if (schema.maxLength != null) bits.push(`maxLen: ${schema.maxLength}`);
  if (schema.default != null) bits.push(`default: ${JSON.stringify(schema.default)}`);
  if (!bits.length) return null;
  return el('div', { class: 'field-help', text: bits.join(' · ') });
}
