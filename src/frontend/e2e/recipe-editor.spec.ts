import { expect, test, type Locator, type Page } from '@playwright/test';
import { createRecipeMock, handlesRecipeMock } from '../src/mocks/handlers/recipe-fixtures';
import { emptyDraft, type RecipeDraft } from '../src/features/recipe-editor/model';
import { FakeAuthApi } from './fakeAuthApi';

// Full six-step journeys include tab traversal and screenshots on slower CI workers.
test.setTimeout(60_000);

async function openEditor(page: Page) {
  await new FakeAuthApi({ signedIn: true }).install(page);
  const respond = createRecipeMock();
  const account = { owner: 'editor-browser-test', emailVerified: true };
  const created = await respond(new Request('http://mock/api/v1/recipes', {
    method: 'POST', body: JSON.stringify({ clientDraftId: crypto.randomUUID() }),
  }), account);
  const draft = await created.json() as RecipeDraft;
  await respond(new Request(`http://mock/api/v1/recipes/${draft.id}/draft`, {
    method: 'PUT', body: JSON.stringify({ ...emptyDraft(), version: draft.version,
      general: { title: 'Canh rau củ', description: 'Canh nóng dễ nấu.', cuisineId: 1, categoryId: 3,
        difficulty: 'EASY', methodIds: [10], servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15 },
      ingredients: [{ ingredientId: 103, unitId: 1, quantityText: '100', note: 'Thái nhỏ' }],
      steps: [{ content: 'Nấu chín nguyên liệu.', timerSeconds: 150 }],
    }),
  }), account);
  const form = new FormData();
  form.set('file', new Blob([Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64')], { type: 'image/png' }), 'cover.png');
  await respond(new Request(`http://mock/api/v1/recipes/${draft.id}/cover`, { method: 'POST', body: form }), account);
  await page.route('**/api/v1/**', async route => {
    const request = route.request();
    const path = new URL(request.url()).pathname.replace('/api/v1', '');
    if (!handlesRecipeMock(request.method(), path)) return route.fallback();
    const data = request.postDataBuffer();
    const result = await respond(new Request(request.url(), {
      method: request.method(), headers: request.headers(), body: data ? Uint8Array.from(data).buffer : null,
    }), account);
    const headers: Record<string, string> = {};
    result.headers.forEach((value, name) => { headers[name] = value; });
    await route.fulfill({ status: result.status, headers, body: Buffer.from(await result.arrayBuffer()) });
  });
  await page.goto(`/recipes/${draft.id}/edit`);
  await expect(page.getByLabel('Tên công thức')).toHaveValue('Canh rau củ');
  await expect(page.getByLabel('Tên công thức')).toHaveClass(/wk-input/);
}

/** Reach controls through the actual tab order instead of programmatically focusing them. */
async function tabTo(page: Page, target: Locator) {
  for (let attempt = 0; attempt < 100; attempt++) {
    if (await target.evaluate(element => element === document.activeElement)) return;
    await page.keyboard.press('Tab');
  }
  throw new Error('Control is not reachable using Tab');
}
async function activate(page: Page, target: Locator) {
  await tabTo(page, target);
  await page.keyboard.press('Enter');
}
async function next(page: Page, heading: string) {
  await expect(page.getByRole('button', { name: 'Tiếp', exact: true })).toBeEnabled();
  await activate(page, page.getByRole('button', { name: 'Tiếp', exact: true }));
  await expect(page.getByRole('heading', { name: heading, exact: true })).toBeFocused();
}

test('edits and submits through all six wizard steps using the keyboard', async ({ page }, testInfo) => {
  await openEditor(page);
  await tabTo(page, page.getByLabel('Tên công thức'));
  await page.keyboard.press('ControlOrMeta+A');
  await page.keyboard.type('Canh nau bang ban phim');
  await next(page, 'Nguyên liệu');
  await tabTo(page, page.getByLabel('Ghi chú', { exact: true }));
  await page.keyboard.press('ControlOrMeta+A');
  await page.keyboard.type('Thai nho');
  await next(page, 'Dụng cụ');
  await next(page, 'Các bước');
  await tabTo(page, page.getByLabel('Giây hẹn giờ'));
  await page.keyboard.press('ControlOrMeta+A');
  await page.keyboard.type('45');
  await next(page, 'Video');
  await next(page, 'Xem lại');
  await expect(page.getByText('⏱ 2 phút 45 giây', { exact: true })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Thêm vào danh sách đi chợ' })).toHaveCount(0);
  await expect(page.getByRole('button', { name: 'Thêm khẩu phần' })).toHaveCount(0);
  await page.screenshot({ path: testInfo.outputPath('review-desktop.png'), fullPage: true });
  const submit = page.getByRole('button', { name: 'Gửi duyệt', exact: true });
  await activate(page, submit);
  const dialog = page.getByRole('dialog', { name: 'Xác nhận gửi duyệt' });
  await expect(dialog).toBeVisible();
  for (let i = 0; i < 5; i++) {
    await page.keyboard.press('Tab');
    expect(await dialog.evaluate(element => element.contains(document.activeElement))).toBe(true);
  }
  for (let i = 0; i < 5; i++) {
    await page.keyboard.press('Shift+Tab');
    expect(await dialog.evaluate(element => element.contains(document.activeElement))).toBe(true);
  }
  await page.keyboard.press('Escape');
  await expect(dialog).not.toBeVisible();
  await expect(submit).toBeFocused();
  await page.keyboard.press('Enter');
  await activate(page, page.getByRole('button', { name: 'Xác nhận gửi duyệt', exact: true }));
  await expect(page.getByText('Công thức đã được gửi duyệt.')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Lưu nháp' })).toHaveCount(0);
});

test('all wizard steps and My Recipes fit 360 px @phone', async ({ page }, testInfo) => {
  await openEditor(page);
  const headings = ['Thông tin chung', 'Nguyên liệu', 'Dụng cụ', 'Các bước', 'Video', 'Xem lại'];
  for (let i = 0; i < headings.length; i++) {
    await expect(page.getByRole('heading', { name: headings[i], exact: true })).toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
    const save = page.getByRole('button', { name: 'Lưu nháp' });
    const box = await save.boundingBox();
    expect(box!.x).toBeGreaterThanOrEqual(0);
    expect(box!.x + box!.width).toBeLessThanOrEqual(360);
    await page.screenshot({ path: testInfo.outputPath(`wizard-step-${i + 1}-360.png`), fullPage: true });
    if (i < headings.length - 1) {
      await expect(page.getByRole('button', { name: 'Tiếp', exact: true })).toBeEnabled();
      await page.getByRole('button', { name: 'Tiếp', exact: true }).click();
    }
  }
  await expect(page.getByRole('button', { name: 'Lưu nháp' })).toBeEnabled();
  await page.getByRole('button', { name: 'Lưu nháp' }).click();
  await expect(page.getByText(/Đã lưu lúc/)).toBeVisible();
  await page.getByRole('link', { name: /Công thức của tôi/ }).click();
  await expect(page.getByRole('heading', { name: 'Công thức của tôi', exact: true })).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.screenshot({ path: testInfo.outputPath('my-recipes-360.png'), fullPage: true });
  await page.getByRole('link', { name: 'Tiếp tục chỉnh sửa' }).click();
  await expect(page.getByRole('heading', { name: 'Xem lại', exact: true })).toBeVisible();
});
