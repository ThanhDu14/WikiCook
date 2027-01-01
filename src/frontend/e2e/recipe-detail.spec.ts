import { writeFile } from 'node:fs/promises';
import { expect, test, type Locator, type Page, type TestInfo } from '@playwright/test';
import type { RecipeDetail } from '../src/features/recipe-detail/types';
import { emptyList } from '../src/features/reviews/__tests__/fixtures';
import { makeList } from '../src/features/shopping-list/test/fixtures';
import { FakeAuthApi } from './fakeAuthApi';

test.setTimeout(60_000);
const PIXEL = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==', 'base64');

function recipe(long = false): RecipeDetail {
  return {
    id: 101, status: 'PUBLISHED', title: long ? 'C'.repeat(100) : 'Gà kho gừng',
    description: long ? 'D'.repeat(500) : 'Món kho cho bữa cơm gia đình.', coverImageUrl: '/test-media/cover.png',
    cuisine: { id: 1, slug: 'viet-nam', name: 'Việt Nam' }, category: { id: 4, slug: 'mon-kho', name: 'Món kho' },
    methods: [], tags: [], equipment: [{ id: 20, slug: 'noi', name: long ? 'N'.repeat(100) : 'Nồi' }], difficulty: 'EASY',
    prepTimeMinutes: 10, cookTimeMinutes: 15, totalTimeMinutes: 25, servings: 3, ratingAvg: null, reviewCount: 0,
    ingredientGroups: [{ name: long ? 'G'.repeat(60) : 'Phần kho', items: [
      { ingredientId: 12, name: long ? 'R'.repeat(100) : 'Thịt gà', quantity: 500, unit: { code: 'g', name: 'g' }, amountText: '500', note: long ? 'n'.repeat(100) : 'Chặt miếng', optional: false },
      { ingredientId: 31, name: 'Gừng', quantity: 1, unit: { code: 'cu', name: 'củ' }, amountText: '1', note: null, optional: false },
    ] }, { name: null, items: [
      { ingredientId: 40, name: 'Muối', quantity: null, unit: { code: 'to_taste', name: 'vừa đủ' }, amountText: null, note: null, optional: true },
    ] }],
    steps: [{ position: 1, title: 'Sơ chế', content: long ? 'S'.repeat(1000) : 'Ướp gà với gừng.', timerSeconds: 90, imageUrls: ['/test-media/step.png'] }],
    video: { url: 'https://youtu.be/dQw4w9WgXcQ', platform: 'YOUTUBE' },
    author: { id: 2, displayName: 'Tác giả mẫu' }, source: { name: long ? 'A'.repeat(100) : 'Nguồn mẫu', url: 'https://source.example.test/recipe' },
    publishedAt: '2026-12-10T08:00:00Z', isOwner: false,
  };
}

async function setup(page: Page, value = recipe()) {
  await new FakeAuthApi({ signedIn: true }).install(page);
  const calls = { imports: [] as unknown[], saves: 0 };
  let saved = false;
  await page.route('**/api/v1/**', async route => {
    const req = route.request();
    const url = new URL(req.url());
    const path = url.pathname.replace('/api/v1', '');
    if (/^\/recipes\/\d+$/.test(path)) return route.fulfill({ json: value });
    if (/^\/recipes\/\d+\/reviews$/.test(path)) return route.fulfill({ json: emptyList() });
    if (path === '/saved-recipes/status') return route.fulfill({ json: [{ recipeId: 101, saved, collectionIds: [] }] });
    if (path === '/saved-recipes/101' && req.method() === 'PUT') {
      saved = true; calls.saves++;
      return route.fulfill({ json: { recipeId: 101, saved: true, collectionIds: [] } });
    }
    if (path === '/shopping-lists/active/import/recipe') {
      calls.imports.push(req.postDataJSON());
      return route.fulfill({ json: makeList() });
    }
    if (/^\/meal-plans\/\d{4}-\d{2}-\d{2}$/.test(path)) {
      const weekStart = path.split('/').pop();
      return route.fulfill({ json: { weekStart, weekEnd: weekStart, days: [], empty: true } });
    }
    return route.fallback();
  });
  await page.route('**/test-media/*', route => route.fulfill({ body: PIXEL, contentType: 'image/png' }));
  await page.route('https://www.youtube-nocookie.com/**', route => route.fulfill({ contentType: 'text/html', body: '<html><body>Video fixture</body></html>' }));
  return calls;
}

