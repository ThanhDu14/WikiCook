import { expect, test } from '@playwright/test';

// Only for a disposable main-only backend (no admin/100 dependency). Never run on shared data.
test.skip(process.env.RECIPE_EDITOR_MAIN !== '1', 'Requires isolated main backend and Mailpit');
test.setTimeout(120_000);
const base = process.env.LIVE_API_URL ?? 'http://localhost:18080';
const mail = process.env.LIVE_MAIL_URL ?? 'http://localhost:18025';

test('main backend: draft, verification gate, cover, recovery, My Recipes, submit and withdraw', async ({ page }) => {
  const api = page.request;
  const email = `main-wizard.${crypto.randomUUID()}@review.local`;
  const password = 'LocalWizard!2026';
  const call = async (path: string, method = 'GET', token?: string, data?: object) => {
    const response = await api.fetch(base + '/api/v1' + path, { method,
      headers: token ? { Authorization: `Bearer ${token}` } : {}, ...(data && { data }) });
    expect(response.ok(), `${method} ${path}: ${response.status()}`).toBe(true);
    return response.status() === 204 ? null : response.json();
  };
  await call('/auth/register', 'POST', undefined, { displayName: 'Main Wizard', email, password, confirmPassword: password });
  const author = (await call('/auth/login', 'POST', undefined, { email, password })).accessToken;
  const options = await call('/recipes/editor/options', 'GET', author);
  expect(options.categories.length, 'Seed a synthetic category in the disposable DB').toBeGreaterThan(0);
  const draft = await call('/recipes', 'POST', author, { clientDraftId: crypto.randomUUID() });
  const saved = await call(`/recipes/${draft.id}/draft`, 'PUT', author, {
    version: draft.version, lastWizardStep: 1,
    general: { title: 'Canh kiểm tra main', description: 'Công thức tổng hợp cho smoke cô lập.',
      cuisineId: options.cuisines[0].id, categoryId: options.categories[0].id,
      methodIds: [options.methods[0].id], tagIds: [], difficulty: 'EASY', servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15 },
    ingredients: [{ proposedName: 'Rau smoke main', unitId: options.units[0].id, quantityText: '200', optional: false }],
    equipmentIds: [], steps: [{ content: 'Nấu chín rau.', timerSeconds: 120 }], video: null,
  });
  expect(saved.status).toBe('DRAFT');
  const denied = await api.post(base + `/api/v1/recipes/${draft.id}/submit`, {
    headers: { Authorization: `Bearer ${author}` }, data: { version: saved.version } });
  expect(denied.status()).toBe(403);
  expect((await denied.json()).code).toBe('EMAIL_NOT_VERIFIED');
  let messageId = '';
  await expect.poll(async () => {
    const messages = await (await api.get(mail + '/api/v1/search?query=' + encodeURIComponent('to:' + email))).json();
    messageId = messages.messages?.[0]?.ID ?? '';
    return Boolean(messageId);
  }, { timeout: 20_000 }).toBe(true);
  const message = await (await api.get(mail + '/api/v1/message/' + messageId)).json();
  const match = /token=([A-Za-z0-9_.%-]+)/.exec(message.Text);
  expect(match).not.toBeNull();
  await call('/auth/verification/confirm', 'POST', undefined, { token: decodeURIComponent(match![1]) });
  const verified = (await call('/auth/login', 'POST', undefined, { email, password })).accessToken;
  const cover = await api.post(base + `/api/v1/recipes/${draft.id}/cover`, {
    headers: { Authorization: `Bearer ${verified}` }, multipart: {
      file: { name: 'main-cover.png', mimeType: 'image/png', buffer: Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64') },
    } });
  expect(cover.ok()).toBe(true);
  const { coverImageUrl } = await cover.json();
  const image = await api.get(base + coverImageUrl);
  expect(image.status()).toBe(200);
  expect(image.headers()['content-type']).toMatch(/^image\//);
  expect((await image.body()).length).toBeGreaterThan(0);

  await page.goto(`/recipes/${draft.id}/edit`);
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh kiểm tra main');
  await page.getByLabel('Khẩu phần', { exact: true }).fill('0');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByLabel('Khẩu phần', { exact: true })).toHaveAttribute('aria-invalid', 'true');
  await page.getByLabel('Khẩu phần', { exact: true }).fill('2');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();

  await page.context().setOffline(true);
  await page.getByLabel('Tên công thức').fill('Canh chỉnh khi mất mạng');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect.poll(() => page.evaluate(() => Object.values(localStorage).some(value => value.includes('Canh chỉnh khi mất mạng')))).toBe(true);
  const sync = page.waitForResponse(r => r.url().endsWith(`/recipes/${draft.id}/draft`) && r.request().method() === 'PUT');
  await page.context().setOffline(false);
  expect((await sync).status()).toBe(200);
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  await page.reload();
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh chỉnh khi mất mạng');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  await expect.poll(async () => (await call(`/recipes/${draft.id}/draft`, 'GET', verified)).general.title).toBe('Canh chỉnh khi mất mạng');
  await page.goto('/me/recipes');
  await expect(page.getByText('Canh chỉnh khi mất mạng', { exact: true })).toBeVisible();
  await page.getByRole('link', { name: 'Tiếp tục chỉnh sửa' }).click();
  for (let i = 0; i < 5; i++) await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
  await page.getByRole('button', { name: 'Gửi duyệt', exact: true }).click();
  await page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  expect((await call(`/recipes/${draft.id}/draft`, 'GET', verified)).status).toBe('PENDING');
  await page.getByRole('button', { name: 'Rút lại để sửa' }).click();
  await expect(page.getByRole('button', { name: 'Lưu nháp', exact: true })).toBeVisible();
  expect((await call(`/recipes/${draft.id}/draft`, 'GET', verified)).status).toBe('DRAFT');
});
