// Tiny keyed registry. Used for schema field renderers, status badges, client
// targets, and tool actions. Each consumer registers entries by key; adding a
// new variant means a new file that calls `register(...)`. Existing entries
// are not edited. Open for extension, closed for modification.

export class Registry {
  constructor(name) {
    this.name = name;
    this._entries = new Map();
    this._fallback = null;
  }

  register(key, value) {
    this._entries.set(key, value);
    return this;
  }

  setFallback(value) {
    this._fallback = value;
    return this;
  }

  get(key) {
    if (this._entries.has(key)) return this._entries.get(key);
    return this._fallback;
  }

  has(key) {
    return this._entries.has(key);
  }

  values() {
    return Array.from(this._entries.values());
  }

  entries() {
    return Array.from(this._entries.entries());
  }
}
