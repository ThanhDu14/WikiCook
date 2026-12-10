import { expect, test, type APIRequestContext, type Page } from '@playwright/test';

// Opt-in: isolated backend/DB only. All accounts and data below are synthetic and disposable.
test.skip(process.env.RECIPE_EDITOR_RECOVERY !== '1', 'Requires a disposable real 060/auth backend');
test.setTimeout(90_000);
const api = process.env.LIVE_API_URL ?? 'http://localhost:18080';
const password = 'LocalWizard!2026';

async function fixture(request: APIRequestContext) {
  const email = `t030.${crypto.randomUUID()}@review.local`;
  const registered = await request.post(api + '/api/v1/auth/register', {
    data: { email, password, confirmPassword: password, displayName: 'T030 Synthetic Member' },
  });
  expect(registered.status()).toBe(201);
  const login = await request.post(api + '/api/v1/auth/login', { data: { email, password } });
  expect(login.ok()).toBe(true);
  const auth = await login.json();
  const headers = { Authorization: `Bearer ${auth.accessToken}` };
  const created = await request.post(api + '/api/v1/recipes', { headers, data: { clientDraftId: crypto.randomUUID() } });
  expect(created.ok()).toBe(true);
  const draft = await created.json();
  const input = { version: draft.version, lastWizardStep: 1, general: { title: 'Canh ban đầu trên máy chủ' },
    ingredients: [], equipmentIds: [], steps: [], video: null };
  const saved = await request.put(api + `/api/v1/recipes/${draft.id}/draft`, { headers, data: input });
  expect(saved.ok()).toBe(true);
  return { email, headers, owner: `${auth.account.id}:${email}`, draft: await saved.json() };
}
async function signIn(page: Page, email: string, redirect: string) {
  await page.goto(`/login?redirect=${encodeURIComponent(redirect)}`);
  await page.getByRole('textbox', { name: 'Email', exact: true }).fill(email);
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  await expect(page).toHaveURL(new RegExp(redirect.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '$'));
}

for (const keepLocal of [true, false]) {
  test(`real API: reopen from My Recipes and explicitly choose ${keepLocal ? 'local' : 'server'} after a remote edit`, async ({ page, request }, testInfo) => {
    const { email, headers, owner, draft } = await fixture(request);
    await signIn(page, email, '/me/recipes');
    const editedAt = new Date(Date.now() + 60_000).toISOString();
    await page.evaluate(({ owner, draft, editedAt }) => {
      localStorage.setItem(`wikicook:recipe-draft:${encodeURIComponent(owner)}:t030-local`, JSON.stringify({
        key: 't030-local', id: draft.id, status: 'DRAFT', dirty: true, issues: [], savedAt: draft.updatedAt, editedAt,
        document: { ...draft, general: { title: 'Canh trên máy này' }, lastWizardStep: 5, video: { url: 'https://youtu.be/dQw4w9WgXcQ' } },
      }));
    }, { owner, draft, editedAt });
    const changed = await request.put(api + `/api/v1/recipes/${draft.id}/draft`, { headers, data: {
      version: draft.version, lastWizardStep: 1, general: { title: 'Canh trên thiết bị khác' },
      ingredients: [], equipmentIds: [], steps: [], video: null,
    } });
    expect(changed.ok()).toBe(true);
    const remote = await changed.json();
    await page.reload();
    await expect(page.getByText('Có thay đổi chưa đồng bộ')).toBeVisible();
    await page.getByRole('link', { name: 'Tiếp tục chỉnh sửa', exact: true }).click();
    const dialog = page.getByRole('dialog', { name: 'Khôi phục bản nháp' });
    await expect(dialog).toBeVisible();
    await expect(dialog.getByText('Canh trên máy này', { exact: true })).toBeVisible();
    await expect(dialog.getByText('Canh trên thiết bị khác', { exact: true })).toBeVisible();
    await expect(dialog.locator('time')).toHaveCount(2);
    const before = await (await request.get(api + `/api/v1/recipes/${draft.id}/draft`, { headers })).json();
    const times = await dialog.locator('time').evaluateAll(nodes => nodes.map(node => Date.parse(node.getAttribute('datetime')!)));
    // Compare with the authoritative GET: the immediate PUT has not round-tripped PostgreSQL precision yet.
    expect(times).toEqual([Date.parse(before.updatedAt), Date.parse(editedAt)]);
    await expect(page.getByRole('button', { name: 'Lưu nháp', exact: true })).toBeDisabled();
    expect(before.version).toBe(remote.version);
    await dialog.screenshot({ path: testInfo.outputPath('recovery-choice.png') });
    await dialog.getByRole('button', { name: keepLocal ? 'Khôi phục bản trên máy này' : 'Dùng bản trên máy chủ' }).click();
    await expect(dialog).toBeHidden();
    await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
    const actual = await (await request.get(api + `/api/v1/recipes/${draft.id}/draft`, { headers })).json();
    expect(actual.general.title).toBe(keepLocal ? 'Canh trên máy này' : 'Canh trên thiết bị khác');
    expect(actual.version).toBe(remote.version + Number(keepLocal));
    expect(actual.lastWizardStep).toBe(keepLocal ? 5 : 1);
    await page.reload();
    await expect(page.getByRole('heading', { name: keepLocal ? 'Video' : 'Thông tin chung', exact: true })).toBeVisible();
    await expect(page.getByRole('dialog', { name: 'Khôi phục bản nháp' })).toHaveCount(0);
    await testInfo.attach('result', { body: JSON.stringify({ mode: 'real-api', keepLocal,
      beforeVersion: before.version, afterVersion: actual.version, title: actual.general.title, step: actual.lastWizardStep }), contentType: 'application/json' });
  });
}

