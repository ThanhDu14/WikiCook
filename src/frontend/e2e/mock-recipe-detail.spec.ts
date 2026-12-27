import { writeFile } from 'node:fs/promises';
import { expect, test, type APIRequestContext } from '@playwright/test';
import { emptyList } from '../src/features/reviews/__tests__/fixtures';

test.skip(process.env.RECIPE_MOCK_E2E !== '1', 'Requires the isolated playwright.recipe-mock.config.ts Vite mock server.');
test.setTimeout(60_000);

async function login(request: APIRequestContext, email: string) {
  const result = await request.post('/api/v1/auth/login', { data: { email, password: 'mock-only' } });
  expect(result.status()).toBe(200);
}

test.beforeEach(async ({ request }) => { await request.post('/api/v1/auth/logout'); });
test.afterEach(async ({ request }) => { await request.post('/api/v1/auth/logout'); });

test('Vite mock serves the public detail and the actual guest/404 pages', async ({ page, request }, testInfo) => {
  const published = await request.get('/api/v1/recipes/101');
  expect(published.status()).toBe(200);
  const detail = await published.json();
  expect(detail).toMatchObject({ id: 101, title: 'Gà kho gừng', status: 'PUBLISHED', isOwner: false });
  await writeFile(testInfo.outputPath('public-detail.json'), JSON.stringify(detail, null, 2) + '\n');
  const baseOrigin = new URL(testInfo.project.use.baseURL!).origin;
  await page.route('**/*', async route => {
    const url = new URL(route.request().url());
    // Block remote sample images and avoid testing 070/080/090 via a real stack. 060/auth reach Vite unchanged.
    if (url.origin !== baseOrigin) return route.abort();
    if (url.pathname === '/actuator/health') return route.fulfill({ json: { status: 'UP' } });
    if (/^\/api\/v1\/recipes\/101\/reviews$/.test(url.pathname)) return route.fulfill({ json: emptyList() });
    if (url.pathname.startsWith('/api/v1/') && !/^\/api\/v1\/(auth\/|recipes\/\d+$|media\/)/.test(url.pathname)) {
      return route.fulfill({ status: 404, json: { status: 404, code: 'NOT_IN_060_SMOKE' } });
    }
    return route.continue();
  });
  await page.goto('/recipes/101');
  await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
  await page.getByRole('button', { name: /Xem nguyên liệu/ }).click();
  await expect(page.getByText('500 g', { exact: true })).toBeVisible();
  await expect(page.getByText('chặt miếng', { exact: true })).toBeVisible();
  await expect(page.locator('.wx-step__timer').getByText('15 phút', { exact: true })).toBeVisible();
  await page.screenshot({ path: testInfo.outputPath('public-detail-desktop.png'), fullPage: true });
  await page.goto('/recipes/999');
  await expect(page.getByRole('heading', { name: 'Công thức này không còn tồn tại' })).toBeVisible();
});

test('Vite mock keeps a saved/PENDING draft private across guest and member switches', async ({ request }, testInfo) => {
  await login(request, 'author@mock.example');
  const created = await request.post('/api/v1/recipes', { data: { clientDraftId: crypto.randomUUID() } });
  expect(created.status()).toBe(201);
  const draft = await created.json();
  expect(draft.id).not.toBe(101);
  const saved = await request.put(`/api/v1/recipes/${draft.id}/draft`, { data: {
    ...draft, general: { title: 'Canh riêng kiểm tra quyền', description: 'Dữ liệu tổng hợp.', cuisineId: 1, categoryId: 3,
      difficulty: 'EASY', methodIds: [10], servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 10 },
    ingredients: [{ ingredientId: 103, unitId: 1, quantityText: '100' }],
    steps: [{ content: 'Nấu chín nguyên liệu.', timerSeconds: 30 }],
  } });
  expect(saved.status()).toBe(200);
  const path = `/api/v1/recipes/${draft.id}`;
  const own = await request.get(path);
  expect(own.status()).toBe(200);
  expect(await own.json()).toMatchObject({ title: 'Canh riêng kiểm tra quyền', isOwner: true, status: 'DRAFT' });
  const cover = await request.post(path + '/cover', { multipart: { file: {
    name: 'synthetic.png', mimeType: 'image/png',
    buffer: Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64'),
  } } });
  expect(cover.status()).toBe(200);
  const { coverImageUrl } = await cover.json();
  const latest = await (await request.get(path + '/draft')).json();
  expect(latest.issues).toEqual([]);
  expect((await request.post(path + '/submit', { data: { version: latest.version } })).status()).toBe(200);
  expect(await (await request.get(path)).json()).toMatchObject({ status: 'PENDING', isOwner: true });

  await request.post('/api/v1/auth/logout');
  const hiddenGuest = await request.get(path);
  expect(hiddenGuest.status()).toBe(404);
  expect((await request.get(path + '/draft')).status()).toBe(401);
  expect((await request.get(coverImageUrl)).status()).toBe(200); // Media keys are public, matching the existing backend.
  await login(request, 'other@mock.example');
  const hiddenOther = await request.get(path);
  expect(hiddenOther.status()).toBe(404);
  expect((await request.get(path + '/draft')).status()).toBe(404);
  const missing = await request.get('/api/v1/recipes/999');
  expect(await hiddenGuest.json()).toEqual(await missing.json());
  expect(await hiddenOther.json()).toEqual(await missing.json());
  expect((await (await request.get('/api/v1/me/recipes')).json()).items).toEqual([]);
  expect((await request.get('/api/v1/recipes/101')).status()).toBe(200);
  await login(request, 'author@mock.example');
  expect(await (await request.get(path)).json()).toMatchObject({ status: 'PENDING', isOwner: true });
  await writeFile(testInfo.outputPath('access-checks.json'), JSON.stringify({ recipeId: draft.id,
    authorDraft: 200, authorPending: 200, guestDetail: hiddenGuest.status(), guestDraft: 401,
    otherDetail: hiddenOther.status(), otherDraft: 404, otherMyRecipes: [], publicDetail: 200,
    knownMediaKeyIsPublic: true, privateAndMissingProblemsEqual: true }, null, 2) + '\n');
});
