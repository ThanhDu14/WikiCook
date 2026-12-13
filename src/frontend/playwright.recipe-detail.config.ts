import { defineConfig } from '@playwright/test';
import base from './playwright.config';

/** Run this branch's normal Vite, with per-test HTTP fixtures and no shared/backend server reuse. */
export default defineConfig({
  ...base, testMatch: 'recipe-detail.spec.ts', fullyParallel: false, workers: 1, retries: 0,
  reporter: [['list'], ['json', { outputFile: 'test-results/recipe-detail-results.json' }]],
  use: { ...base.use, baseURL: 'http://127.0.0.1:5194' },
  webServer: {
    command: 'npx vite --host 127.0.0.1 --port 5194 --strictPort',
    url: 'http://127.0.0.1:5194', reuseExistingServer: false, timeout: 60_000,
    env: { VITE_API_PROXY_TARGET: 'http://127.0.0.1:9' },
  },
});
