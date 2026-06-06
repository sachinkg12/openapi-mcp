import { scenarios } from './scenario.js';

scenarios.register('petstore-happy', {
  id: 'petstore-happy',
  label: 'Happy path · Petstore',
  subtitle: '19 tools, real backend, instant success',
  accent: 'teal',
  icon: '🐶',
  specUrl: null,                       // null = bundled petstore
  specName: 'petstore-openapi.json',
  quickCalls: [
    { label: 'Find pet #10 (doggie)',  toolName: 'petstore_getPetById',       args: { petId: 10 } },
    { label: 'List available pets',    toolName: 'petstore_findPetsByStatus', args: { status: 'available' } },
    { label: 'Inventory by status',    toolName: 'petstore_getInventory',     args: {} },
  ],
});