test('real API: revoke the session, fail save and refresh, sign back in and save without retyping', async ({ page, request }, testInfo) => {
  const { email, headers, owner, draft } = await fixture(request);
  const path = `/recipes/${draft.id}/edit`;
  await signIn(page, email, path);
  await expect(page.getByLabel('Tên công thức')).toHaveValue(draft.general.title);
  await page.getByLabel('Tên công thức').fill('Canh giữ nguyên sau hết phiên');
  // Revoke the browser session server-side through the real cookie endpoint, without changing JS auth state.
  const logout = await page.request.post('/api/v1/auth/logout', { headers: { 'X-WikiCook-Client': 'web' } });
  expect(logout.status()).toBe(204);
  const save401 = page.waitForResponse(response => response.url().endsWith(`/recipes/${draft.id}/draft`) && response.request().method() === 'PUT');
  const refresh401 = page.waitForResponse(response => response.url().endsWith('/auth/refresh'));
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  expect((await save401).status()).toBe(401);
  expect((await refresh401).status()).toBe(401);
  const expiry = page.getByRole('alertdialog', { name: 'Phiên đăng nhập đã hết hạn' });
  await expect(expiry).toBeVisible();
  await expect(page).toHaveURL(new RegExp(path + '$'));
  expect(await page.getByLabel('Tên công thức').inputValue()).toBe('Canh giữ nguyên sau hết phiên');
  await page.screenshot({ path: testInfo.outputPath('expired-retained.png'), fullPage: true });
  await expiry.getByRole('button', { name: 'Đăng nhập lại' }).click();
  await page.getByRole('button', { name: 'Rời đi', exact: true }).click();
  await expect(page).toHaveURL(new RegExp('/login\\?redirect=' + encodeURIComponent(path)));
  await page.getByRole('textbox', { name: 'Email', exact: true }).fill(email);
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();
  const recovery = page.getByRole('dialog', { name: 'Khôi phục bản nháp' });
  await expect(recovery).toBeVisible();
  await expect(recovery.getByText('Canh giữ nguyên sau hết phiên', { exact: true })).toBeVisible();
  await recovery.getByRole('button', { name: 'Khôi phục bản trên máy này' }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  const actual = await (await request.get(api + `/api/v1/recipes/${draft.id}/draft`, { headers })).json();
  expect(actual.general.title).toBe('Canh giữ nguyên sau hết phiên');
  expect(actual.version).toBe(draft.version + 1);
  const checkpoint = await page.evaluate(owner => Object.entries(localStorage)
    .filter(([key]) => key.startsWith(`wikicook:recipe-draft:${encodeURIComponent(owner)}:`))
    .map(([, value]) => JSON.parse(value)).find(value => value.id != null), owner);
  expect(checkpoint.dirty).toBe(false);
  expect(checkpoint.document.general.title).toBe(actual.general.title);
  await testInfo.attach('result', { body: JSON.stringify({ mode: 'real-api', revokedSession: true, saveStatus: 401,
    refreshStatus: 401, afterVersion: actual.version, dirty: checkpoint.dirty, title: actual.general.title }), contentType: 'application/json' });
});
