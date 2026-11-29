import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { routes } from '@/app/routes';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';

const metrics = {
  publishedRecipes: 120,
  publishedRecipesThisWeek: 4,
  pendingRecipes: 2,
  oldestPendingSubmittedAt: null,
  totalUsers: 200,
  newUsersThisWeek: 5,
  openReports: 2,
  activeUsers7d: 50,
  totalReviewsAndCooksnaps: 90,
  platformAverageRating: 4.5,
  proposedIngredients: 1,
  popularRecipes: [],
};

describe('ReportsQueuePage & ReportDetailPage (AD05 & AD06)', () => {
  it('filters open reports by targetType chips, displays auto-quarantine badge, and renders empty state', async () => {
    const user = userEvent.setup();
    let lastTargetType = '';

    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/reports', ({ request }) => {
        const url = new URL(request.url);
        lastTargetType = url.searchParams.get('targetType') ?? '';
        if (lastTargetType === 'USER') {
          return HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 });
        }
        return HttpResponse.json({
          items: [
            {
              reportId: 311,
              targetType: 'REVIEW',
              targetId: 41,
              targetSnippet: 'Mua hàng giảm giá tại shop ABC…',
              reason: 'SPAM',
              reporterDisplayName: 'Ngọc Hiền',
              createdAt: '2026-10-25T10:00:00Z',
              openReportCount: 10,
              autoQuarantined: true,
            },
          ],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 20,
        });
      }),
    );

    renderWithAuth(routes, '/admin/reports');

    expect(await screen.findByText('Tạm ẩn tự động')).toBeInTheDocument();
    expect(screen.getByText('10 báo cáo')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Người dùng' }));
    expect(await screen.findByText('Không có báo cáo nào cần xử lý.')).toBeInTheDocument();
    expect(lastTargetType).toBe('USER');
  });

  it('shows dismiss visibility-restore note for auto-quarantined content and resolves SUSPEND_USER with 7 days', async () => {
    const user = userEvent.setup();
    let resolvePayload: unknown = null;

    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/reports/311', () =>
        HttpResponse.json({
          reportId: 311,
          targetType: 'REVIEW',
          targetId: 41,
          status: 'OPEN',
          reason: 'SPAM',
          reporterDetails: 'Tài khoản này đăng cùng nội dung ở nhiều công thức.',
          reporterDisplayName: 'Ngọc Hiền',
          createdAt: '2026-10-25T10:00:00Z',
          openReportCount: 10,
          autoQuarantined: true,
          targetContext: {
            authorId: 882,
            authorDisplayName: 'Khách lạ',
            recipeId: 55,
            recipeTitle: 'Canh chua cá lóc',
            rating: 2,
            contentText: 'Mua hàng giảm giá tại shop ABC, inbox nhận mã',
            mediaUrl: null,
            currentVisibility: 'HIDDEN',
          },
          subjectHistory: {
            warningCount: 2,
            suspensionCount: 0,
            openReportCount: 3,
          },
        }),
      ),
      http.post('/api/v1/admin/reports/311/resolve', async ({ request }) => {
        resolvePayload = await request.json();
        return HttpResponse.json({
          reportId: 311,
          targetType: 'REVIEW',
          targetId: 41,
          reportStatus: 'RESOLVED',
          batchResolvedCount: 10,
          handledAt: '2026-10-27T11:00:00Z',
        });
      }),
      http.get('/api/v1/admin/reports', () =>
        HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 }),
      ),
    );

    renderWithAuth(routes, '/admin/reports/311');

    expect(await screen.findByText(/Báo cáo #311 · Đánh giá/)).toBeInTheDocument();
    expect(screen.getByText('2 cảnh cáo · 0 lần đình chỉ · 3 báo cáo đang chờ')).toBeInTheDocument();

    // Selecting DISMISS surfaces auto-restore notice
    await user.click(screen.getByLabelText('Bỏ qua (không vi phạm)'));
    expect(
      screen.getByText('Nội dung đang bị tạm ẩn tự động sẽ được khôi phục hiển thị và tính lại điểm đánh giá.'),
    ).toBeInTheDocument();

    // Switch to SUSPEND_USER with 7 ngày and verify required reason check
    await user.click(screen.getByLabelText('Đình chỉ tài khoản'));
    await user.click(screen.getByRole('button', { name: 'Xác nhận xử lý' }));
    expect(await screen.findByText('Vui lòng nhập lý do khi cảnh cáo hoặc đình chỉ người dùng.')).toBeInTheDocument();

    await user.type(screen.getByLabelText('Ghi chú xử lý / lý do'), 'Spam lặp lại nhiều lần');
    await user.click(screen.getByRole('button', { name: 'Xác nhận xử lý' }));

    await waitFor(() =>
      expect(resolvePayload).toEqual({
        action: 'SUSPEND_USER',
        reason: 'Spam lặp lại nhiều lần',
        suspensionDays: 7,
      }),
    );
  });
});
