import { expect, test, type Page } from '@playwright/test';
import { FakeAuthApi, type Role } from './fakeAuthApi';

const DASHBOARD_METRICS = {
  publishedRecipes: 1284,
  publishedRecipesThisWeek: 36,
  pendingRecipes: 14,
  oldestPendingSubmittedAt: '2026-10-20T10:00:00Z',
  totalUsers: 5920,
  newUsersThisWeek: 212,
  openReports: 6,
  activeUsers7d: 1430,
  totalReviewsAndCooksnaps: 8411,
  platformAverageRating: 4.4,
  proposedIngredients: 3,
  popularRecipes: [],
};

const EMPTY_PAGE = { items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 };

async function setupAdminE2E(page: Page, options: { signedIn?: boolean; role?: Role } = {}) {
  const api = new FakeAuthApi(options);
  await api.install(page);

  await page.route('**/api/v1/admin/**', (route) => {
    const pathname = new URL(route.request().url()).pathname.replace(/^\/api\/v1/, '');
    if (pathname === '/admin/dashboard') return route.fulfill({ json: DASHBOARD_METRICS });
    if (pathname === '/admin/users/actors') return route.fulfill({ json: {} });
    if (pathname === '/admin/taxonomies/lookups') return route.fulfill({ json: { allergens: [], aisleCategories: [] } });
    if (pathname === '/admin/audit-logs') return route.fulfill({ json: { content: [], page: 0, size: 20, hasNext: false } });
    if (pathname === '/admin/featured-recipes') return route.fulfill({ json: [] });
    return route.fulfill({ json: EMPTY_PAGE });
  });

  await page.route('**/api/v1/recipes/**', (route) => {
    const pathname = new URL(route.request().url()).pathname.replace(/^\/api\/v1/, '');
    if (pathname === '/recipes/featured') return route.fulfill({ json: { items: [] } });
    if (pathname === '/recipes/search/options') {
      return route.fulfill({
        json: {
          categories: [],
          cuisines: [],
          methods: [],
          timeRanges: [],
          difficulties: ['EASY', 'MEDIUM', 'HARD'],
          diets: [],
          sorts: ['NEWEST'],
        },
      });
    }
    if (pathname === '/recipes/search') {
      return route.fulfill({
        json: {
          items: [],
          page: 0,
          pageSize: 20,
          totalItems: 0,
          totalPages: 0,
          sort: 'NEWEST',
          keyword: '',
          keywordTruncated: false,
          appliedFilters: { cuisines: [], categories: [], difficulties: [], methods: [] },
          dietary: { profileAvailable: false, applied: false, hiddenCount: 0, showingHidden: false },
        },
      });
    }
    return route.fulfill({ json: EMPTY_PAGE });
  });

  return api;
}

const sidebar = (page: Page) => page.getByRole('complementary', { name: 'Điều hướng khu vực quản trị' });

