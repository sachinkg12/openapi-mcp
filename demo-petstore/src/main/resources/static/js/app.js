// Bootstrap. Registers schema renderers, client targets, and demo scenarios
// by side effect, then runs the two-stage UX: landing (Stage 1) → workspace
// (Stage 2). The landing screen offers one-click demo scenarios (each loads a
// spec and pre-bakes its Try-It calls) plus the freehand paste/upload path.

import './schema/string-renderer.js';
import './schema/integer-renderer.js';
import './schema/boolean-renderer.js';
import './schema/enum-renderer.js';
import './schema/array-string-renderer.js';
import './schema/object-renderer.js';
import './schema/fallback-renderer.js';

import './clients/claude-desktop.js';
import './clients/postman.js';
import './clients/claude-api.js';

import './scenarios/petstore-happy.js';
import './scenarios/pokemon.js';
import './scenarios/errors-httpbin.js';
import './scenarios/countries.js';
import './scenarios/jsonplaceholder.js';
import './scenarios/custom.js';

import { clientTargets } from './clients/target.js';
import { scenarios } from './scenarios/scenario.js';
import { bus, EVENTS } from './event-bus.js';
import { openModal } from './ui/modal.js';
import { SpecPanel } from './panels/spec-panel.js';
import { ToolsPanel } from './panels/tools-panel.js';
import { TryItPanel } from './panels/tryit-panel.js';
import { el } from './schema/dom.js';

const MCP_URL = `${window.location.origin}/mcp`;
const DEFAULT_SPEC_NAME = 'petstore-openapi.json';

// Module-level snapshot of what /mcp is currently publishing. The header's
// client-target buttons read from this when the user opens a modal so the
// snippet they copy reflects the live state, not the boot state.
const currentMcp = {
  specName: DEFAULT_SPEC_NAME,
  prefix: 'petstore_',
  toolCount: 19,
};

function refreshCurrentMcp(result) {
  if (!result) return;
  if (result.specName) currentMcp.specName = result.specName;
  if (result.prefix !== undefined) currentMcp.prefix = result.prefix;
  if (Number.isFinite(result.toolCount)) currentMcp.toolCount = result.toolCount;
}

bus.on(EVENTS.GENERATION_COMPLETED, refreshCurrentMcp);

function renderClientButtons() {
  const root = document.getElementById('client-targets');
  root.innerHTML = '';
  for (const target of clientTargets.values()) {
    root.appendChild(el('button', {
      class: `client-target-btn client-target-${target.id}`,
      text: target.label,
      onClick: () => openModal(target.render(MCP_URL, currentMcp)),
    }));
  }
}

async function preloadSpec() {
  try {
    const res = await fetch('/api/spec');
    if (!res.ok) throw new Error(`/api/spec ${res.status}`);
    return await res.text();
  } catch {
    return null;
  }
}

async function fetchScenarioSpec(scenario) {
  if (!scenario.specUrl) return null;
  const res = await fetch(scenario.specUrl);
  if (!res.ok) throw new Error(`failed to load ${scenario.specUrl}`);
  return await res.text();
}

function pretty(text) {
  try { return JSON.stringify(JSON.parse(text), null, 2); }
  catch { return text; }
}

function countOperations(specText) {
  try {
    const spec = JSON.parse(specText);
    const methods = ['get', 'post', 'put', 'delete', 'patch', 'options', 'head', 'trace'];
    let n = 0;
    for (const path of Object.values(spec.paths || {})) {
      for (const m of methods) if (path[m]) n++;
    }
    return n;
  } catch { return null; }
}

