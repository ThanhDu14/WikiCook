import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { routes } from '@/app/routes';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';

const dashboardPayload = {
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
  popularRecipes: [
    {
      recipeId: 101,
      title: 'Bún bò Huế',
      reviewCount: 212,
      ratingAvg: 4.8,
      viewCount: 18204,
    },
  ],
};

describe('AdminDashboardPage (AD01) & AdminAuditLogsPage (AD10)', () => {
  it('renders 8 operational KPI stat cards and popular recipes table with viewCount', async () => {
    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardPayload)),
    );

    renderWithAuth(routes, '/admin');

    expect(await screen.findByText('Công thức đã đăng')).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'Bảng điều khiển' })).toBeInTheDocument();
    expect(screen.getByText('Điểm trung bình')).toBeInTheDocument();
    expect(screen.getByText('4.4')).toBeInTheDocument();
    expect(screen.getByText('Lượt xem')).toBeInTheDocument();
    expect(screen.getByText('Bún bò Huế')).toBeInTheDocument();
    expect(screen.getByText('18.204')).toBeInTheDocument();
  });

  it('resolves System, active actor names, and deleted users cleanly in AdminAuditLogsPage with filters and JSON modal', async () => {
    const user = userEvent.setup();
    let seenAction = '';
    let seenTargetType = '';

    server.use(
      signedInHandler({ id: 1, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardPayload)),
      http.get('/api/v1/admin/audit-logs', ({ request }) => {
        const url = new URL(request.url);
        seenAction = url.searchParams.get('action') ?? '';
        seenTargetType = url.searchParams.get('targetType') ?? '';
        return HttpResponse.json({
          content: [
            {
              id: 901,
              actorId: null,
              action: 'CONTENT_AUTO_QUARANTINED',
              targetType: 'REVIEW',
              targetId: 44,
              details: { reportCount: 10 },
              ipAddress: null,
              createdAt: '2026-10-28T09:14:00Z',
            },
            {
              id: 902,
              actorId: 99,
              action: 'RECIPE_APPROVED',
              targetType: 'RECIPE',
              targetId: 105,
              details: { beforeStatus: 'PENDING', afterStatus: 'PUBLISHED' },
              ipAddress: '127.0.0.1',
              createdAt: '2026-10-28T08:50:00Z',
            },
            {
              id: 903,
              actorId: 404,
              action: 'ACCOUNT_SUSPENDED',
              targetType: 'USER',
              targetId: 882,
              details: { reason: 'Spam lặp lại' },
              ipAddress: '10.0.0.5',
              createdAt: '2026-10-27T21:02:00Z',
            },
          ],
          page: 0,
          size: 20,
          hasNext: false,
        });
      }),
      http.get('/api/v1/admin/users/actors', () => HttpResponse.json({ '99': 'Đức Duy' })),
    );

    renderWithAuth(routes, '/admin/audit-logs');

    expect(await screen.findByText('Hệ thống')).toBeInTheDocument();
    expect(screen.getByText('Đức Duy')).toBeInTheDocument();
    expect(screen.getByText('Người dùng đã xóa')).toBeInTheDocument();
    expect(screen.getByText('Chỉ đọc. Không thể sửa hay xóa.')).toBeInTheDocument();

    const auditTable = screen.getByRole('table');
    const scrollWrapper = auditTable.closest('.admin-table-scroll') as HTMLElement | null;
    expect(scrollWrapper).not.toBeNull();
    expect(scrollWrapper?.style.overflowX).toBe('auto');
    expect(auditTable.style.minWidth).toBe('760px');

    // Open JSON detail modal
    const detailBtns = screen.getAllByRole('button', { name: 'Chi tiết' });
    await user.click(detailBtns[1]);
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByText('Địa chỉ IP: 127.0.0.1')).toBeInTheDocument();
    expect(within(dialog).getByText(/"afterStatus": "PUBLISHED"/)).toBeInTheDocument();
    await user.click(within(dialog).getByRole('button', { name: 'Đóng' }));

    // Filter by action and targetType
    await user.selectOptions(screen.getByLabelText('Hành động'), 'RECIPE_APPROVED');
    await user.selectOptions(screen.getByLabelText('Đối tượng'), 'RECIPE');
    await user.click(screen.getByRole('button', { name: 'Lọc' }));

    await waitFor(() => {
      expect(seenAction).toBe('RECIPE_APPROVED');
      expect(seenTargetType).toBe('RECIPE');
    });
  });

  it('shows published recipes section with search, pagination, and "Xóa công thức" only for ADMINISTRATOR (hidden for MODERATOR)', async () => {
    const user = userEvent.setup();
    const publishedQueries: Array<{ q: string; page: string }> = [];

    server.use(
      signedInHandler({ id: 1, role: 'MODERATOR', displayName: 'Mod' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardPayload)),
    );

    const modView = renderWithAuth(routes, '/admin');
    expect(await screen.findByText('Bún bò Huế')).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Công thức đã xuất bản' })).toBeNull();
    expect(screen.queryByRole('button', { name: 'Xóa công thức' })).toBeNull();
    modView.unmount();

    server.use(
      signedInHandler({ id: 2, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardPayload)),
      http.get('/api/v1/admin/moderation/recipes/published', ({ request }) => {
        const url = new URL(request.url);
        const q = url.searchParams.get('q') ?? '';
        const page = url.searchParams.get('page') ?? '0';
        publishedQueries.push({ q, page });
        return HttpResponse.json({
          items: [
            {
              recipeId: page === '1' ? 202 : 101,
              title: page === '1' ? 'Phở gà Hà Nội' : 'Bún bò Huế',
              authorId: 50,
              authorDisplayName: 'Đầu bếp An',
              cuisineName: 'Việt Nam',
              categoryName: 'Món nước',
              ratingAvg: 4.8,
              reviewCount: 212,
              viewCount: 18204,
              featuredPosition: 1,
              version: 3,
              publishedAt: '2026-10-20T08:00:00Z',
            },
          ],
          totalElements: 12,
          totalPages: 2,
          page: Number(page),
          size: 10,
        });
      }),
    );

    renderWithAuth(routes, '/admin');

    expect(await screen.findByRole('heading', { name: 'Công thức đã xuất bản' })).toBeInTheDocument();
    expect(await screen.findByText('Đầu bếp An')).toBeInTheDocument();
    const popularTable = screen.getByRole('heading', { name: 'Công thức phổ biến nhất' }).closest('section')!;
    expect(within(popularTable).getByRole('button', { name: 'Xóa công thức' })).toBeInTheDocument();

    const searchInput = screen.getByRole('searchbox', { name: /tìm công thức đã xuất bản/i });
    await user.type(searchInput, 'Phở');
    await waitFor(() => expect(publishedQueries.some((c) => c.q === 'Phở')).toBe(true));

    await user.click(screen.getByRole('button', { name: 'Trang sau' }));
    await waitFor(() => expect(publishedQueries.some((c) => c.page === '1')).toBe(true));
    expect(await screen.findByText('Phở gà Hà Nội')).toBeInTheDocument();
  });

  it('archives a published recipe with reason <= 500 chars, refreshes KPI & tables, handles 409 conflict, and keeps tables scrollable at 360px', async () => {
    const user = userEvent.setup();
    let dashboardCalls = 0;
    let publishedCalls = 0;
    let archiveAttempts = 0;
    const archiveBodies: unknown[] = [];

    const publishedItem = {
      recipeId: 101,
      title: 'Bún bò Huế',
      authorId: 50,
      authorDisplayName: 'Đầu bếp An',
      cuisineName: 'Việt Nam',
      categoryName: 'Món nước',
      ratingAvg: 4.8,
      reviewCount: 212,
      viewCount: 18204,
      featuredPosition: null,
      version: 4,
      publishedAt: '2026-10-20T08:00:00Z',
    };

    server.use(
      signedInHandler({ id: 2, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => {
        dashboardCalls += 1;
        return HttpResponse.json({
          ...dashboardPayload,
          publishedRecipes: archiveAttempts >= 2 ? 1283 : 1284,
          popularRecipes: archiveAttempts >= 2 ? [] : dashboardPayload.popularRecipes,
        });
      }),
      http.get('/api/v1/admin/moderation/recipes/published', () => {
        publishedCalls += 1;
        return HttpResponse.json({
          items: archiveAttempts >= 2 ? [] : [publishedItem],
          totalElements: archiveAttempts >= 2 ? 0 : 1,
          totalPages: archiveAttempts >= 2 ? 0 : 1,
          page: 0,
          size: 10,
        });
      }),
      http.post('/api/v1/admin/moderation/recipes/:id/archive', async ({ request }) => {
        archiveAttempts += 1;
        archiveBodies.push(await request.json());
        if (archiveAttempts === 1) {
          return HttpResponse.json(
            {
              type: 'https://wikicook.com/errors/concurrent-moderation-conflict',
              title: 'Conflict',
              status: 409,
              detail: 'Nội dung này đã được xử lý bởi Moderator khác.',
              code: 'MODERATION_CONFLICT',
            },
            { status: 409 },
          );
        }
        return HttpResponse.json({
          recipeId: 101,
          newStatus: 'ARCHIVED',
          newVersion: 5,
          decidedAt: '2027-01-02T14:10:00Z',
        });
      }),
    );

    renderWithAuth(routes, '/admin');

    expect(await screen.findByRole('heading', { name: 'Công thức đã xuất bản' })).toBeInTheDocument();
    expect(await screen.findByText('Đầu bếp An')).toBeInTheDocument();

    // Responsive 360px check: every table is wrapped in overflowX: 'auto'
    const tables = screen.getAllByRole('table');
    expect(tables).toHaveLength(2);
    for (const table of tables) {
      const scrollWrapper = table.closest('.admin-table-scroll') as HTMLElement | null;
      expect(scrollWrapper).not.toBeNull();
      expect(scrollWrapper?.style.overflowX).toBe('auto');
    }

    // Open archive dialog from Popular Recipes table -> first attempt returns 409 and refreshes data
    const popularSection = screen.getByRole('heading', { name: 'Công thức phổ biến nhất' }).closest('section')!;
    await user.click(within(popularSection).getByRole('button', { name: 'Xóa công thức' }));

    const dialog1 = await screen.findByRole('dialog');
    const reasonBox = within(dialog1).getByRole('textbox', { name: /lý do/i });
    expect(reasonBox).toHaveAttribute('maxLength', '500');
    await user.type(reasonBox, 'Vi phạm bản quyền');
    await user.click(within(dialog1).getByRole('button', { name: /xác nhận xóa/i }));

    expect(await screen.findByText(/xử lý bởi Moderator khác/i)).toBeInTheDocument();
    await waitFor(() => {
      expect(dashboardCalls).toBeGreaterThanOrEqual(2);
      expect(publishedCalls).toBeGreaterThanOrEqual(2);
    });

    // Open archive dialog from Published Recipes section -> second attempt returns 200 and refreshes KPI + both tables
    const publishedSection = screen.getByRole('heading', { name: 'Công thức đã xuất bản' }).closest('section')!;
    await user.click(within(publishedSection).getByRole('button', { name: 'Xóa công thức' }));

    const dialog2 = await screen.findByRole('dialog');
    await user.type(within(dialog2).getByRole('textbox', { name: /lý do/i }), 'Gỡ theo yêu cầu quản trị');
    await user.click(within(dialog2).getByRole('button', { name: /xác nhận xóa/i }));

    expect(await screen.findByText(/đã lưu trữ|đã xóa công thức/i)).toBeInTheDocument();
    await waitFor(() => {
      expect(dashboardCalls).toBeGreaterThanOrEqual(3);
      expect(publishedCalls).toBeGreaterThanOrEqual(3);
    });
    expect(archiveBodies).toEqual([
      { expectedVersion: 4, reason: 'Vi phạm bản quyền' },
      { expectedVersion: 4, reason: 'Gỡ theo yêu cầu quản trị' },
    ]);
  });
});
