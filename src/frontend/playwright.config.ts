import { defineConfig, devices } from '@playwright/test';

/**
 * End-to-end tests of the meal planner in a real browser (030). The API is faked per test with `page.route`
 * (e2e/fakeApi.ts), so no backend or database is needed: `npm run e2e`.
 */
const PORT = 5175;

/**
 * `E2E_BASE_URL=http://localhost:3000 npx playwright test csp` runs the security-header checks (e2e/csp.spec.ts) against the
 * nginx of the Compose stack, which is the only place where the headers exist (spec 010 T175a). Without the variable that
 * file is skipped and everything else runs on Vite as before.
 */
const STACK = process.env.E2E_BASE_URL;

export default defineConfig({
  testDir: './e2e',
  ...(STACK ? { testMatch: /(csp|stack-account).spec.ts/ } : { testIgnore: /(csp|stack-account).spec.ts/ }),
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  reporter: [['list'], ['html', { open: 'never', outputFolder: 'playwright-report' }]],
  use: {
    baseURL: STACK ?? `http://localhost:${PORT}`,
    locale: 'vi-VN',
    timezoneId: 'Asia/Ho_Chi_Minh',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    // `SLOWMO=500 npm run e2e -- --headed --workers=1` to watch the browser
    launchOptions: { slowMo: Number(process.env.SLOWMO ?? 0) },
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } }, grepInvert: /@phone/ },
    { name: 'phone', use: { ...devices['Pixel 5'], viewport: { width: 360, height: 800 } }, grep: /@phone/ },
  ],
  webServer: STACK
    ? undefined
    : {
        command: `npx vite --port ${PORT} --strictPort`,
        url: `http://localhost:${PORT}`,
        reuseExistingServer: !process.env.CI,
        timeout: 60_000,
      },
});
