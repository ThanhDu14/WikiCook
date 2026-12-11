import { defineConfig, devices } from '@playwright/test';

/** T004: isolated HTTP fixtures; never attach to a developer's already-running server. */
export default defineConfig({
  testDir: './e2e',
  testMatch: 'recipe-dto.spec.ts',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list'], ['json', { outputFile: '../../docs/test/evidence/scrum-94-t004-2026-12-11/browser-results.json' }]],
  outputDir: 'test-results/recipe-dto',
  use: { baseURL: 'http://127.0.0.1:5195', locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh' },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } } },
    { name: '360px', use: { ...devices['Desktop Chrome'], viewport: { width: 360, height: 800 }, isMobile: true, hasTouch: true } },
  ],
  webServer: { command: 'npx vite --host 127.0.0.1 --port 5195 --strictPort', url: 'http://127.0.0.1:5195', reuseExistingServer: false },
});
