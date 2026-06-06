import { el } from '../schema/dom.js';
import { bus, EVENTS } from '../event-bus.js';

export class ToolsPanel {
  mount() {
    this.body = document.getElementById('tools-body');
    this.count = document.getElementById('tool-count');
    this.actions = document.getElementById('tools-actions');
    this.selected = null;
    this.tools = [];
    // The landing screen owns the initial CTA. Tools panel starts blank and
    // is populated by `generate()` when the workspace reveals.
  }

  update({ tools }) {
    // optional: external set (e.g. on full reload). Use generate() for the
    // staged version that drives the demo narrative.
    this.tools = tools || [];
    this._renderTools(this.tools, { stagger: false });
  }

  /** Renders an already-fetched generation result with the full stagger animation. */
  showGeneratedResult(result, opts = {}) {
    bus.emit(EVENTS.GENERATION_STARTED);
    this.lastSpec = opts.spec || this.lastSpec || null;
    this.lastSpecName = opts.specName || result.specName || this.lastSpecName;
    this.lastScenario = opts.scenario || null;
    this.tools = result.tools;
    this._renderTools(result.tools, { stagger: true, stats: result });
    this._renderRegenerateAction();
    bus.emit(EVENTS.GENERATION_COMPLETED, result);
    this._autoSelectForScenario();
  }

  /**
   * If the active scenario has Quick Try buttons, auto-open the tool with the most matches so
   * the user sees the buttons immediately. Removes a click from the typical flow.
   */
  _autoSelectForScenario() {
    const sc = this.lastScenario;
    if (!sc || !Array.isArray(sc.quickCalls) || sc.quickCalls.length === 0) return;
    const counts = new Map();
    for (const q of sc.quickCalls) {
      counts.set(q.toolName, (counts.get(q.toolName) || 0) + 1);
    }
    const ranked = Array.from(counts.entries()).sort((a, b) => b[1] - a[1]);
    for (const [name] of ranked) {
      const tool = this.tools.find((t) => t.name === name);
      if (tool) {
        // wait for the stagger animation to finish so the click lands gracefully
        const totalStagger = this.tools.length * 60 + 320;
        setTimeout(() => this._select(tool), totalStagger);
        return;
      }
    }
  }

