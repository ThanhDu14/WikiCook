import { execFileSync } from 'node:child_process';
import { resolve } from 'node:path';
import { expect, test, type APIRequestContext, type Browser, type Page } from '@playwright/test';

/**
 * Spec 010 FR-022b, acceptance E-12 and spec 011 US3-6, US4-1 on the real Docker Compose stack
 * (`E2E_BASE_URL=http://localhost:3000 npx playwright test -c playwright.stack.config.ts`, run from src/frontend): nginx, Spring, PostgreSQL and Mailpit
 * (`MAILPIT_URL`, default http://localhost:8025). There is no Google on the local stack, so a new account is registered with a
 * password and turned into a Google-only account in the database (no password, a `google_sub`); the signed-in browser session stays.
 * The link of the mail is opened in a second browser context, which is what "another browser" means for the server.
 */

const PASSWORD = 'Current-pass-1';
const NEW_PASSWORD = 'Banhmi2026new';
const MAILPIT = process.env.MAILPIT_URL ?? 'http://localhost:8025';
const ROOT = resolve(process.cwd(), '..', '..');

function sql(statement: string) {
  execFileSync('docker', ['compose', 'exec', '-T', 'db', 'psql', '-U', 'wikicook', '-d', 'wikicook', '-c', statement], { cwd: ROOT });
}

async function googleOnlyAccount(request: APIRequestContext, page: Page) {
  const email = `link-${Date.now()}-${Math.floor(Math.random() * 1e6)}@test.wikicook.local`;
  const registered = await request.post('/api/v1/auth/register', {
    data: { displayName: 'Người thử', email, password: PASSWORD, confirmPassword: PASSWORD },
    headers: { 'X-WikiCook-Client': 'web' },
  });
  expect(registered.status()).toBe(201);
  sql(`UPDATE users SET email_verified_at = now() WHERE email = '${email}'`);
  await page.goto('/login');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Mật khẩu', { exact: true }).fill(PASSWORD);
  await page.getByRole('button', { name: 'Đăng nhập' }).first().click();
  await page.waitForURL((url) => !url.pathname.startsWith('/login'));
  sql(`UPDATE users SET password_hash = NULL, google_sub = 'sub-${Date.now()}' WHERE email = '${email}'`);
  return email;
}

/** The link of the newest mail to this address, read from Mailpit. */
async function linkFromMail(request: APIRequestContext, email: string) {
  for (let attempt = 0; attempt < 20; attempt++) {
    const found = await request.get(`${MAILPIT}/api/v1/search`, { params: { query: `to:${email}` } });
    const messages = (await found.json()).messages as { ID: string }[];
    if (messages.length > 0) {
      const message = await (await request.get(`${MAILPIT}/api/v1/message/${messages[0].ID}`)).json();
      const match = /http\S+\/reauth\/confirm#token=\S+/.exec(message.Text as string);
      if (match) return match[0];
    }
    await new Promise((resolve) => setTimeout(resolve, 500));
  }
  throw new Error('no re-authentication mail arrived');
}

async function confirmInOtherBrowser(browser: Browser, link: string) {
  const context = await browser.newContext();
  const other = await context.newPage();
  await other.goto(link);
  await expect(other).toHaveURL(/\/reauth\/confirm$/); // the token left the address bar
  await other.getByRole('button', { name: 'Xác nhận' }).click();
  await expect(other.getByRole('heading', { name: 'Đã xác nhận' })).toBeVisible();
  await context.close();
}

test.describe('real stack: Google-only account confirms with an e-mailed link', () => {
  test('US3-6: before the link the password is refused; the link opened in another browser lets the first password be set', async ({ page, request, browser }) => {
    const email = await googleOnlyAccount(request, page);
    await page.goto('/profile/security');
    await expect(page.getByRole('heading', { name: 'Đặt mật khẩu', level: 2 })).toBeVisible();

    await page.getByLabel('Mật khẩu mới', { exact: true }).fill(NEW_PASSWORD);
    await page.getByLabel('Nhập lại mật khẩu mới').fill(NEW_PASSWORD);
    await page.getByRole('button', { name: 'Đặt mật khẩu' }).click();
    await expect(page.getByText(/Chưa xác nhận hoặc đã quá 5 phút/)).toBeVisible();

    await page.getByRole('button', { name: 'Gửi link xác nhận' }).click();
    await expect(page.getByText(/link xác nhận đang trên đường tới/)).toBeVisible();
    await confirmInOtherBrowser(browser, await linkFromMail(request, email));

    await page.getByLabel('Mật khẩu mới', { exact: true }).fill(NEW_PASSWORD);
    await page.getByLabel('Nhập lại mật khẩu mới').fill(NEW_PASSWORD);
    await page.getByRole('button', { name: 'Đặt mật khẩu' }).click();
    await expect(page.getByText(/Đã đặt mật khẩu/)).toBeVisible();

    const signIn = await request.post('/api/v1/auth/login', { data: { email, password: NEW_PASSWORD, rememberMe: false }, headers: { 'X-WikiCook-Client': 'web' } });
    expect(signIn.status()).toBe(200);
  });

  test('US4-1, US4-2: deleting is refused before the link; after it the account is deleted and the user lands on /goodbye', async ({ page, request, browser }) => {
    const email = await googleOnlyAccount(request, page);
    await page.goto('/profile/delete');
    await expect(page.getByLabel('Mật khẩu của bạn', { exact: true })).toHaveCount(0);

    await page.getByLabel(/Gõ DELETE/).fill('DELETE');
    await page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' }).click();
    await expect(page.getByText(/Chưa xác nhận hoặc đã quá 5 phút/)).toBeVisible();
    await expect(page).toHaveURL(/\/profile\/delete$/);

    await page.getByRole('button', { name: 'Gửi link xác nhận' }).click();
    await confirmInOtherBrowser(browser, await linkFromMail(request, email));

    await page.getByLabel(/Gõ DELETE/).fill('DELETE');
    await page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' }).click();
    await expect(page).toHaveURL(/\/goodbye$/);
  });

  test('E-6: the same link used twice is refused the second time, with one generic message', async ({ page, request, browser }) => {
    const email = await googleOnlyAccount(request, page);
    await page.goto('/profile/security');
    await page.getByRole('button', { name: 'Gửi link xác nhận' }).click();
    const link = await linkFromMail(request, email);
    await confirmInOtherBrowser(browser, link);

    const context = await browser.newContext();
    const again = await context.newPage();
    await again.goto(link);
    await again.getByRole('button', { name: 'Xác nhận' }).click();
    await expect(again.getByRole('heading', { name: 'Link không dùng được' })).toBeVisible();
    await context.close();
  });
});
