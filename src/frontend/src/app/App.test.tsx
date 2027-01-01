import { configure, getConfig, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { AuthProvider } from '@/features/auth/AuthProvider';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { searchHandlers } from '@/features/search/__tests__/handlers';
import { makeList } from '@/features/shopping-list/test/fixtures';
import { server } from '@/test/server';
import { routerFuture, routes } from './routes';

function renderAt(path: string) {
  const router = createMemoryRouter(routes, { initialEntries: [path], future: routerFuture });
  render(
    <AuthProvider>
      <RouterProvider router={router} future={{ v7_startTransition: true }} />
    </AuthProvider>,
  );
  return router;
}

/** The app header; pages may have a <header> of their own. */
const appHeader = () => document.querySelector<HTMLElement>('header.wx-nav')!;

const activeTitle = () => screen.findByRole('heading', { level: 1, name: 'Danh sách mua sắm 31/10' });

// The first visit to a page also imports its module, which can take longer than the default second.
const { asyncUtilTimeout } = getConfig();
beforeAll(() => configure({ asyncUtilTimeout: 10_000 }));
afterAll(() => configure({ asyncUtilTimeout }));

describe('app shell', { timeout: 15_000 }, () => {
  beforeEach(() => {
    server.use(
      signedInHandler(), // the member pages (meal planner, shopping list) need a session (spec 010 T054)
      ...searchHandlers,
      http.get('/api/v1/shopping-lists/active', () => HttpResponse.json(makeList())),
      http.get('/api/v1/shopping-lists/history', () => HttpResponse.json([])),
    );
  });

  it('renders the home page at /', async () => {
    renderAt('/');

    expect(await screen.findByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: 'WikiCook' }).length).toBeGreaterThan(0);
    expect(screen.getAllByRole('navigation', { name: 'Điều hướng chính' })).toHaveLength(2); // header + mobile bar
    const header = appHeader();
    expect(within(header).getByRole('link', { name: 'Khám phá' })).toHaveAttribute('aria-current', 'page');
  });

  it('keeps "Khám phá" highlighted on the search results', async () => {
    renderAt('/search?q=ga');

    await screen.findAllByRole('searchbox');
    const links = screen.getAllByRole('link', { name: 'Khám phá' });
    expect(links).toHaveLength(2); // header + mobile bar
    links.forEach((link) => expect(link).toHaveAttribute('aria-current', 'page'));
  });

  it('has the header of the screens: logo, main links, search and account (W-MP01)', async () => {
    renderAt('/shopping-list');
    await activeTitle();

    const header = appHeader();
    const nav = within(header).getByRole('navigation', { name: 'Điều hướng chính' });
    expect(within(nav).getByRole('link', { name: 'Khám phá' })).toHaveAttribute('href', '/');
    expect(within(nav).getByRole('link', { name: 'Khám phá' })).not.toHaveAttribute('aria-current', 'page');
    expect(within(nav).getByRole('link', { name: 'Thực đơn' })).toHaveAttribute('href', '/meal-planner');
    expect(within(nav).getByRole('link', { name: 'Đi chợ' })).toHaveAttribute('href', '/shopping-list');
    expect(within(nav).getByRole('link', { name: 'Đã lưu' })).toHaveAttribute('href', '/saved'); // 080
    // the search box opens the results; the bell belongs to a module not built yet
    expect(within(header).getByRole('searchbox', { name: 'Tìm kiếm' })).toBeEnabled();
    expect(within(header).getByRole('button', { name: 'Thông báo' })).toBeDisabled();
  });

  it('has the footer of the screens', async () => {
    renderAt('/shopping-list');
    await activeTitle();

    const footer = screen.getByRole('contentinfo');
    expect(within(footer).queryByText(/cộng đồng biên soạn|Backend/)).not.toBeInTheDocument();
    const links = within(footer).getByRole('navigation', { name: 'Liên kết chân trang' });
    for (const label of ['Giới thiệu', 'Quy tắc cộng đồng', 'Điều khoản', 'Quyền riêng tư']) {
      expect(within(links).getByText(label)).toBeInTheDocument();
    }
  });

  it('the shopping list import of a week goes to the shopping list until D builds it', async () => {
    renderAt('/shopping-list/import?weekStart=2026-11-30');

    expect(await activeTitle()).toBeInTheDocument();
  });

  it('renders search results at /search', async () => {
    renderAt('/search?q=ga');

    expect(await screen.findByRole('heading', { level: 1, name: 'Kết quả' })).toBeInTheDocument();
    expect(await screen.findByText(/42 công thức/i)).toBeInTheDocument();
    // one search box: that of the page, with the keyword
    expect(screen.getAllByRole('searchbox')).toHaveLength(1);
    expect(screen.getByRole('searchbox', { name: 'Tìm kiếm' })).toHaveValue('ga');
  });

  it('renders the active shopping list at /shopping-list', async () => {
    renderAt('/shopping-list');

    expect(await activeTitle()).toBeInTheDocument();
    const header = appHeader();
    expect(within(header).getByRole('link', { name: 'Đi chợ' })).toHaveAttribute('aria-current', 'page');
  });

  it('renders the meal planner at /meal-planner', async () => {
    server.use(http.get('/api/v1/meal-plans/:week', () => HttpResponse.json({ status: 500 }, { status: 500 })));
    renderAt('/meal-planner');

    expect(await screen.findByText('Thực đơn tuần')).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1 })).toBeInTheDocument();
    const header = appHeader();
    expect(within(header).getByRole('link', { name: 'Thực đơn' })).toHaveAttribute('aria-current', 'page');
  });

  it('renders the shopping history at /shopping-list/history', async () => {
    renderAt('/shopping-list/history');

    expect(await screen.findByRole('heading', { level: 1, name: 'Lịch sử mua sắm' })).toBeInTheDocument();
  });

  it('shows a not-found page for unknown paths', async () => {
    renderAt('/khong-ton-tai');

    expect(await screen.findByRole('heading', { name: 'Không tìm thấy trang' })).toBeInTheDocument();
    expect(screen.getByText('Lỗi 404')).toBeInTheDocument(); // W-CM01
  });

  it('navigates back to the home page from the not-found page', async () => {
    renderAt('/khong-ton-tai');

    await userEvent.click(await screen.findByRole('link', { name: 'Về trang chủ' }));

    expect(await screen.findByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).toBeInTheDocument();
  });

  it('sends a guest from a member page to /login with the page as redirect (spec 010 T054)', async () => {
    server.use(http.post('/api/v1/auth/refresh', () => HttpResponse.json({ status: 401, code: 'UNAUTHENTICATED' }, { status: 401 })));
    const router = renderAt('/meal-planner?week=2026-10-26');

    expect(await screen.findByRole('heading', { level: 1, name: 'Chào mừng trở lại' })).toBeInTheDocument();
    expect(router.state.location.pathname + router.state.location.search).toBe(
      `/login?redirect=${encodeURIComponent('/meal-planner?week=2026-10-26')}`,
    );
  });

  it('keeps the home page, search and cooking mode open to guests', async () => {
    server.use(http.post('/api/v1/auth/refresh', () => HttpResponse.json({ status: 401, code: 'UNAUTHENTICATED' }, { status: 401 })));
    const router = renderAt('/');

    expect(await screen.findByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/');
  });

  it('renders the sign-in and register screens outside the app shell', async () => {
    server.use(http.post('/api/v1/auth/refresh', () => HttpResponse.json({ status: 401, code: 'UNAUTHENTICATED' }, { status: 401 })));
    renderAt('/register');

    expect(await screen.findByRole('heading', { level: 1, name: 'Tạo tài khoản' })).toBeInTheDocument();
    expect(document.querySelector('header.wx-nav')).toBeNull();
  });

  it('shows the access-denied page inside the app shell', async () => {
    renderAt('/access-denied');

    expect(await screen.findByText('Bạn không có quyền xem trang này')).toBeInTheDocument();
    expect(appHeader()).not.toBeNull();
  });

  it('renders the account pages for a signed-in member', async () => {
    server.use(
      http.get('/api/v1/me/profile', () =>
        HttpResponse.json({ id: 1, displayName: 'Thanh Du', version: 1, account: { email: 'thanhdu@gmail.com', role: 'MEMBER', status: 'ACTIVE', emailVerified: true, hasPassword: true, googleLinked: false, createdAt: '2026-10-01T00:00:00Z' } }),
      ),
    );
    renderAt('/profile');

    expect(await screen.findByRole('heading', { level: 1, name: 'Thanh Du' })).toBeInTheDocument();
  });
});