  async generate() {
    this._renderGenerating();
    bus.emit(EVENTS.GENERATION_STARTED);
    const body = this.lastSpec
      ? { spec: this.lastSpec, specName: this.lastSpecName }
      : null;
    let result;
    try {
      const res = await fetch('/api/generate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: body ? JSON.stringify(body) : null,
      });
      if (!res.ok) {
        let message = `Server returned ${res.status}`;
        try {
          const errBody = await res.json();
          if (errBody && errBody.error && errBody.error.message) message = errBody.error.message;
        } catch {}
        throw new Error(message);
      }
      result = await res.json();
    } catch (e) {
      this._renderError(e.message);
      bus.emit(EVENTS.GENERATION_FAILED, { error: e.message });
      return;
    }
    this.tools = result.tools;
    this._renderTools(result.tools, { stagger: true, stats: result });
    this._renderRegenerateAction();
    bus.emit(EVENTS.GENERATION_COMPLETED, result);
  }

  _renderEmptyState() {
    this.count.textContent = '';
    this.body.innerHTML = '';
    this._clearActions();
    const button = el('button', {
      class: 'cta-button',
      text: 'Create MCP Server',
      onClick: () => this.generate(),
    });
    const wrap = el('div', { class: 'empty-state' },
      el('div', { class: 'flex items-center gap-2 mb-3' },
        el('span', { class: 'pulse-dot' }),
        el('span', { class: 'text-[11px] uppercase tracking-widest text-emerald-700 font-semibold', text: 'Ready to generate' }),
      ),
      el('div', { class: 'text-slate-700 font-semibold text-lg mb-1', text: 'No tools yet.' }),
      el('div', { class: 'text-slate-500 text-sm mb-6 max-w-xs', text: 'The OpenAPI spec on the left has 19 operations. Click to turn each one into an MCP tool.' }),
      button,
      el('div', { class: 'text-[11px] text-slate-400 mt-4', text: 'Runs McpGenerator.generate(spec) on the backend' }),
    );
    this.body.appendChild(wrap);
  }

  _renderGenerating() {
    this.count.textContent = '';
    this.body.innerHTML = '';
    this._clearActions();
    const wrap = el('div', { class: 'empty-state' },
      el('div', { class: 'spinner mb-3' }),
      el('div', { class: 'text-slate-700 font-semibold', text: 'Generating MCP tools...' }),
      el('div', { class: 'text-slate-500 text-xs mt-1', text: 'Loading spec · collecting operations · adapting to tools' }),
    );
    this.body.appendChild(wrap);
  }

  _renderError(message) {
    this.count.textContent = '';
    this.body.innerHTML = '';
    this._clearActions();
    const wrap = el('div', { class: 'empty-state' },
      el('div', { class: 'text-rose-700 font-semibold', text: 'Generation failed' }),
      el('div', { class: 'text-slate-500 text-xs mt-1', text: message }),
      el('button', {
        class: 'cta-button mt-4', text: 'Try again',
        onClick: () => this.generate(),
      }),
    );
    this.body.appendChild(wrap);
  }

  _renderTools(tools, { stagger, stats } = {}) {
    this.count.textContent = `(${tools.length})`;
    this.body.innerHTML = '';

    if (stats) {
      const summary = el('div', { class: 'gen-stats' },
        el('span', { class: 'check', text: '✓' }),
        el('span', { text: `Generated ${stats.toolCount} MCP tools in ${stats.durationMs} ms` }),
      );
      this.body.appendChild(summary);
      if (stats.prefix || stats.baseUrl || stats.specName) {
        const meta = el('div', { class: 'gen-meta' });
        if (stats.specName) meta.appendChild(this._metaPill('spec', stats.specName));
        if (stats.prefix)   meta.appendChild(this._metaPill('prefix', stats.prefix));
        if (stats.baseUrl)  meta.appendChild(this._metaPill('backend', stats.baseUrl));
        this.body.appendChild(meta);
      }
    }

    tools.forEach((tool, i) => {
      const card = this._card(tool);
      if (stagger) {
        card.classList.add('appear');
        card.style.animationDelay = `${i * 60}ms`;
      }
      this.body.appendChild(card);
    });
  }

  _renderRegenerateAction() {
    this._clearActions();
    this.actions.appendChild(el('button', {
      class: 'text-xs font-semibold text-emerald-700 hover:text-emerald-900 underline underline-offset-2',
      text: '↻ Regenerate',
      onClick: () => this.generate(),
    }));
  }

  _clearActions() {
    if (this.actions) this.actions.innerHTML = '';
  }

  _metaPill(label, value) {
    return el('div', { class: 'gen-meta-pill' },
      el('span', { class: 'gen-meta-label', text: label }),
      el('span', { class: 'gen-meta-value', text: value }),
    );
  }

  _card(tool) {
    const card = el('button', {
      class: 'tool-card w-full text-left border border-slate-200 rounded-lg p-3 hover:shadow-sm block',
      'data-tool': tool.name,
      onClick: () => this._select(tool),
    },
      el('div', { class: 'flex items-center justify-between mb-1' },
        el('span', { class: 'font-semibold text-sm', text: tool.name }),
        el('span', { class: `method-badge method-${tool.httpMethod}`, text: tool.httpMethod }),
      ),
      el('div', { class: 'text-xs text-slate-500 font-mono', text: tool.pathTemplate }),
      tool.description
        ? el('div', { class: 'text-xs text-slate-600 mt-1', text: tool.description })
        : null,
    );
    return card;
  }

  _select(tool) {
    if (this.selected) this.selected.classList.remove('is-selected');
    const card = this.body.querySelector(`[data-tool="${CSS.escape(tool.name)}"]`);
    if (card) {
      card.classList.add('is-selected');
      this.selected = card;
    }
    bus.emit(EVENTS.TOOL_SELECTED, tool);
  }
}
