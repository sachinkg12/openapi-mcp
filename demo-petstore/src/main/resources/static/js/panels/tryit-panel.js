import { el } from '../schema/dom.js';
import { renderField } from '../schema/field-renderer.js';
import { bus, EVENTS } from '../event-bus.js';
import { badgeFor } from '../status/badge.js';

export class TryItPanel {
  mount() {
    this.body = document.getElementById('tryit-body');
    this.meta = document.getElementById('tryit-meta');
    this.fields = [];
    this.currentTool = null;
    this.history = [];
    this.activeScenario = null;
    bus.on(EVENTS.TOOL_SELECTED, (tool) => this._loadTool(tool));
    bus.on(EVENTS.SCENARIO_ACTIVATED, (scenario) => {
      this.activeScenario = scenario;
      if (this.currentTool) this._renderQuickCalls();
    });
  }
  update() {}

  _loadTool(tool) {
    this.currentTool = tool;
    this.fields = [];
    this.body.innerHTML = '';
    this.meta.textContent = `${tool.httpMethod} ${tool.pathTemplate}`;

    const header = el('div', { class: 'mb-3' },
      el('div', { class: 'font-semibold text-sm', text: tool.name }),
      tool.description
        ? el('div', { class: 'text-xs text-slate-600 mt-0.5', text: tool.description })
        : null,
    );
    this.body.appendChild(header);

    this.quickMount = el('div', { class: 'quick-calls' });
    this.body.appendChild(this.quickMount);
    this._renderQuickCalls();

    const properties = (tool.inputSchema && tool.inputSchema.properties) || {};
    const required = new Set((tool.inputSchema && tool.inputSchema.required) || []);
    const propNames = Object.keys(properties);

    if (propNames.length === 0) {
      this.body.appendChild(el('div', { class: 'text-slate-500 text-sm mb-3', text: 'No parameters.' }));
    } else {
      for (const name of propNames) {
        const field = renderField({
          name, schema: properties[name], required: required.has(name), path: name, value: undefined,
        });
        this.fields.push({ name, field });
        this.body.appendChild(field.el);
      }
    }

    const callBtn = el('button', {
      class: 'call-button',
      text: '▶ Call ' + tool.name,
      onClick: () => this._invoke(),
    });
    const actions = el('div', { class: 'mt-2 flex items-center gap-3' }, callBtn);
    this.body.appendChild(actions);

    this.resultMount = el('div', { class: 'mt-5' });
    this.body.appendChild(this.resultMount);

    this.historyMount = el('div', { class: 'mt-6 border-t border-slate-200 pt-3' },
      el('div', { class: 'text-[11px] uppercase tracking-widest text-slate-500 font-semibold mb-2', text: 'Recent calls' }));
    this.body.appendChild(this.historyMount);
    this._renderHistory();
  }

  _renderQuickCalls() {
    if (!this.quickMount) return;
    this.quickMount.innerHTML = '';
    const sc = this.activeScenario;
    if (!sc || !Array.isArray(sc.quickCalls) || !this.currentTool) return;
    const matches = sc.quickCalls.filter((q) => q.toolName === this.currentTool.name);
    if (matches.length === 0) return;
    this.quickMount.appendChild(el('div', {
      class: 'quick-eyebrow',
      text: `Quick try · ${sc.label}`,
    }));
    const row = el('div', { class: 'quick-row' });
    for (const q of matches) {
      row.appendChild(el('button', {
        class: 'quick-btn',
        text: q.label,
        onClick: () => this._invokePreset(q),
      }));
    }
    this.quickMount.appendChild(row);

    // One-shot pulse so the user's eye lands on the buttons after
    // the tool is auto-selected by the scenario.
    this.quickMount.classList.remove('pulse-once');
    void this.quickMount.offsetWidth; // restart the animation
    this.quickMount.classList.add('pulse-once');
  }

  _invokePreset(quick) {
    // Fill the visible form with the preset values, then fire the same code
    // path Call would take. The user sees the form populate.
    for (const { name, field } of this.fields) {
      if (Object.prototype.hasOwnProperty.call(quick.args, name)) {
        field.setValue(quick.args[name]);
      }
    }
    this._invoke();
  }

  async _invoke() {
    const args = {};
    const errors = [];
    for (const { name, field } of this.fields) {
      const err = field.validate();
      if (err) { errors.push(err); continue; }
      try {
        const v = field.getValue();
        if (v !== undefined) args[name] = v;
      } catch (e) {
        errors.push(e.message);
      }
    }
    if (errors.length) {
      this._renderResult({ status: 'error', errorCode: 'BAD_ARGUMENTS', errorMessage: errors.join('; '), body: '', durationMs: 0 });
      return;
    }

    this._renderResult(null, { pending: true });
    const tool = this.currentTool;
    let result;
    try {
      const res = await fetch(`/api/tools/${encodeURIComponent(tool.name)}/invoke`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(args),
      });
      result = await res.json();
    } catch (e) {
      result = { status: 'error', errorCode: 'NETWORK', errorMessage: e.message, body: '', durationMs: 0 };
    }
    this._renderResult(result);
    this.history.unshift({ tool: tool.name, args, result, at: new Date() });
    this.history = this.history.slice(0, 5);
    this._renderHistory();
    bus.emit(EVENTS.TOOL_INVOKED, { tool, args, result });
  }

  _renderResult(result, opts = {}) {
    this.resultMount.innerHTML = '';
    if (opts.pending) {
      this.resultMount.appendChild(el('div', { class: 'text-sm text-slate-500', text: 'Calling…' }));
      return;
    }
    if (!result) return;
    const badge = badgeFor(result);
    const header = el('div', { class: 'flex items-center gap-2 mb-2' },
      el('span', { class: `status-badge status-${badge.tone}`, text: badge.label }),
      el('span', { class: 'text-xs text-slate-500', text: `${result.durationMs} ms` }),
      result.httpStatus != null
        ? el('span', { class: 'text-xs text-slate-500', text: `HTTP ${result.httpStatus}` })
        : null,
    );
    let bodyText = result.body || '';
    try { bodyText = JSON.stringify(JSON.parse(bodyText), null, 2); } catch {}
    const errLine = result.status === 'error'
      ? el('div', { class: 'text-xs text-slate-600 mb-2', text: `${result.errorCode}: ${result.errorMessage || ''}` })
      : null;
    const pre = el('pre', {
      class: 'bg-slate-900 text-slate-100 rounded-lg p-3 text-xs overflow-auto max-h-64',
    }, el('code', { class: 'language-json', text: bodyText || '(empty)' }));
    this.resultMount.appendChild(header);
    if (errLine) this.resultMount.appendChild(errLine);
    this.resultMount.appendChild(pre);
    if (window.Prism) window.Prism.highlightElement(pre.querySelector('code'));
  }

  _renderHistory() {
    const root = this.historyMount;
    while (root.children.length > 1) root.removeChild(root.lastChild);
    if (this.history.length === 0) {
      root.appendChild(el('div', { class: 'text-xs text-slate-500', text: 'No calls yet.' }));
      return;
    }
    for (const h of this.history) {
      const badge = badgeFor(h.result);
      root.appendChild(el('div', { class: 'flex items-center justify-between text-xs py-1 border-b border-slate-100' },
        el('span', { class: 'font-mono text-slate-700', text: h.tool }),
        el('div', { class: 'flex items-center gap-2' },
          el('span', { class: `status-badge status-${badge.tone}`, text: badge.label }),
          el('span', { class: 'text-slate-400', text: `${h.result.durationMs} ms` }),
        ),
      ));
    }
  }
}
