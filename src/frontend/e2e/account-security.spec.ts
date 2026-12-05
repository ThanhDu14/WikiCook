import { expect, test, type Page } from '@playwright/test';
import { FakeAuthApi } from './fakeAuthApi';

/**
 * Spec 011 T131 (US3, US4) in a real browser, on the fake backend of `FakeAuthApi` plus the routes of the new endpoints
 * (registered after it, so they win): change password, delete the account, close a banned account with the closure token.
 */

type Seen = { method: string; path: string; body: unknown };

/** Opens `path` with a signed-in fake backend whose password, deletion and closure endpoints answer as the server would. */
async function open(page: Page, path: string, afterRoutes?: () => Promise<unknown>) {
  const api = new FakeAuthApi({ signedIn: true });
  await api.install(page);
  const seen: Seen[] = [];
  await page.route('**/api/v1/me/password', async (route) => {
    seen.push({ method: 'POST', path: '/me/password', body: route.request().postDataJSON() });
    await route.fulfill({ status: 204 });
  });
  await page.route('**/api/v1/me/deletion', async (route) => {
    seen.push({ method: 'POST', path: '/me/deletion', body: route.request().postDataJSON() });
    await route.fulfill({ status: 204 });
  });
  await page.route('**/api/v1/auth/reauthenticate', async (route) => {
    seen.push({ method: 'POST', path: '/auth/reauthenticate', body: route.request().postDataJSON() });
    await route.fulfill({ status: 204 });
  });
  await page.route('**/api/v1/account-closure', async (route) => {
    seen.push({ method: 'POST', path: '/account-closure', body: route.request().postDataJSON() });
    await route.fulfill({ status: 204 });
  });
  await afterRoutes?.(); // routes registered last answer first
  await page.goto(path);
  return seen;
}

test.describe('US3 – change password', () => {
  test('the menu opens "Mật khẩu và bảo mật"; the form is filled by keyboard and a change is sent once', async ({ page }) => {
    const seen = await open(page, '/profile');

    await page.getByRole('navigation', { name: 'Tài khoản' }).getByRole('link', { name: 'Mật khẩu và bảo mật' }).click();
    await expect(page).toHaveURL(/\/profile\/security$/);
    await page.getByLabel('Mật khẩu hiện tại', { exact: true }).fill('Current-pass-1');
    await page.keyboard.press('Tab'); // the show/hide button
    await page.getByLabel('Mật khẩu mới', { exact: true }).fill('Banhmi2026new');
    await page.getByLabel('Nhập lại mật khẩu mới').fill('Banhmi2026new');
    await page.getByLabel('Nhập lại mật khẩu mới').press('Enter');

    await expect(page.getByText(/Đã đổi mật khẩu\. Các thiết bị khác đã bị đăng xuất/)).toBeVisible();
    expect(seen.filter((call) => call.path === '/me/password')).toEqual([
      { method: 'POST', path: '/me/password', body: { currentPassword: 'Current-pass-1', newPassword: 'Banhmi2026new', confirmPassword: 'Banhmi2026new' } },
    ]);
    await expect(page.getByLabel('Mật khẩu hiện tại', { exact: true })).toHaveValue('');
  });

  test('the security page fits 360 px without a horizontal scroll, and its fields are at least 44 px high @phone', async ({ page }) => {
    await open(page, '/profile/security');
    await expect(page.getByRole('heading', { name: 'Đổi mật khẩu', level: 2 })).toBeVisible();

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow).toBeLessThanOrEqual(0);
    const box = await page.getByRole('button', { name: 'Đổi mật khẩu' }).boundingBox();
    expect(box!.height).toBeGreaterThanOrEqual(44);
  });
});

test.describe('US4 – delete the account', () => {
  test('the button waits for DELETE; the password is proved, the account deleted, and the user lands on /goodbye', async ({ page }) => {
    const seen = await open(page, '/profile/delete');
    const button = page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' });
    await expect(page.getByRole('region', { name: 'Sẽ bị xóa' })).toBeVisible();
    await expect(page.getByRole('region', { name: 'Được giữ lại, ẩn danh' })).toBeVisible();

    await page.getByLabel('Mật khẩu của bạn', { exact: true }).fill('Current-pass-1');
    await page.getByLabel(/Gõ DELETE/).fill('delete');
    await expect(button).toBeDisabled();
    await page.getByLabel(/Gõ DELETE/).fill('DELETE');
    await expect(button).toBeEnabled();
    await button.click();

    await expect(page).toHaveURL(/\/goodbye$/);
    await expect(page.getByRole('heading', { name: /Tạm biệt/ })).toBeVisible();
    expect(seen.map((call) => call.path)).toEqual(['/auth/reauthenticate', '/me/deletion']);
  });

  test('the last Administrator is told to appoint another one, and stays on the page', async ({ page }) => {
    await open(page, '/profile/delete', () =>
      page.route('**/api/v1/me/deletion', (route) =>
        route.fulfill({ status: 409, contentType: 'application/problem+json', json: { status: 409, code: 'LAST_ADMINISTRATOR' } }),
      ),
    );
    await page.getByLabel('Mật khẩu của bạn', { exact: true }).fill('Current-pass-1');
    await page.getByLabel(/Gõ DELETE/).fill('DELETE');

    await page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' }).click();

    await expect(page.getByRole('alert')).toContainText('chỉ định một Quản trị viên khác');
    await expect(page).toHaveURL(/\/profile\/delete$/);
  });
});

test.describe('US4 – a banned account closes itself (FR-037b)', () => {
  test('the link from the account-status page carries the token in the fragment; it is removed, then the account is closed', async ({ page }) => {
    const api = new FakeAuthApi({ login: 'banned' });
    await api.install(page);
    const seen: Seen[] = [];
    await page.route('**/api/v1/account-closure', async (route) => {
      seen.push({ method: 'POST', path: '/account-closure', body: route.request().postDataJSON() });
      await route.fulfill({ status: 204 });
    });

    await page.goto('/account-status#code=ACCOUNT_BANNED&reason=Spam&closureToken=tok-123');
    await page.getByRole('link', { name: 'Đóng tài khoản' }).click();

    await expect(page).toHaveURL(/\/account-closure$/); // the token is gone from the address
    await page.getByLabel(/Gõ DELETE/).fill('DELETE');
    await page.getByRole('button', { name: 'Đóng tài khoản vĩnh viễn' }).click();

    await expect(page).toHaveURL(/\/goodbye$/);
    expect(seen).toEqual([{ method: 'POST', path: '/account-closure', body: { closureToken: 'tok-123', confirmation: 'DELETE' } }]);
  });
});