const adminDashboardMetrics = {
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

describe('ADMINISTRATOR isolation to /admin/*', { timeout: 25_000 }, () => {
  beforeEach(() => {
    server.use(
      signedInHandler({ role: 'ADMINISTRATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(adminDashboardMetrics)),
      // Keep non-admin routes from failing MSW unhandled-request checks during TDD RED before routes.tsx blocks them.
      http.get('/api/v1/*', () => HttpResponse.json({ status: 500 }, { status: 500 })),
    );
  });

  it.each([
    '/',
    '/search?q=pho',
    '/meal-planner',
    '/shopping-list',
    '/saved',
    '/profile',
    '/recipes/1',
    '/profiles/2',
    '/cooking/1',
    '/access-denied',
    '/khong-ton-tai',
  ])('redirects ADMINISTRATOR from %s to /admin without rendering AppLayout', async (path) => {
    const router = renderAt(path);

    expect(await screen.findByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeInTheDocument();
    await waitFor(() => expect(router.state.location.pathname).toBe('/admin'));
    expect(screen.queryByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).not.toBeInTheDocument();
    expect(screen.queryByRole('navigation', { name: 'Điều hướng chính' })).not.toBeInTheDocument();
  });

  it('redirects unknown /admin/* paths to /admin instead of NotFoundPage', async () => {
    const router = renderAt('/admin/khong-ton-tai');

    expect(await screen.findByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeInTheDocument();
    await waitFor(() => expect(router.state.location.pathname).toBe('/admin'));
    expect(screen.queryByRole('link', { name: 'Về trang chủ' })).not.toBeInTheDocument();
  });

  it('keeps "/" and "Quản trị" nav link accessible for MODERATOR', async () => {
    server.use(signedInHandler({ role: 'MODERATOR' }), ...searchHandlers);
    const router = renderAt('/');

    expect(await screen.findByRole('heading', { level: 1, name: 'Hôm nay nấu gì?' })).toBeInTheDocument();
    expect(router.state.location.pathname).toBe('/');
    expect(within(appHeader()).getByRole('link', { name: 'Quản trị' })).toHaveAttribute('href', '/admin');
  });
});