test.describe('FR-021 (100) & FR-011 (010) – ADMINISTRATOR admin-only isolation', () => {
  test('signing in as ADMINISTRATOR from /login routes directly to /admin and ignores non-admin ?redirect=', async ({ page }) => {
    await setupAdminE2E(page, { signedIn: false, role: 'ADMINISTRATOR' });

    await page.goto('/login?redirect=%2Fmeal-planner');
    await page.getByLabel('Email').fill('admin@wikicook.vn');
    await page.getByLabel('Mật khẩu', { exact: true }).fill('Admin123!');
    await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click();

    await expect(page).toHaveURL(/\/admin$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeVisible();
  });

  test('ADMINISTRATOR navigates sidebar screens, sees no public exit link, and stays in /admin on logo click', async ({ page }) => {
    await setupAdminE2E(page, { signedIn: true, role: 'ADMINISTRATOR' });
    await page.goto('/admin');

    const side = sidebar(page);
    await expect(page.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeVisible();

    for (const label of [
      'Bảng điều khiển',
      'Hàng đợi duyệt',
      'Xử lý báo cáo',
      'Nguyên liệu đề xuất',
      'Người dùng',
      'Danh mục',
      'Nổi bật',
      'Ước tính dinh dưỡng',
      'Nhật ký kiểm toán',
    ]) {
      await expect(side.getByRole('link', { name: new RegExp(label) })).toBeVisible();
    }
    await expect(side.getByRole('link', { name: 'Về trang công khai' })).toHaveCount(0);

    await side.getByRole('link', { name: 'Người dùng' }).click();
    await expect(page).toHaveURL(/\/admin\/users$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Người dùng' })).toBeVisible();

    await side.getByRole('link', { name: 'Danh mục' }).click();
    await expect(page).toHaveURL(/\/admin\/taxonomy$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Danh mục' })).toBeVisible();

    await side.getByRole('link', { name: 'Nhật ký kiểm toán' }).click();
    await expect(page).toHaveURL(/\/admin\/audit-logs$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Nhật ký kiểm toán' })).toBeVisible();

    await side.locator('a.wk-logo').click();
    await expect(page).toHaveURL(/\/admin$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeVisible();
  });

  test('direct visits outside /admin/* or invalid /admin/* subpaths redirect ADMINISTRATOR back to /admin', async ({ page }) => {
    const api = await setupAdminE2E(page, { signedIn: true, role: 'ADMINISTRATOR' });

    for (const path of ['/', '/search?q=pho', '/meal-planner', '/profile', '/cooking/1', '/admin/khong-ton-tai']) {
      await page.goto(path);
      await expect(page).toHaveURL(/\/admin$/);
      await expect(page.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeVisible();
    }

    expect(api.calls).not.toContain('GET /me/profile');
  });

  test('signing out from AdminLayout sidebar calls POST /auth/logout and redirects ADMINISTRATOR to /login', async ({ page }) => {
    const api = await setupAdminE2E(page, { signedIn: true, role: 'ADMINISTRATOR' });
    await page.goto('/admin');

    const signOutBtn = sidebar(page).getByRole('button', { name: 'Đăng xuất' });
    await expect(signOutBtn).toBeVisible();
    await signOutBtn.click();

    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Chào mừng trở lại' })).toBeVisible();
    expect(api.calls).toContain('POST /auth/logout');
    expect(api.account).toBeNull();
  });

  test('MODERATOR retains "Về trang công khai" link and full access to "/"', async ({ page }) => {
    await setupAdminE2E(page, { signedIn: true, role: 'MODERATOR' });
    await page.goto('/admin');

    const side = sidebar(page);
    const backLink = side.getByRole('link', { name: 'Về trang công khai' });
    await expect(backLink).toBeVisible();
    await expect(side.getByRole('link', { name: 'Danh mục' })).toHaveCount(0);

    await backLink.click();
    await expect(page).toHaveURL(/localhost:\d+\/$/);
    await expect(page.getByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).toBeVisible();
    await expect(page.locator('header.wx-nav').getByRole('link', { name: 'Quản trị' })).toHaveAttribute('href', '/admin');
  });
});

test.describe('360 px @phone', () => {
  test.use({ viewport: { width: 360, height: 640 } });

  test('AdminLayout sign-out button fits 360 x 640 without horizontal overflow and signs out to /login @phone', async ({ page }) => {
    const api = await setupAdminE2E(page, { signedIn: true, role: 'ADMINISTRATOR' });
    await page.goto('/admin');

    await expect(page.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeVisible();
    const signOutBtn = sidebar(page).getByRole('button', { name: 'Đăng xuất' });
    await expect(signOutBtn).toBeVisible();

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
    expect(overflow).toBeLessThanOrEqual(0);

    const box = await signOutBtn.boundingBox();
    expect(box).not.toBeNull();
    expect(box!.x).toBeGreaterThanOrEqual(0);
    expect(box!.x + box!.width).toBeLessThanOrEqual(360);

    await signOutBtn.click();
    await expect(page).toHaveURL(/\/login$/);
    expect(api.calls).toContain('POST /auth/logout');
  });
});
