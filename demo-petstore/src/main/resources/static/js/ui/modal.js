import { el } from '../schema/dom.js';

function copyButton(text) {
  const btn = el('button', {
    class: 'text-xs font-semibold bg-slate-800 text-white hover:bg-slate-700 rounded px-3 py-1.5',
    text: 'Copy',
    onClick: async () => {
      try {
        await navigator.clipboard.writeText(text);
        btn.textContent = 'Copied';
        setTimeout(() => (btn.textContent = 'Copy'), 1500);
      } catch (e) {
        btn.textContent = 'Copy failed';
      }
    },
  });
  return btn;
}

function snippetBlock({ snippet, snippetLang }) {
  return el('div', { class: 'mt-2' },
    el('div', { class: 'flex items-center justify-between mb-2' },
      el('div', {
        class: 'text-xs uppercase tracking-widest text-slate-500 font-semibold',
        text: snippetLang || 'snippet',
      }),
      copyButton(snippet),
    ),
    el('pre', { class: 'bg-slate-900 text-slate-100 rounded-lg p-3 text-xs overflow-auto' },
      el('code', { text: snippet }),
    ),
  );
}

function sectionBlock(section) {
  const parts = [];
  if (section.heading) {
    parts.push(el('div', {
      class: 'text-sm font-bold text-slate-900 mt-3 mb-1',
      text: section.heading,
    }));
  }
  if (section.body) {
    const body = el('div', { class: 'text-sm text-slate-700 leading-relaxed mb-1' });
    body.innerHTML = section.body;
    parts.push(body);
  }
  if (section.snippet) {
    parts.push(snippetBlock(section));
  }
  return el('div', { class: 'modal-section pb-3' }, ...parts);
}

export function openModal(payload) {
  const root = document.getElementById('modal-root');
  root.innerHTML = '';

  const close = () => { root.innerHTML = ''; };

  // Backward compat: { title, body, snippet, snippetLang } → wrap as one section.
  const sections = payload.sections || [
    { body: payload.body, snippet: payload.snippet, snippetLang: payload.snippetLang },
  ];

  const children = [
    el('div', { class: 'px-5 py-4 border-b border-slate-200 flex items-center justify-between' },
      el('h3', { class: 'font-semibold text-lg', text: payload.title }),
      el('button', {
        class: 'text-slate-400 hover:text-slate-700 text-xl leading-none',
        text: '×',
        onClick: close,
      }),
    ),
  ];

  if (payload.intro) {
    const intro = el('div', { class: 'px-5 pt-4 text-sm text-slate-700 leading-relaxed' });
    intro.innerHTML = payload.intro;
    children.push(intro);
  }

  const body = el('div', { class: 'px-5 py-3 modal-body' });
  for (const s of sections) {
    body.appendChild(sectionBlock(s));
  }
  children.push(body);

  if (payload.footer) {
    const footer = el('div', { class: 'px-5 py-3 border-t border-slate-200 text-xs text-slate-600' });
    footer.innerHTML = payload.footer;
    children.push(footer);
  }

  const card = el('div', { class: 'modal-card overflow-hidden' }, ...children);
  const backdrop = el('div', {
    class: 'modal-backdrop',
    onClick: (e) => { if (e.target === backdrop) close(); },
  }, card);
  root.appendChild(backdrop);
}
