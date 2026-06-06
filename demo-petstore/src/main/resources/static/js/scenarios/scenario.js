// DemoScenario registry. Each scenario is a one-click demo path:
// the spec to load and the prefilled call(s) to invoke against it.
// Adding a scenario = new file + one register() call.
// Existing scenarios are not edited. OCP.
//
// Shape:
//   {
//     id: 'string',
//     label: 'Short title',
//     subtitle: 'one line',
//     accent: 'teal' | 'amber' | 'rust' | 'navy' | 'violet',
//     icon: '✨',
//     specUrl: '/sample-specs/02-pokeapi.yaml' | null (null = use bundled petstore),
//     specName: 'pokeapi.yaml',
//     // Optional list of pre-baked tool calls that show up as Quick Try
//     // buttons after generation. The toolName lookup is exact.
//     quickCalls: [
//       { label: 'Pikachu', toolName: 'pokeapi_getPokemon', args: { name: 'pikachu' } }
//     ],
//   }

import { Registry } from '../registry.js';

export const scenarios = new Registry('DemoScenario');
