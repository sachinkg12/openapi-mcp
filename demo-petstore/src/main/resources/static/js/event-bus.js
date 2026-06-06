// Pub/sub used by panels to coordinate without referencing each other.
// New panels subscribe to existing events; new events are added by publishers
// without editing subscribers.

class EventBus {
  constructor() {
    this._handlers = new Map();
  }
  on(event, handler) {
    if (!this._handlers.has(event)) this._handlers.set(event, new Set());
    this._handlers.get(event).add(handler);
    return () => this._handlers.get(event).delete(handler);
  }
  emit(event, payload) {
    const set = this._handlers.get(event);
    if (!set) return;
    for (const h of set) {
      try { h(payload); } catch (e) { console.error(`bus handler for ${event}`, e); }
    }
  }
}

export const bus = new EventBus();

export const EVENTS = {
  TOOL_SELECTED:        'tool-selected',
  TOOL_INVOKED:         'tool-invoked',
  GENERATION_STARTED:   'generation-started',
  GENERATION_COMPLETED: 'generation-completed',
  GENERATION_FAILED:    'generation-failed',
  SCENARIO_ACTIVATED:   'scenario-activated',
};