function inspectServers(specText) {
  try {
    const spec = JSON.parse(specText);
    const servers = Array.isArray(spec.servers) ? spec.servers : [];
    const absolute = servers.find((s) => s && typeof s.url === 'string' && /^https?:\/\//.test(s.url));
    return { parsed: true, hasAbsolute: !!absolute, count: servers.length };
  } catch {
    return { parsed: false };
  }
}

function looksLikeJson(text) {
  const t = text.trim();
  return t.startsWith('{') || t.startsWith('[');
}

class LandingController {
  constructor({ defaultSpecText, onCreate }) {
    this.defaultSpecPretty = defaultSpecText ? pretty(defaultSpecText) : '';
    this.onCreate = onCreate;
    this.specName = DEFAULT_SPEC_NAME;
    this.activeScenario = null;
    this.editor = document.getElementById('landing-spec-editor');
    this.statsEl = document.getElementById('landing-spec-stats');
    this.nameEl = document.getElementById('landing-spec-name');
    this.errorEl = document.getElementById('landing-spec-error');
    this.warnEl = document.getElementById('landing-spec-warn');
    this.upload = document.getElementById('landing-spec-upload');
    this.reset = document.getElementById('landing-spec-reset');
    this.prefixInput = document.getElementById('landing-prefix');
    this.baseUrlInput = document.getElementById('landing-baseurl');
    this.cta = document.getElementById('landing-cta');
    this.scenarioRoot = document.getElementById('landing-scenarios');
  }

  mount() {
    this.editor.value = this.defaultSpecPretty;
    this._refresh();
    this._renderScenarios();

    this.editor.addEventListener('input', () => {
      this._clearError();
      this._refresh();
    });
    this.baseUrlInput.addEventListener('input', () => this._refreshWarning());
    this.prefixInput.addEventListener('input', () => this._refreshStats());

    this.upload.addEventListener('change', (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        const text = String(reader.result);
        this.editor.value = looksLikeJson(text) ? pretty(text) : text;
        this.specName = file.name;
        this.nameEl.textContent = file.name;
        this._clearError();
        this._refresh();
      };
      reader.onerror = () => this._showError('Could not read file: ' + (reader.error?.message || 'unknown'));
      reader.readAsText(file);
      this.upload.value = '';
    });

    this.reset.addEventListener('click', () => {
      this.editor.value = this.defaultSpecPretty;
      this.specName = DEFAULT_SPEC_NAME;
      this.nameEl.textContent = DEFAULT_SPEC_NAME;
      this.prefixInput.value = '';
      this.baseUrlInput.value = '';
      this._clearError();
      this._setActiveScenario(null);
      this._refresh();
    });

    this.cta.addEventListener('click', async () => {
      const spec = this.editor.value.trim();
      if (!spec) {
        this._showError('Spec is empty. Pick a scenario above, or paste an OpenAPI document.');
        return;
      }
      const prefix = this.prefixInput.value.trim();
      const baseUrl = this.baseUrlInput.value.trim();
      const usesBundled = this._editorMatchesDefault();
      this.cta.disabled = true;
      this.cta.innerHTML = '<span class="cta-icon">⏳</span> Generating…';
      try {
        await this.onCreate({
          spec: usesBundled ? null : spec,
          specName: usesBundled ? null : this.specName,
          prefix,
          baseUrl,
          previewSpec: spec,
          scenario: this.activeScenario,
        });
      } catch (e) {
        this._showError(e.message || 'Generation failed');
        this.cta.disabled = false;
        this.cta.innerHTML = '<span class="cta-icon">✨</span> Create MCP Server';
      }
    });
  }

  _renderScenarios() {
    this.scenarioRoot.innerHTML = '';
    for (const scenario of scenarios.values()) {
      const chip = el('button', {
        class: `scenario-chip scenario-${scenario.accent}`,
        'data-scenario': scenario.id,
        onClick: () => this._pickScenario(scenario),
      },
        el('span', { class: 'scenario-icon', text: scenario.icon }),
        el('div', { class: 'scenario-text' },
          el('div', { class: 'scenario-label', text: scenario.label }),
          el('div', { class: 'scenario-subtitle', text: scenario.subtitle }),
        ),
      );
      this.scenarioRoot.appendChild(chip);
    }
  }

  async _pickScenario(scenario) {
    this._clearError();
    this._setActiveScenario(scenario);
    if (scenario.clearEditor) {
      this.editor.value = '';
      this.specName = scenario.specName || 'custom-spec';
      this.nameEl.textContent = this.specName;
      this.editor.focus();
      this._refresh();
      return;
    }
    if (!scenario.specUrl) {
      this.editor.value = this.defaultSpecPretty;
      this.specName = DEFAULT_SPEC_NAME;
      this.nameEl.textContent = DEFAULT_SPEC_NAME;
      this._refresh();
      return;
    }
    try {
      const text = await fetchScenarioSpec(scenario);
      this.editor.value = looksLikeJson(text) ? pretty(text) : text;
      this.specName = scenario.specName;
      this.nameEl.textContent = scenario.specName;
      this._refresh();
    } catch (e) {
      this._showError(e.message);
    }
  }

  _setActiveScenario(scenario) {
    this.activeScenario = scenario;
    // mark the chip
    this.scenarioRoot.querySelectorAll('.scenario-chip').forEach((c) => c.classList.remove('is-active'));
    if (scenario) {
      const chip = this.scenarioRoot.querySelector(`[data-scenario="${CSS.escape(scenario.id)}"]`);
      if (chip) chip.classList.add('is-active');
    }
    bus.emit(EVENTS.SCENARIO_ACTIVATED, scenario);
  }

  _refresh() {
    this._refreshStats();
    this._refreshWarning();
  }

  _refreshStats() {
    const text = this.editor.value;
    const kb = (new TextEncoder().encode(text).length / 1024).toFixed(1);
    const ops = countOperations(text);
    this.statsEl.textContent = ops != null
      ? `${kb} KB · ${ops} operations`
      : `${kb} KB · YAML (parsed server-side)`;
  }

  _refreshWarning() {
    this._clearWarn();
    if (this._editorMatchesDefault()) return;
    if (!this.editor.value.trim()) return;
    const info = inspectServers(this.editor.value);
    if (!info.parsed) return;
    if (info.hasAbsolute) {
      this.baseUrlInput.classList.remove('needs-attention');
      return;
    }
    if (this.baseUrlInput.value.trim()) {
      this.baseUrlInput.classList.remove('needs-attention');
      return;
    }
    const msg = info.count === 0
      ? 'This spec has <strong>no servers[]</strong> entry. Set the <strong>Backend base URL</strong> below before generating, otherwise tool calls will fail.'
      : `This spec only has relative server URLs (no <code>http(s)://</code>). Set the <strong>Backend base URL</strong> below before generating.`;
    this.warnEl.innerHTML = msg;
    this.warnEl.classList.remove('hidden');
    this.baseUrlInput.classList.add('needs-attention');
  }

  _editorMatchesDefault() {
    return this.editor.value.trim() === this.defaultSpecPretty.trim();
  }

  _showError(message) {
    this.errorEl.textContent = message;
    this.errorEl.classList.remove('hidden');
  }
  _clearError() {
    this.errorEl.classList.add('hidden');
    this.errorEl.textContent = '';
  }
  _clearWarn() {
    this.warnEl.classList.add('hidden');
    this.warnEl.innerHTML = '';
  }
}

