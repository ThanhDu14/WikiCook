import path from 'node:path';
import { defineConfig, devices } from '@playwright/test';

// Explicit opt-in: these tests create synthetic users, recipes and moderation actions.
if (process.env.S94_DISPOSABLE !== 'YES') throw new Error('Requires S94_DISPOSABLE=YES for an isolated test stack');
for (const name of ['RECIPE_EDITOR_WEB_URL', 'LIVE_API_URL', 'LIVE_MAIL_URL']) {
  const value = process.env[name];
  if (!value || !['127.0.0.1', 'localhost'].includes(new URL(value).hostname)) {
    throw new Error(`${name} must identify a loopback-only disposable test service`);
  }
}
const output = path.resolve(process.env.RECIPE_EDITOR_EVIDENCE_DIR ?? 'test-results/recipe-editor-stack');

export default defineConfig({
  testDir: './e2e',
  testMatch: /recipe-editor(?:-main|-live|-handoff)?\.spec\.ts/,
  fullyParallel: false,
  workers: 1,
  retries: 0,
  outputDir: path.join(output, 'playwright-artifacts'),
  reporter: [['list'], ['json', { outputFile: path.join(output, 'playwright-results.json') }]],
  use: {
    baseURL: process.env.RECIPE_EDITOR_WEB_URL,
    locale: 'vi-VN',
    timezoneId: 'Asia/Ho_Chi_Minh',
    // Traces may retain cookies/tokens; publish only reviewed, redacted summaries/screenshots.
    trace: 'off',
    screenshot: 'only-on-failure',
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } }, grepInvert: /@phone/ },
    { name: 'phone', use: { ...devices['Pixel 5'], viewport: { width: 360, height: 800 } }, grep: /@phone/ },
  ],
});
