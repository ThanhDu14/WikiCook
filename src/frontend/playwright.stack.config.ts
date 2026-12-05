import { defineConfig, devices } from '@playwright/test';

/**
 * Browser checks on the real Docker Compose stack (nginx, Spring, PostgreSQL, Mailpit), kept apart from `npm run e2e`, which runs on
 * Vite with a fake API: `E2E_BASE_URL=http://localhost:3000 npx playwright test -c playwright.stack.config.ts` (spec 010 T196, E-12).
 */
export default defineConfig({
  testDir: './e2e-stack',
  fullyParallel: false,
  workers: 1,
  reporter: [['list']],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:3000',
    locale: 'vi-VN',
    timezoneId: 'Asia/Ho_Chi_Minh',
    trace: 'retain-on-failure',
  },
  projects: [{ name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } } }],
});
