import { expect, test, type APIRequestContext, type Locator } from '@playwright/test';

// Opt-in destructive fixture creation: use only an isolated stack with synthetic accounts.
test.skip(process.env.RECIPE_EDITOR_HANDOFF !== '1', 'Requires a disposable real API and Mailpit');
test.setTimeout(120_000);
const base = process.env.LIVE_API_URL ?? 'http://127.0.0.1:18084';
const mail = process.env.LIVE_MAIL_URL ?? 'http://127.0.0.1:18094';
const password = 'LocalWizard!2026';
const coverPng = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAIAAAAlC+aJAAAAd0lEQVR4nO3PQQkAMAzAwEqf81XEHscgEAGXuWe+zgsa0IIGtKABLWhACxrQgga0oAEtaEALGtCCBrSgAS1oQAsa0IIGtKABLWhACxrQgga0oAEtaEALGtCCBrSgAS1oQAsa0IIGtKABLWhACxrQgga0oAEteGwB+YHxWo8IcP4AAAAASUVORK5CYII=', 'base64');

async function call(request: APIRequestContext, path: string, method = 'GET', token?: string, data?: object) {
  const response = await request.fetch(base + '/api/v1' + path, {
    method, headers: token ? { Authorization: `Bearer ${token}` } : {}, ...(data && { data }),
  });
  expect(response.ok(), `${method} ${path}: ${response.status()}`).toBe(true);
  return response.status() === 204 ? null : response.json();
}

async function verifiedAccount(request: APIRequestContext, name: string) {
  const email = `${name}.${crypto.randomUUID()}@pa5-fixture.invalid`;
  await call(request, '/auth/register', 'POST', undefined, { displayName: 'PA5 Synthetic Cook', email, password, confirmPassword: password });
  let messageId = '';
  await expect.poll(async () => {
    const messages = await (await request.get(mail + '/api/v1/search?query=' + encodeURIComponent('to:' + email))).json();
    messageId = messages.messages?.[0]?.ID ?? '';
    return Boolean(messageId);
  }, { timeout: 20_000 }).toBe(true);
  const message = await (await request.get(mail + '/api/v1/message/' + messageId)).json();
  const token = /token=([A-Za-z0-9_.%-]+)/.exec(message.Text)?.[1];
  if (!token) throw new Error('Synthetic verification message has no token');
  await call(request, '/auth/verification/confirm', 'POST', undefined, { token: decodeURIComponent(token) });
  const login = await call(request, '/auth/login', 'POST', undefined, { email, password });
  const me = await call(request, '/auth/me', 'GET', login.accessToken);
  return { email, id: me.id as number, token: login.accessToken as string };
}

async function completeDraft(request: APIRequestContext, token: string, title: string) {
  const options = await call(request, '/recipes/editor/options', 'GET', token);
  expect(options.categories.length, 'Seed a synthetic category in the disposable DB').toBeGreaterThan(0);
  const draft = await call(request, '/recipes', 'POST', token, { clientDraftId: crypto.randomUUID() });
  await call(request, `/recipes/${draft.id}/draft`, 'PUT', token, {
    version: draft.version, lastWizardStep: 1,
    general: { title, description: 'Synthetic SCRUM-94 handoff, no personal recipe data.', cuisineId: options.cuisines[0].id,
      categoryId: options.categories[0].id, methodIds: [options.methods[0].id], tagIds: [], difficulty: 'EASY',
      servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15 },
    ingredients: [{ proposedName: 'PA5 synthetic vegetable ' + crypto.randomUUID(), unitId: options.units[0].id, quantityText: '200', optional: false }],
    equipmentIds: [], steps: [{ content: 'Wash the synthetic vegetables.', timerSeconds: null },
      { content: 'Cook for two minutes.', timerSeconds: 120 }], video: null,
  });
  return draft.id as number;
}

async function decodedImage(image: Locator) {
  await expect(image).toBeVisible();
  await expect.poll(() => image.evaluate(element => (element as HTMLImageElement).naturalWidth)).toBeGreaterThan(0);
}

test.beforeAll(() => {
  if (process.env.S94_DISPOSABLE !== 'YES') throw new Error('Requires S94_DISPOSABLE=YES and an isolated synthetic stack');
  for (const origin of [base, mail]) {
    if (!['127.0.0.1', 'localhost'].includes(new URL(origin).hostname)) throw new Error('Only loopback test origins are allowed');
  }
});

