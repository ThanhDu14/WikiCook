import { expect, test } from '@playwright/test';

/**
 * Spec 011 US3 and US4 on the real Docker Compose stack (`E2E_BASE_URL=http://localhost:3000 npx playwright test stack-account`):
 * nginx, the Spring backend and PostgreSQL, no fake API. A new account is registered over the API; the rest is the browser. Google
 * is not configured on the local stack, so the Google re-authentication is checked only up to the link and the fallback.
 */

const PASSWORD = 'Current-pass-1';
const NEW_PASSWORD = 'Banhmi2026new';

async function newAccount(request: import('@playwright/test').APIRequestContext) {
  const email = `stack-${Date.now()}-${Math.floor(Math.random() * 1e6)}@test.wikicook.local`;
  const response = await request.post('/api/v1/auth/register', {
    data: { displayName: 'Người thử', email, password: PASSWORD, confirmPassword: PASSWORD },
    headers: { 'X-WikiCook-Client': 'web' },
  });
  expect(response.status()).toBe(201);
  return email;
}

async function signIn(page: import('@playwright/test').Page, email: string, password: string) {
  await page.goto('/login');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Đăng nhập' }).first().click();
}

test.describe('real stack: US3 and US4', () => {
  test('US3: change the password in the browser; the old password stops working, the new one signs in', async ({ page, request, browser }) => {
    const email = await newAccount(request);
    await signIn(page, email, PASSWORD);
    await page.waitForURL((url) => !url.pathname.startsWith('/login'));
    // a second browser session of the same account
    const other = await browser.newPage({ baseURL: page.url().split('/').slice(0, 3).join('/') });
    await signIn(other, email, PASSWORD);
    await other.waitForURL((url) => !url.pathname.startsWith('/login'));

    await page.goto('/profile/security');
    await page.getByLabel('Mật khẩu hiện tại', { exact: true }).fill('Wrong-pass-9');
    await page.getByLabel('Mật khẩu mới', { exact: true }).fill(NEW_PASSWORD);
    await page.getByLabel('Nhập lại mật khẩu mới').fill(NEW_PASSWORD);
    await page.getByRole('button', { name: 'Đổi mật khẩu' }).click();
    await expect(page.getByText('Mật khẩu hiện tại không đúng.')).toBeVisible();
    await expect(page.getByLabel('Mật khẩu hiện tại', { exact: true })).toHaveValue('');

    await page.getByLabel('Mật khẩu hiện tại', { exact: true }).fill(PASSWORD);
    await page.getByLabel('Mật khẩu mới', { exact: true }).fill(NEW_PASSWORD);
    await page.getByLabel('Nhập lại mật khẩu mới').fill(NEW_PASSWORD);
    await page.getByRole('button', { name: 'Đổi mật khẩu' }).click();
    await expect(page.getByText(/Đã đổi mật khẩu\. Các thiết bị khác đã bị đăng xuất/)).toBeVisible();

    const old = await request.post('/api/v1/auth/login', { data: { email, password: PASSWORD, rememberMe: false }, headers: { 'X-WikiCook-Client': 'web' } });
    const fresh = await request.post('/api/v1/auth/login', { data: { email, password: NEW_PASSWORD, rememberMe: false }, headers: { 'X-WikiCook-Client': 'web' } });
    expect([old.status(), fresh.status()]).toEqual([401, 200]);
    await other.close();
  });

  test('US4: delete the account in the browser; it lands on /goodbye, the account is gone and its email can register again', async ({ page, request }) => {
    const email = await newAccount(request);
    await signIn(page, email, PASSWORD);
    await page.waitForURL((url) => !url.pathname.startsWith('/login'));

    await page.goto('/profile/delete');
    const button = page.getByRole('button', { name: 'Xóa tài khoản vĩnh viễn' });
    await page.getByLabel('Mật khẩu của bạn', { exact: true }).fill(PASSWORD);
    await page.getByLabel(/Gõ DELETE/).fill('delete');
    await expect(button).toBeDisabled();
    await page.getByLabel(/Gõ DELETE/).fill('DELETE');
    await button.click();

    await expect(page).toHaveURL(/\/goodbye$/);
    await expect(page.getByRole('heading', { name: /Tạm biệt/ })).toBeVisible();
    const login = await request.post('/api/v1/auth/login', { data: { email, password: PASSWORD, rememberMe: false }, headers: { 'X-WikiCook-Client': 'web' } });
    expect(login.status()).toBe(401);
    const again = await request.post('/api/v1/auth/register', {
      data: { displayName: 'Lại', email, password: PASSWORD, confirmPassword: PASSWORD },
      headers: { 'X-WikiCook-Client': 'web' },
    });
    expect(again.status()).toBe(201);
  });

  test('US4: the account menu entries are links, and the Google-only path is not offered to an account with a password', async ({ page, request }) => {
    const email = await newAccount(request);
    await signIn(page, email, PASSWORD);
    await page.waitForURL((url) => !url.pathname.startsWith('/login'));

    await page.goto('/profile');
    const menu = page.getByRole('navigation', { name: 'Tài khoản' });
    await expect(menu.getByRole('link', { name: 'Mật khẩu và bảo mật' })).toHaveAttribute('href', '/profile/security');
    await expect(menu.getByRole('link', { name: 'Xóa tài khoản' })).toHaveAttribute('href', '/profile/delete');
    await page.goto('/profile/security');
    await expect(page.getByRole('heading', { name: 'Đổi mật khẩu', level: 2 })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Xác thực lại với Google' })).toHaveCount(0);
  });
});
