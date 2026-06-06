import { scenarios } from './scenario.js';

scenarios.register('countries', {
  id: 'countries',
  label: 'Search · REST Countries',
  subtitle: 'Path-param search, real data, fun results',
  accent: 'navy',
  icon: '🌍',
  specUrl: '/sample-specs/03-restcountries.yaml',
  specName: '03-restcountries.yaml',
  quickCalls: [
    { label: 'India',          toolName: 'countries_searchByName',   args: { name: 'india' } },
    { label: 'Currency: INR',  toolName: 'countries_listByCurrency', args: { currency: 'inr' } },
    { label: 'All of Asia',    toolName: 'countries_listByRegion',   args: { region: 'asia' } },
  ],
});