async function generateAndReveal({ spec, specName, prefix, baseUrl, previewSpec, scenario, specPanel, toolsPanel }) {
  const body = {};
  if (spec) body.spec = spec;
  if (specName) body.specName = specName;
  if (prefix) body.prefix = prefix;
  if (baseUrl) body.baseUrl = baseUrl;
  const res = await fetch('/api/generate', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    let msg = `Server returned ${res.status}`;
    try {
      const errBody = await res.json();
      if (errBody && errBody.error && errBody.error.message) msg = errBody.error.message;
    } catch {}
    throw new Error(msg);
  }
  const result = await res.json();

  const landing = document.getElementById('landing');
  const workspace = document.getElementById('workspace');
  landing.classList.add('fade-out');
  await new Promise((r) => setTimeout(r, 260));
  landing.classList.add('hidden');
  workspace.classList.remove('hidden');
  workspace.classList.add('reveal');
  document.getElementById('back-to-landing').classList.remove('hidden');

  specPanel.update({ specText: previewSpec });
  await new Promise((r) => setTimeout(r, 180));
  toolsPanel.showGeneratedResult(result, { spec, specName, scenario });
}

function wireBackToLanding() {
  const btn = document.getElementById('back-to-landing');
  btn.addEventListener('click', () => {
    document.body.classList.add('fade-leave');
    setTimeout(() => location.reload(), 220);
  });
}

async function boot() {
  renderClientButtons();
  wireBackToLanding();

  const specPanel = new SpecPanel();
  const toolsPanel = new ToolsPanel();
  const tryItPanel = new TryItPanel();
  specPanel.mount();
  toolsPanel.mount();
  tryItPanel.mount();

  const defaultSpecText = await preloadSpec();
  const landing = new LandingController({
    defaultSpecText,
    onCreate: (opts) => generateAndReveal({ ...opts, specPanel, toolsPanel }),
  });
  landing.mount();
}

boot();
