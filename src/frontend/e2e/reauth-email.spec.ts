import { expect, test, type Page } from '@playwright/test';
import { FakeAuthApi } from './fakeAuthApi';

/**
 * Spec 010 T196 (FR-022b, acceptance E-10, E-11) and spec 011 US3-6, US4-1 in a real browser, on the fake backend: a Google-only
 * account asks for the confirmation link, the link page confirms, and the next action goes through. The real mail and the real
 * server are checked on Docker Compose by `stack-account.spec.ts` (link read from Mailpit).
 */

type Seen = { path: string; body: unknown };

async function open(page: Page, path: string, extra?: () => Promise<unknown>) {
  const api = new FakeAuthApi({ signedIn: true, hasPassword: false });
  await api.install(page);
  const seen: Seen[] = [];
  let confirmed = false;
  await page.route('**/api/v1/auth/reauth/email-link', async (route) => {
    seen.push({ path: '/auth/reauth/email-link', body: null });
    await route.fulfill({ status: 202 });
  });
  await page.route('**/api/v1/auth/reauth/email-link/confirm', async (route) => {
    seen.push({ path: '/auth/reauth/email-link/confirm', body: route.request().postDataJSON() });
    confirmed = true;
    await route.fulfill({ status: 204 });
  });
  await page.route('**/api/v1/me/password/initial', async (route) => {
    seen.push({ path: '/me/password/initial', body: route.request().postDataJSON() });
    if (!confirmed) {
      await route.fulfill({ status: 403, contentType: 'application/problem+json', json: { status: 403, code: 'REAUTH_REQUIRED' } });
      return;
    }
    await route.fulfill({ status: 204 });
  });
  await extra?.();
  await page.goto(path);
  return seen;
}

test.describe('E-10, E-11: Google-only account, confirmation by e-mail link', () => {
  test('the security page offers "Gửi link xác nhận", not a Google button; sending shows a neutral message', async ({ page }) => {
    const seen = await open(page, '/profile/security');

    await expect(page.getByRole('heading', { name: 'Đặt mật khẩu', level: 2 })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Xác thực lại với Google' })).toHaveCount(0);
    await page.getByRole('button', { name: 'Gửi link xác nhận' }).click();

    await expect(page.getByText(/link xác nhận đang trên đường tới/)).toBeVisible();
    await expect(page.getByRole('button', { name: /Gửi lại sau \d+ giây/ })).toBeDisabled();
    expect(seen.map((call) => call.path)).toEqual(['/auth/reauth/email-link']);
  });

  test('before the link is opened the password is refused with a reason; after the link page confirms it goes through', async ({ page }) => {
    const seen = await open(page, '/profile/security');
    await page.getByLabel('Mật khẩu mới', { exact: true }).fill('Banhmi2026new');
    await page.getByLabel('Nhập lại mật khẩu mới').fill('Banhmi2026new');
    await page.getByRole('button', { name: 'Đặt mật khẩu' }).click();
    await expect(page.getByText(/Chưa xác nhận hoặc đã quá 5 phút/)).toBeVisible();

    // the link of the mail; the page needs no sign-in, so another browser would see the same
    await page.goto('/reauth/confirm#token=from-the-mail');
    await expect(page).toHaveURL(/\/reauth\/confirm$/); // the token left the address bar
    await page.getByRole('button', { name: 'Xác nhận' }).click();
    await expect(page.getByRole('heading', { name: 'Đã xác nhận' })).toBeVisible();
    await page.goto('/profile/security');

    await page.getByLabel('Mật khẩu mới', { exact: true }).fill('Banhmi2026new');
    await page.getByLabel('Nhập lại mật khẩu mới').fill('Banhmi2026new');
    await page.getByRole('button', { name: 'Đặt mật khẩu' }).click();
    await expect(page.getByText(/Đã đặt mật khẩu/)).toBeVisible();
    expect(seen.find((call) => call.path === '/auth/reauth/email-link/confirm')?.body).toEqual({ token: 'from-the-mail' });
  });

  test('the delete page offers the link too, with no password field', async ({ page }) => {
    await open(page, '/profile/delete');

    await expect(page.getByRole('button', { name: 'Gửi link xác nhận' })).toBeVisible();
    await expect(page.getByLabel('Mật khẩu của bạn', { exact: true })).toHaveCount(0);
    await expect(page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' })).toBeDisabled();
  });

  test('a link page without a token says the link is broken; it fits 360 px @phone', async ({ page }) => {
    await open(page, '/reauth/confirm');

    await expect(page.getByRole('heading', { name: 'Link không hợp lệ' })).toBeVisible();
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow).toBeLessThanOrEqual(0);
  });
});
