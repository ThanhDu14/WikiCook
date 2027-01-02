import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import type { RouteObject } from 'react-router-dom';
import { AppLayout } from '@/app/AppLayout';
import { routes } from '@/app/routes';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import * as navigation from '@/features/auth/lib/navigation';
import { server } from '@/test/server';
import { registerNutritionAdminPage } from '../lib/adminSlotRegistry';

vi.mock('@/features/auth/lib/navigation', () => ({ leaveTo: vi.fn() }));

const mockMetrics = {
  publishedRecipes: 1284,
  publishedRecipesThisWeek: 36,
  pendingRecipes: 14,
  oldestPendingSubmittedAt: '2026-10-25T10:00:00Z',
  totalUsers: 5920,
  newUsersThisWeek: 212,
  openReports: 6,
  activeUsers7d: 1430,
  totalReviewsAndCooksnaps: 8411,
  platformAverageRating: 4.4,
  proposedIngredients: 3,
  popularRecipes: [],
};

function stubAdminLayoutApis() {
  server.use(
    http.get('/api/v1/admin/dashboard', () => HttpResponse.json(mockMetrics)),
    http.get('/api/v1/admin/audit-logs', () =>
      HttpResponse.json({ content: [], page: 0, size: 20, hasNext: false }),
    ),
    http.get('/api/v1/admin/users/actors', () => HttpResponse.json({})),
    http.get('/api/v1/admin/taxonomies/lookups', () =>
      HttpResponse.json({ allergens: [], aisleCategories: [] }),
    ),
    http.get('/api/v1/admin/taxonomies/:type', () =>
      HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 }),
    ),
    http.get('/api/v1/admin/featured-recipes', () => HttpResponse.json([])),
    http.get('/api/v1/admin/moderation/recipes/published', () =>
      HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 10 }),
    ),
  );
}

const headerRoutes: RouteObject[] = [
  {
    element: <AppLayout />,
    children: [{ index: true, element: <p>home</p> }],
  },
];

