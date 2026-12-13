import { defineConfig, devices } from '@playwright/test';

/** Isolated Vite mock integration: no existing dev server or real backend can be reused. */
export default defineConfig({
  testDir: './e2e', testMatch: 'mock-recipe-detail.spec.ts', fullyParallel: false, workers: 1,
  forbidOnly: !!process.env.CI, retries: 0,
  reporter: [['list'], ['json', { outputFile: 'test-results/recipe-mock-results.json' }]],
  use: {
    baseURL: 'http://127.0.0.1:5193', locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh',
    trace: 'retain-on-failure', screenshot: 'only-on-failure',
  },
  projects: [{ name: 'mock-api-chromium', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } } }],
  webServer: {
    command: 'npx vite --mode mock --host 127.0.0.1 --port 5193 --strictPort',
    url: 'http://127.0.0.1:5193', reuseExistingServer: false, timeout: 60_000,
    env: { VITE_API_PROXY_TARGET: 'http://127.0.0.1:9' },
  },
});
