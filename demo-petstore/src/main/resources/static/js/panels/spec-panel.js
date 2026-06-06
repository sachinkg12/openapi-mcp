import { el } from '../schema/dom.js';
import { bus, EVENTS } from '../event-bus.js';

export class SpecPanel {
  mount() {
    this.section = document.getElementById('spec-panel');
    this.body = document.getElementById('spec-body');
    this.meta = document.getElementById('spec-meta');
    // Subscribe to the generation lifecycle to play a scanning animation while
    // the backend re-runs the pipeline. New panels can subscribe to the same
    // events without editing this one.
    bus.on(EVENTS.GENERATION_STARTED, () => this._scan());
  }

  update({ specText }) {
    this.body.innerHTML = '';
    let pretty;
    try { pretty = JSON.stringify(JSON.parse(specText), null, 2); }
    catch { pretty = specText; }
    const lines = pretty.split('\n').length;
    this.meta.textContent = `${lines.toLocaleString()} lines · JSON`;
    const pre = el('pre', { class: 'language-json' },
      el('code', { class: 'language-json' }, pretty));
    this.body.appendChild(pre);
    if (window.Prism) window.Prism.highlightElement(pre.querySelector('code'));
  }

  _scan() {
    if (!this.section) return;
    this.section.classList.remove('spec-scan');
    // force reflow so the animation restarts on consecutive clicks
    void this.section.offsetWidth;
    this.section.classList.add('spec-scan');
    setTimeout(() => this.section.classList.remove('spec-scan'), 1500);
  }
}
