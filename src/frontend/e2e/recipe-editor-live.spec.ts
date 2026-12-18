import { expect, test, type APIRequestContext } from '@playwright/test';

// Opt-in: run against a disposable #129 + #123 stack, never a shared/production database.
// Set RECIPE_EDITOR_LIVE=1, LIVE_API_URL, LIVE_MAIL_URL, SMOKE_ADMIN_EMAIL/PASSWORD,
// and VITE_API_PROXY_TARGET=LIVE_API_URL before starting the Playwright web server.
test.skip(process.env.RECIPE_EDITOR_LIVE !== '1', 'Requires an isolated real API and Mailpit');
test.setTimeout(120_000);
const base = process.env.LIVE_API_URL ?? 'http://localhost:18080';
const mail = process.env.LIVE_MAIL_URL ?? 'http://localhost:18025';

async function json(request: APIRequestContext, path: string, method = 'GET', token?: string, data?: object) {
  const response = await request.fetch(base + '/api/v1' + path, {
    method, headers: token ? { Authorization: `Bearer ${token}` } : {}, ...(data && { data }),
  });
  expect(response.ok(), `${method} ${path} returned ${response.status()}`).toBe(true);
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

test('real API: invalid save → corrected draft → pending → withdraw → revision → rejected copy', async ({ page }, testInfo) => {
  const request = page.request;
  const adminEmail = process.env.SMOKE_ADMIN_EMAIL;
  const adminPassword = process.env.SMOKE_ADMIN_PASSWORD;
  if (!adminEmail || !adminPassword) throw new Error('Set disposable-stack bootstrap admin credentials');
  const admin = (await json(request, '/auth/login', 'POST', undefined, { email: adminEmail, password: adminPassword })).accessToken;
  const email = `wizard.${crypto.randomUUID()}@review.local`;
  const password = 'LocalWizard!2026';
  await json(request, '/auth/register', 'POST', undefined, { displayName: 'Wizard Review', email, password, confirmPassword: password });
  let messageId = '';
  await expect.poll(async () => {
    const messages = await (await request.get(mail + '/api/v1/search?query=' + encodeURIComponent('to:' + email))).json();
    messageId = messages.messages?.[0]?.ID ?? '';
    return Boolean(messageId);
  }, { timeout: 20_000 }).toBe(true);
  const message = await (await request.get(mail + '/api/v1/message/' + messageId)).json();
  const token = /token=([A-Za-z0-9_.%-]+)/.exec(message.Text)?.[1];
  if (!token) throw new Error('Verification message has no token');
  await json(request, '/auth/verification/confirm', 'POST', undefined, { token: decodeURIComponent(token) });
  const author = (await json(request, '/auth/login', 'POST', undefined, { email, password })).accessToken;
  let options = await json(request, '/recipes/editor/options', 'GET', author);
  if (!options.categories.length) {
    await json(request, '/admin/taxonomies/categories', 'POST', admin, { name: 'Canh kiểm tra ' + Date.now(), position: 1, active: true });
    options = await json(request, '/recipes/editor/options', 'GET', author);
  }
  const draft = await json(request, '/recipes', 'POST', author, { clientDraftId: crypto.randomUUID() });
  const saved = await json(request, `/recipes/${draft.id}/draft`, 'PUT', author, {
    version: draft.version, lastWizardStep: 1,
    general: { title: 'Canh kiểm tra API thật', description: 'Kiểm tra luồng bản nháp và kiểm duyệt.', cuisineId: options.cuisines[0].id,
      categoryId: options.categories[0].id, methodIds: [options.methods[0].id], tagIds: [], difficulty: 'EASY', servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15 },
    ingredients: [{ proposedName: 'Rau kiểm tra ' + Date.now(), unitId: options.units[0].id, quantityText: '200', optional: false }],
    equipmentIds: [], steps: [{ content: 'Nấu chín rau.', timerSeconds: 120 }], video: null,
  });
  expect(saved.ingredients[0]).toMatchObject({ ingredientId: expect.any(Number), proposedName: null, proposed: true });
  const cover = await request.post(base + `/api/v1/recipes/${draft.id}/cover`, { headers: { Authorization: `Bearer ${author}` }, multipart: {
    file: { name: 'cover.png', mimeType: 'image/png', buffer: Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64') },
  } });
  expect(cover.ok()).toBe(true);
  await page.goto(`/recipes/${draft.id}/edit`);
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh kiểm tra API thật');
  await page.getByLabel('Khẩu phần', { exact: true }).fill('0');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText(/Bản nháp được giữ trên máy này/)).toBeVisible();
  await expect(page.getByLabel('Khẩu phần', { exact: true })).toHaveAttribute('aria-invalid', 'true');
  await page.getByLabel('Khẩu phần', { exact: true }).fill('2');
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  // Another device submits the server copy while this device still has unsaved edits.
  const remote = await json(request, `/recipes/${draft.id}/draft`, 'GET', author);
  await page.getByLabel('Tên công thức').fill('Thay đổi chưa đồng bộ');
  await json(request, `/recipes/${draft.id}/submit`, 'POST', author, { version: remote.version });
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Lưu nháp', exact: true })).toHaveCount(0);
  await page.getByRole('button', { name: 'Rút lại để sửa' }).click();
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh kiểm tra API thật');
  for (let i = 0; i < 5; i++) {
    await expect(page.getByRole('button', { name: 'Tiếp', exact: true })).toBeEnabled();
    await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
  }
  await expect(page.getByRole('button', { name: 'Gửi duyệt', exact: true })).toBeEnabled();
  await page.getByRole('button', { name: 'Gửi duyệt', exact: true }).click();
  await page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  expect(await page.evaluate(() => Object.keys(localStorage).some(key => key.startsWith('wikicook:recipe-draft:')))).toBe(false);
  await page.getByRole('button', { name: 'Rút lại để sửa' }).click();
  await expect(page.getByRole('button', { name: 'Lưu nháp', exact: true })).toBeVisible();
  // Withdrawn recipe can be resubmitted and receive an actual moderation note.
  await page.getByRole('button', { name: 'Gửi duyệt', exact: true }).click();
  await page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  const detail = await json(request, `/admin/moderation/recipes/${draft.id}`, 'GET', admin);
  await json(request, `/admin/moderation/recipes/${draft.id}/request-revision`, 'POST', admin, { expectedVersion: detail.version, message: 'Ghi rõ cách sơ chế rau.' });
  await page.reload();
  await expect(page.getByText('Ghi rõ cách sơ chế rau.')).toBeVisible();
  await page.screenshot({ path: testInfo.outputPath('revision-real-api.png'), fullPage: true });
  await expect(page.getByRole('button', { name: 'Gửi lại để duyệt' })).toBeEnabled();
  for (let i = 0; i < 2; i++) await page.getByRole('button', { name: 'Quay lại', exact: true }).click();
  const revised = 'Rửa sạch rau, thái nhỏ rồi nấu chín.';
  await page.locator('textarea').first().fill(revised);
  for (let i = 0; i < 2; i++) await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
  await expect(page.getByText(revised, { exact: true })).toBeVisible();
  await page.getByRole('button', { name: 'Gửi lại để duyệt' }).click();
  await page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  const pending = await json(request, `/admin/moderation/recipes/${draft.id}`, 'GET', admin);
  expect(pending.steps[0].content).toBe(revised);
  const queue = await json(request, '/admin/moderation/recipes', 'GET', admin);
  expect(queue.items).toContainEqual(expect.objectContaining({ id: draft.id, resubmitted: true }));
  await page.screenshot({ path: testInfo.outputPath('resubmitted.png'), fullPage: true });
  await json(request, `/admin/moderation/recipes/${draft.id}/reject`, 'POST', admin, { expectedVersion: pending.version, reasonCategory: 'LOW_QUALITY', notes: 'Cần bổ sung hình minh họa.' });
  await page.reload();
  await expect(page.getByText(/Cần bổ sung hình minh họa/)).toBeVisible();
  await expect(page.getByRole('button', { name: 'Lưu nháp', exact: true })).toHaveCount(0);
  await page.screenshot({ path: testInfo.outputPath('rejected-real-api.png'), fullPage: true });
  await page.getByRole('button', { name: 'Sao chép sang nháp mới' }).click();
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh kiểm tra API thật');
  await expect(page).toHaveURL(/\/recipes\/\d+\/edit$/);
  const copiedId = Number(/\/recipes\/(\d+)\/edit/.exec(page.url())?.[1]);
  expect(copiedId).not.toBe(draft.id);
  const copied = await json(request, `/recipes/${copiedId}/draft`, 'GET', author);
  expect(copied.status).toBe('DRAFT');
  expect(copied.coverImageUrl).toBeNull();
});