async function tabTo(page: Page, target: Locator) {
  for (let i = 0; i < 120; i++) {
    if (await target.evaluate(node => node === document.activeElement)) return;
    await page.keyboard.press('Tab');
  }
  throw new Error('Control is not reachable by Tab');
}

async function capture(page: Page, info: TestInfo, name: string) {
  const layout = await page.evaluate(() => ({ viewport: innerWidth, documentWidth: document.documentElement.scrollWidth,
    elements: Array.from(document.querySelectorAll<HTMLElement>('.wx-detail, .wx-hero, .wx-panel, .wx-step__body, [role="dialog"]')).map(node => {
      const b = node.getBoundingClientRect();
      return { selector: node.className, role: node.getAttribute('role'), left: b.left, right: b.right, clientWidth: node.clientWidth, scrollWidth: node.scrollWidth };
    }) }));
  await writeFile(info.outputPath(`${name}.json`), JSON.stringify({ ...layout, configuredViewport: page.viewportSize() }, null, 2) + '\n');
  // Keep pathological overflow evidence bounded; full-page mobile capture can become enormous before a fix.
  await page.screenshot({ path: info.outputPath(`${name}.png`), fullPage: false });
}

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(page.viewportSize()!.width);
}

async function trap(page: Page, dialog: Locator) {
  await expect.poll(() => dialog.evaluate(node => node.contains(document.activeElement))).toBe(true);
  for (const key of ['Tab', 'Shift+Tab']) for (let i = 0; i < 14; i++) {
    await page.keyboard.press(key);
    expect(await dialog.evaluate(node => node.contains(document.activeElement))).toBe(true);
  }
}

