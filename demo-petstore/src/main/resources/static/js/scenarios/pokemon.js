import { scenarios } from './scenario.js';

scenarios.register('pokemon', {
  id: 'pokemon',
  label: 'Different domain · PokeAPI',
  subtitle: 'Same engine, completely different spec',
  accent: 'amber',
  icon: '⚡',
  specUrl: '/sample-specs/02-pokeapi.yaml',
  specName: '02-pokeapi.yaml',
  quickCalls: [
    { label: 'Pikachu',          toolName: 'pokeapi_getPokemon', args: { name: 'pikachu' } },
    { label: 'Charizard',        toolName: 'pokeapi_getPokemon', args: { name: 'charizard' } },
    { label: 'Electric type',    toolName: 'pokeapi_getType',    args: { name: 'electric' } },
  ],
});
