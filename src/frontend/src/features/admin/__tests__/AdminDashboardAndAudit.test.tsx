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
});
