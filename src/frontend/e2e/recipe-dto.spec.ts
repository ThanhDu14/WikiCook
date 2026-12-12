import { expect, test } from '@playwright/test';
import { nullableDetail } from '../src/features/recipe-editor/__tests__/dtoFixtures';
import { emptyList } from '../src/features/reviews/__tests__/fixtures';
import { FakeAuthApi } from './fakeAuthApi';

for (const variant of ['untitled-draft', 'named-draft', 'published'] as const) {
  test(`T004 displays ${variant} without inventing missing fields`, async ({ page }, testInfo) => {
    await new FakeAuthApi({ signedIn: true }).install(page);
    const detail = nullableDetail();
    detail.author.id = variant === 'published' ? 7 : 1; // FakeAuthApi's signed-in owner is 1.
    const errors: string[] = [];
    const writes: string[] = [];
    page.on('pageerror', error => errors.push(error.message));
    if (variant !== 'untitled-draft') detail.title = 'Canh rau củ';
    if (variant === 'published') {
      detail.status = 'PUBLISHED'; detail.difficulty = 'MEDIUM'; detail.servings = 3;
      detail.prepTimeMinutes = 10; detail.cookTimeMinutes = 15; detail.totalTimeMinutes = 25;
      detail.isOwner = false;
    }
    await page.route('**/api/v1/**', async route => {
      const request = route.request();
      const path = new URL(request.url()).pathname;
      if (!['GET', 'HEAD'].includes(request.method()) && !path.startsWith('/api/v1/auth/')) writes.push(`${request.method()} ${path}`);
      if (path === '/api/v1/recipes/44004') return route.fulfill({ json: detail });
      if (path === '/api/v1/recipes/44004/reviews') return route.fulfill({ json: emptyList() });
      if (path.includes('/bookmarks')) return route.fulfill({ json: { bookmarked: false, collectionIds: [] } });
      return route.fallback();
    });
    await page.goto('/recipes/44004');
    const title = detail.title ?? 'Công thức chưa đặt tên';
    await expect(page.getByRole('heading', { level: 1, name: title, exact: true })).toBeVisible();
    await expect(page.getByRole('navigation', { name: 'Vị trí' }).getByText(title, { exact: true })).toBeVisible();
    await expect(page.getByRole('img', { name: `Ảnh ${title}` })).toBeVisible();
    if (variant === 'published') {
      await expect(page.getByText('Vừa', { exact: true })).toBeVisible();
      await expect(page.getByText('25 phút', { exact: true })).toBeVisible();
      await expect(page.getByText('3 phần', { exact: true })).toBeVisible();
      await expect(page.getByRole('link', { name: 'Bắt đầu nấu' })).toHaveAttribute('href', '/cooking/44004');
      await expect(page.getByText('Chưa chọn độ khó')).toHaveCount(0);
    } else {
      await expect(page.getByText('Chưa chọn độ khó', { exact: true })).toBeVisible();
      await expect(page.getByText('Dễ', { exact: true })).toHaveCount(0);
      await expect(page.getByRole('link', { name: 'Bắt đầu nấu' })).toHaveCount(0);
      expect(detail.difficulty).toBeNull();
    }
    expect(writes).toEqual([]);
    expect(errors).toEqual([]);
    await page.screenshot({ path: `../../docs/test/evidence/scrum-94-t004-2026-12-11/${testInfo.project.name}-${variant}.png` });
  });
}
