import { defineConfig, devices } from '@playwright/test';

/** Opt-in real API checks. Point ONLY at a disposable stack; each test creates synthetic accounts/drafts. */
export default defineConfig({
  testDir: './e2e',
  testMatch: 'recipe-editor-recovery.spec.ts',
  workers: 1,
  retries: 0,
  outputDir: process.env.RECIPE_RECOVERY_OUTPUT ?? 'test-results/recipe-recovery',
  reporter: [['list']],
  use: {
    baseURL: process.env.LIVE_UI_URL ?? 'http://localhost:18000',
    locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh',
    screenshot: 'only-on-failure', trace: 'off',
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } } },
    { name: 'phone-360', use: { ...devices['Desktop Chrome'], viewport: { width: 360, height: 800 } } },
  ],
});