describe('AdminLayout, header entry & RequireRole guards (spec 100)', () => {
  beforeEach(() => {
    vi.mocked(navigation.leaveTo).mockReset();
  });

  afterEach(() => {
    registerNutritionAdminPage(null);
  });

  it('shows "Quản trị" header link to /admin only for MODERATOR or ADMINISTRATOR', async () => {
    server.use(signedInHandler({ role: 'MEMBER' }));
    const { unmount } = renderWithAuth(headerRoutes, '/');
    const nav = () => document.querySelector<HTMLElement>('header.wx-nav nav.wx-nav__links')!;
    await within(document.querySelector<HTMLElement>('header.wx-nav')!).findByRole('link', { name: 'Tài khoản của tôi' });
    expect(within(nav()).queryByRole('link', { name: 'Quản trị' })).not.toBeInTheDocument();
    unmount();

    server.use(signedInHandler({ role: 'MODERATOR' }));
    renderWithAuth(headerRoutes, '/');
    const adminLink = await within(nav()).findByRole('link', { name: 'Quản trị' });
    expect(adminLink).toHaveAttribute('href', '/admin');
  });

  it('redirects guests to /login and MEMBER users to /access-denied on /admin', async () => {
    const { unmount } = renderWithAuth(routes, '/admin');
    expect(await screen.findByRole('heading', { name: 'Chào mừng trở lại' })).toBeInTheDocument();
    unmount();

    server.use(signedInHandler({ role: 'MEMBER' }));
    renderWithAuth(routes, '/admin');
    expect(await screen.findByText('Bạn không có quyền xem trang này')).toBeInTheDocument();
  });

  it('hides Admin-only sidebar links from MODERATOR and blocks direct /admin/taxonomy access', async () => {
    server.use(signedInHandler({ role: 'MODERATOR' }));
    stubAdminLayoutApis();

    const { unmount } = renderWithAuth(routes, '/admin');
    const side = await screen.findByRole('complementary', { name: 'Điều hướng khu vực quản trị' });

    await waitFor(() => {
      expect(within(side).getByRole('link', { name: /Hàng đợi duyệt/ })).toHaveTextContent('14');
      expect(within(side).getByRole('link', { name: /Xử lý báo cáo/ })).toHaveTextContent('6');
      expect(within(side).getByRole('link', { name: /Nguyên liệu đề xuất/ })).toHaveTextContent('3');
    });
    expect(within(side).getByRole('link', { name: /Bảng điều khiển/ })).toBeInTheDocument();
    expect(within(side).getByRole('link', { name: /Người dùng/ })).toBeInTheDocument();

    expect(within(side).queryByRole('link', { name: /Danh mục/ })).not.toBeInTheDocument();
    expect(within(side).queryByRole('link', { name: /Nổi bật/ })).not.toBeInTheDocument();
    expect(within(side).queryByRole('link', { name: /Ước tính dinh dưỡng/ })).not.toBeInTheDocument();
    expect(within(side).queryByRole('link', { name: /Nhật ký kiểm toán/ })).not.toBeInTheDocument();
    unmount();

    renderWithAuth(routes, '/admin/taxonomy');
    expect(await screen.findByText('Bạn không có quyền xem trang này')).toBeInTheDocument();
  });

  it('shows all 9 sidebar links for ADMINISTRATOR, redirects /admin/audit, and renders Spec 090 slot', async () => {
    server.use(signedInHandler({ role: 'ADMINISTRATOR' }));
    stubAdminLayoutApis();
    registerNutritionAdminPage(() => <div data-testid="spec-090-slot">Module 090 Nutrition UI</div>);

    const { router, unmount } = renderWithAuth(routes, '/admin/audit');
    await waitFor(() => expect(router.state.location.pathname).toBe('/admin/audit-logs'));

    const side = await screen.findByRole('complementary', { name: 'Điều hướng khu vực quản trị' });
    expect(within(side).getByRole('link', { name: /Danh mục/ })).toBeInTheDocument();
    expect(within(side).getByRole('link', { name: /Nổi bật/ })).toBeInTheDocument();
    expect(within(side).getByRole('link', { name: /Ước tính dinh dưỡng/ })).toBeInTheDocument();
    expect(within(side).getByRole('link', { name: /Nhật ký kiểm toán/ })).toBeInTheDocument();
    unmount();

    renderWithAuth(routes, '/admin/nutrition');
    expect(await screen.findByTestId('spec-090-slot')).toBeInTheDocument();
  });

  it('isolates AdminLayout sidebar for ADMINISTRATOR: /admin logo, hidden public link, and sign-out to /login (FR-021)', async () => {
    const user = userEvent.setup();
    let loggedOut = false;
    server.use(
      signedInHandler({ role: 'ADMINISTRATOR' }),
      http.post('/api/v1/auth/logout', () => {
        loggedOut = true;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    stubAdminLayoutApis();

    renderWithAuth(routes, '/admin');
    const side = await screen.findByRole('complementary', { name: 'Điều hướng khu vực quản trị' });

    expect(within(side).getByRole('link', { name: /Wiki\s*Cook/i })).toHaveAttribute('href', '/admin');
    expect(within(side).queryByRole('link', { name: 'Về trang công khai' })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Về trang công khai' })).not.toBeInTheDocument();

    const signOutBtn = within(side).getByRole('button', { name: 'Đăng xuất' });
    await user.click(signOutBtn);

    await waitFor(() => expect(navigation.leaveTo).toHaveBeenCalledWith('/login'));
    expect(loggedOut).toBe(true);
  });

  it('keeps "/" logo, "Về trang công khai", and signs out to "/" for MODERATOR (FR-021)', async () => {
    const user = userEvent.setup();
    let loggedOut = false;
    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.post('/api/v1/auth/logout', () => {
        loggedOut = true;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    stubAdminLayoutApis();

    renderWithAuth(routes, '/admin');
    const side = await screen.findByRole('complementary', { name: 'Điều hướng khu vực quản trị' });

    expect(within(side).getByRole('link', { name: /Wiki\s*Cook/i })).toHaveAttribute('href', '/');
    expect(within(side).getByRole('link', { name: 'Về trang công khai' })).toHaveAttribute('href', '/');

    const signOutBtn = within(side).getByRole('button', { name: 'Đăng xuất' });
    await user.click(signOutBtn);

    await waitFor(() => expect(navigation.leaveTo).toHaveBeenCalledWith('/'));
    expect(loggedOut).toBe(true);
  });
});