test('real API handoff: UI cover, pending list, Moderator images, publication and published list', async ({ page, browser }, testInfo) => {
  const author = await verifiedAccount(page.request, 's94-author');
  const title = 'PA5 handoff ' + crypto.randomUUID().slice(0, 8);
  const id = await completeDraft(page.request, author.token, title);
  await page.goto(`/recipes/${id}/edit`);
  await expect(page.getByLabel('Tên công thức')).toHaveValue(title);
  // A real 64x64 PNG with correct CRCs, shared with the admin smoke's generated fixture.
  await page.getByLabel('Ảnh bìa', { exact: true }).setInputFiles({ name: 'synthetic-cover.png', mimeType: 'image/png', buffer: coverPng });
  await decodedImage(page.getByRole('img', { name: 'Ảnh bìa công thức' }));
  for (let i = 0; i < 5; i++) await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
  await page.getByRole('button', { name: 'Gửi duyệt', exact: true }).click();
  await page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }).click();
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  await page.goto('/me/recipes?status=PENDING');
  await expect(page.getByText(title, { exact: true })).toBeVisible();
  const pending = await call(page.request, `/recipes/${id}/draft`, 'GET', author.token);
  expect(pending.status).toBe('PENDING');

  const moderatorContext = await browser.newContext({ baseURL: testInfo.project.use.baseURL, locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh', viewport: { width: 1440, height: 1000 } });
  try {
    const adminEmail = process.env.SMOKE_ADMIN_EMAIL;
    const adminPassword = process.env.SMOKE_ADMIN_PASSWORD;
    if (!adminEmail || !adminPassword) throw new Error('Provide disposable bootstrap admin credentials outside the repo');
    const bootstrap = await call(moderatorContext.request, '/auth/login', 'POST', undefined, { email: adminEmail, password: adminPassword });
    const moderator = await verifiedAccount(moderatorContext.request, 's94-moderator');
    await call(moderatorContext.request, `/admin/users/${moderator.id}/role`, 'PATCH', bootstrap.accessToken, { role: 'MODERATOR' });
    const login = await call(moderatorContext.request, '/auth/login', 'POST', undefined, { email: moderator.email, password });
    expect((await call(moderatorContext.request, '/auth/me', 'GET', login.accessToken)).role).toBe('MODERATOR');
    const detail = await call(moderatorContext.request, `/admin/moderation/recipes/${id}`, 'GET', login.accessToken);
    expect(detail.coverImageUrl).toMatch(/^\/api\/v1\/media\/[0-9a-f-]+\.png$/);
    const media = await moderatorContext.request.get(base + detail.coverImageUrl);
    expect(media.status()).toBe(200);
    expect(await media.body()).toEqual(coverPng);
    const modPage = await moderatorContext.newPage();
    await modPage.goto('/admin/moderation');
    await decodedImage(modPage.getByRole('img', { name: title, exact: true }));
    await modPage.screenshot({ path: testInfo.outputPath('moderation-queue.png'), fullPage: true });
    await modPage.goto(`/admin/moderation/${id}`);
    await expect(modPage.getByRole('heading', { name: title, exact: true })).toBeVisible();
    await decodedImage(modPage.getByRole('img', { name: title, exact: true }));
    await modPage.screenshot({ path: testInfo.outputPath('moderation-detail.png'), fullPage: true });
    await modPage.getByRole('button', { name: 'Duyệt và đăng', exact: true }).click();
    await expect(modPage).toHaveURL(/\/admin\/moderation$/);
    await page.goto('/me/recipes?status=PUBLISHED');
    await expect(page.getByText(title, { exact: true })).toBeVisible();
    const published = await call(page.request, `/recipes/${id}`);
    expect(published.status).toBe('PUBLISHED');
    await testInfo.attach('handoff-summary', { body: Buffer.from(JSON.stringify({ recipeId: id, coverImageUrl: detail.coverImageUrl,
      pngBytes: coverPng.length, moderatorRole: 'MODERATOR', states: ['PENDING', 'PUBLISHED'], queueImageDecoded: true,
      detailImageDecoded: true, publicReadStatus: published.status })), contentType: 'application/json' });
  } finally { await moderatorContext.close(); }
});

test('real API wizard and My Recipes fit 360 px @phone', async ({ page }, testInfo) => {
  const author = await verifiedAccount(page.request, 's94-phone');
  const title = 'PA5 phone ' + crypto.randomUUID().slice(0, 8);
  const id = await completeDraft(page.request, author.token, title);
  await page.goto(`/recipes/${id}/edit`);
  await expect(page.getByLabel('Tên công thức')).toHaveValue(title);
  await page.getByLabel('Ảnh bìa', { exact: true }).setInputFiles({ name: 'synthetic-phone-cover.png', mimeType: 'image/png', buffer: coverPng });
  await decodedImage(page.getByRole('img', { name: 'Ảnh bìa công thức' }));
  for (const [index, heading] of ['Thông tin chung', 'Nguyên liệu', 'Dụng cụ', 'Các bước', 'Video', 'Xem lại'].entries()) {
    await expect(page.getByRole('heading', { name: heading, exact: true })).toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
    await page.screenshot({ path: testInfo.outputPath(`real-wizard-${index + 1}-360.png`), fullPage: true });
    if (index < 5) await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
  }
  await page.getByRole('button', { name: 'Lưu nháp', exact: true }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  await page.goto('/me/recipes');
  await expect(page.getByText(title, { exact: true })).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.screenshot({ path: testInfo.outputPath('real-my-recipes-360.png'), fullPage: true });
});

test('private draft is readable only by its author', async ({ playwright }) => {
  const owner = await playwright.request.newContext();
  const other = await playwright.request.newContext();
  const guest = await playwright.request.newContext();
  try {
    const author = await verifiedAccount(owner, 's94-owner');
    const member = await verifiedAccount(other, 's94-reader');
    const draft = await call(owner, '/recipes', 'POST', author.token, { clientDraftId: crypto.randomUUID() });
    const url = base + `/api/v1/recipes/${draft.id}/draft`;
    expect((await guest.get(url)).status()).toBe(401);
    expect((await owner.get(url, { headers: { Authorization: `Bearer ${author.token}` } })).status()).toBe(200);
    expect((await other.get(url, { headers: { Authorization: `Bearer ${member.token}` } })).status()).toBe(404);
  } finally {
    await Promise.all([owner.dispose(), other.dispose(), guest.dispose()]);
  }
});