test('normal detail, cover/step image and video fit 360 px @phone', async ({ page }, info) => {
  await setup(page);
  await page.goto('/recipes/101');
  await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
  await expect(page.getByRole('img', { name: 'Bước 1 – ảnh 1' })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Nguồn mẫu' })).toHaveAttribute('href', 'https://source.example.test/recipe');
  await capture(page, info, 'normal-360');
  await noOverflow(page);
  for (const target of [page.getByRole('img', { name: 'Gà kho gừng' }), page.getByRole('img', { name: 'Bước 1 – ảnh 1' }), page.getByTitle('Video: Gà kho gừng')]) {
    const b = await target.boundingBox();
    expect(b!.x).toBeGreaterThanOrEqual(0); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
  }
});

test('maximum-length unbroken recipe text wraps inside 360 px @phone', async ({ page }, info) => {
  await setup(page, recipe(true));
  await page.goto('/recipes/101');
  await expect(page.getByRole('heading', { level: 1, name: 'C'.repeat(100) })).toBeVisible();
  await capture(page, info, 'long-content-360');
  await noOverflow(page);
  const nodes = page.locator('.wx-detail h1, .wx-detail__desc, .wx-step__title, .wx-step__text, .wx-detail .wx-panel');
  for (const node of await nodes.all()) {
    const b = await node.boundingBox(); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
    expect(await node.evaluate(n => n.scrollWidth <= n.clientWidth + 1)).toBe(true);
  }
});

test('long import dialog fits 360 px and traps/restores keyboard focus @phone', async ({ page }, info) => {
  await setup(page, recipe(true));
  await page.goto('/recipes/101');
  const opener = page.getByRole('button', { name: 'Thêm vào danh sách đi chợ', exact: true });
  await expect(opener).toBeVisible(); await tabTo(page, opener); await page.keyboard.press('Enter');
  const dialog = page.getByRole('dialog', { name: 'Thêm vào danh sách đi chợ' });
  await expect(dialog).toBeVisible(); await capture(page, info, 'import-360');
  const b = await dialog.boundingBox();
  expect(b!.x).toBeGreaterThanOrEqual(0); expect(b!.x + b!.width).toBeLessThanOrEqual(360);
  expect(await dialog.evaluate(n => n.scrollWidth <= n.clientWidth + 1)).toBe(true);
  await trap(page, dialog); await page.keyboard.press('Escape');
  await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
});

test('keyboard reaches ingredients/save/import/plan controls and returns from dialogs', async ({ page }) => {
  const calls = await setup(page);
  await page.goto('/recipes/101');
  await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
  const save = page.getByRole('button', { name: 'Lưu công thức', exact: true });
  await tabTo(page, save); await page.keyboard.press('Enter');
  await expect(page.getByRole('button', { name: 'Đã lưu', exact: true })).toHaveAttribute('aria-pressed', 'true');
  expect(calls.saves).toBe(1);
  const opener = page.getByRole('button', { name: 'Thêm vào danh sách đi chợ', exact: true });
  await tabTo(page, opener); await page.keyboard.press('Enter');
  const dialog = page.getByRole('dialog', { name: 'Thêm vào danh sách đi chợ' });
  await expect(dialog).toBeVisible(); await trap(page, dialog); await page.keyboard.press('Escape');
  await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
  await page.keyboard.press('Enter'); await expect(dialog).toBeVisible();
  const plus = dialog.getByRole('button', { name: 'Thêm khẩu phần' });
  await tabTo(page, plus); expect(await plus.evaluate(n => getComputedStyle(n).outlineStyle)).not.toBe('none');
  await page.keyboard.press('Enter'); await expect(dialog.getByText('3,5 người', { exact: true })).toBeVisible();
  await tabTo(page, dialog.getByRole('checkbox', { name: 'Gừng' })); await page.keyboard.press('Space');
  await tabTo(page, dialog.getByRole('button', { name: 'Thêm 1 món', exact: true })); await page.keyboard.press('Enter');
  await expect(dialog).toHaveCount(0); await expect(opener).toBeFocused();
  expect(calls.imports).toEqual([{ recipeId: 101, targetServings: 3.5, excludedIngredientIds: [31] }]);
  await expect(page.getByRole('status').filter({ hasText: 'Đã thêm vào danh sách đi chợ.' })).toBeVisible();
  const plan = page.getByRole('button', { name: 'Thêm vào thực đơn', exact: true });
  await tabTo(page, plan); await page.keyboard.press('Enter');
  const planDialog = page.getByRole('dialog'); await expect(planDialog).toBeVisible();
  await trap(page, planDialog); await page.keyboard.press('Escape'); await expect(plan).toBeFocused();
  // the page lists the ingredients to read; ticks and servings live in the import dialog
  await expect(page.getByText('Thịt gà', { exact: false }).first()).toBeVisible();
});

test('the section links and "Bắt đầu nấu" stay in reach while scrolling', async ({ page }) => {
  const value = recipe();
  value.steps = Array.from({ length: 8 }, (_, index) => ({ ...value.steps[0], position: index + 1 }));
  await setup(page, value);
  await page.goto('/recipes/101');
  // one way into Cooking Mode at a time: the big one, then the one in the bar once the big one has scrolled away
  const cook = page.getByRole('link', { name: 'Bắt đầu nấu' });
  await expect(cook).toHaveCount(1); await expect(cook).toHaveClass(/wx-detail__cook/);
  const sections = page.getByRole('navigation', { name: 'Các phần của công thức' });
  await tabTo(page, sections.getByRole('link', { name: 'Đánh giá' })); await page.keyboard.press('Enter');
  const reviews = page.getByRole('heading', { name: 'Đánh giá', exact: true });
  await expect(reviews).toBeFocused(); await expect(reviews).toBeInViewport();
  await expect(sections.getByRole('link', { name: 'Đánh giá' })).toHaveAttribute('aria-current', 'location');
  await expect(cook.last()).not.toHaveClass(/wx-detail__cook/); await expect(cook.last()).toBeInViewport();
  // the ingredients stay on screen beside the steps, yet their link goes back to where both start
  await sections.getByRole('link', { name: 'Nguyên liệu' }).click();
  await expect(page.getByRole('heading', { name: 'Các bước' })).toBeInViewport();
  await expect(sections.getByRole('link', { name: 'Nguyên liệu' })).toHaveAttribute('aria-current', 'location');
});

test('"Thành phẩm" shows one sentence, opens by keyboard and prints in full', async ({ page }) => {
  const value = recipe();
  value.steps.push({ position: 2, title: 'Thành phẩm', content: 'Gà mềm, thơm. Ăn là mê!\nBảo quản trong ngăn mát 3 ngày.\nChúc bạn thành công!', timerSeconds: null, imageUrls: ['/test-media/done.png'] });
  await setup(page, value);
  await page.goto('/recipes/101');
  const step = page.getByRole('listitem').filter({ has: page.getByRole('heading', { name: 'Thành phẩm' }) });
  await expect(step.getByText('Gà mềm, thơm.')).toBeVisible();
  await expect(step.getByText('Bảo quản trong ngăn mát 3 ngày.')).toBeVisible();
  const praise = [step.getByText('Ăn là mê!'), step.getByText('Chúc bạn thành công!')];
  for (const text of praise) await expect(text).toBeHidden();
  await page.emulateMedia({ media: 'print' });
  for (const text of praise) await expect(text).toBeVisible();
  await page.emulateMedia({ media: 'screen' });
  await tabTo(page, step.getByRole('button', { name: 'Xem thêm' })); await page.keyboard.press('Enter');
  for (const text of praise) await expect(text).toBeVisible();
  await expect(step.getByRole('button', { name: 'Thu gọn' })).toHaveAttribute('aria-expanded', 'true');
});

test('loading has a named status and remains within 360 px @phone', async ({ page }, info) => {
  await setup(page);
  let release!: () => void;
  const gate = new Promise<void>(resolve => { release = resolve; });
  await page.route('**/api/v1/recipes/101', async route => { await gate; await route.fulfill({ json: recipe() }); });
  try {
    await page.goto('/recipes/101');
    await expect(page.getByTestId('detail-skeleton')).toBeVisible();
    await capture(page, info, 'loading-360'); await noOverflow(page);
    await expect(page.getByRole('status', { name: 'Đang tải công thức' })).toBeVisible();
  } finally { release(); }
  await expect(page.getByRole('heading', { name: 'Gà kho gừng', level: 1 })).toBeVisible();
});

test('retry by keyboard moves focus to the recovered recipe heading', async ({ page }, info) => {
  await setup(page);
  let failing = true;
  await page.route('**/api/v1/recipes/101', route => failing
    ? route.fulfill({ status: 500, json: { status: 500, code: 'TEST_FAILURE' } }) : route.fulfill({ json: recipe() }));
  await page.goto('/recipes/101');
  const retry = page.getByRole('button', { name: 'Thử lại', exact: true });
  await expect(retry).toBeVisible(); await tabTo(page, retry);
  failing = false; await page.keyboard.press('Enter');
  const title = page.getByRole('heading', { name: 'Gà kho gừng', level: 1 });
  await expect(title).toBeVisible(); await capture(page, info, 'retry-desktop');
  await expect(title).toBeFocused();
});

test('404 fits 360 px and its home action works by keyboard @phone', async ({ page }, info) => {
  await setup(page);
  await page.route('**/api/v1/recipes/999', route => route.fulfill({ status: 404, json: { status: 404, code: 'NOT_FOUND' } }));
  await page.goto('/recipes/999');
  await expect(page.getByRole('heading', { name: 'Công thức này không còn tồn tại' })).toBeVisible();
  await capture(page, info, '404-360'); await noOverflow(page);
  const back = page.getByRole('link', { name: 'Về Khám phá', exact: true });
  await tabTo(page, back); await page.keyboard.press('Enter'); await expect(page).toHaveURL(/\/$/);
});
