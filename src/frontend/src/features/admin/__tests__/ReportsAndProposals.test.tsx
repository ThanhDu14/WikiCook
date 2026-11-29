import { screen, waitFor, within } from '@testing-library/react';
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

  it('triages IngredientProposalsPage (AD11): approve with aisle & allergens, merge into nearestMatch, and reject', async () => {
    const user = userEvent.setup();
    let approvePayload: unknown = null;
    let mergePayload: unknown = null;
    let rejectPayload: unknown = null;

    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/taxonomies/lookups', () =>
        HttpResponse.json({
          allergens: [{ id: 8, code: 'SOY', nameVi: 'Đậu nành' }],
          aisleCategories: [{ id: 2, code: 'PRODUCE', nameVi: 'Rau củ' }],
        }),
      ),
      http.get('/api/v1/admin/ingredient-proposals', () =>
        HttpResponse.json({
          items: [
            {
              id: 501,
              proposedName: 'ngò om',
              nearestMatch: { id: 44, name: 'Ngò om (rau om)', similarity: 0.91 },
              recipes: [{ id: 105, title: 'Bò kho bánh mì', status: 'PENDING' }],
              proposerId: 12,
              proposerDisplayName: 'Thanh Du',
              createdAt: '2026-10-25T10:00:00Z',
            },
          ],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 20,
        }),
      ),
      http.post('/api/v1/admin/ingredient-proposals/501/approve', async ({ request }) => {
        approvePayload = await request.json();
        return HttpResponse.json({
          id: 501,
          taxonomyKind: 'INGREDIENT',
          name: 'Ngò om tươi',
          slug: null,
          subKind: 'PLANT',
          aisleCategoryId: 2,
          aisleCategoryName: 'Rau củ',
          allergens: [{ id: 8, code: 'SOY', nameVi: 'Đậu nành' }],
          publishedRecipeCount: 0,
          totalReferenceCount: 1,
          active: true,
          position: 0,
          updatedAt: '2026-10-27T11:00:00Z',
        });
      }),
      http.post('/api/v1/admin/ingredient-proposals/501/merge', async ({ request }) => {
        mergePayload = await request.json();
        return HttpResponse.json({
          id: 44,
          taxonomyKind: 'INGREDIENT',
          name: 'Ngò om (rau om)',
          slug: null,
          subKind: 'PLANT',
          aisleCategoryId: 2,
          aisleCategoryName: 'Rau củ',
          allergens: [],
          publishedRecipeCount: 3,
          totalReferenceCount: 3,
          active: true,
          position: 0,
          updatedAt: '2026-10-27T11:00:00Z',
        });
      }),
      http.post('/api/v1/admin/ingredient-proposals/501/reject', async ({ request }) => {
        rejectPayload = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );

    renderWithAuth(routes, '/admin/ingredient-proposals');

    expect(await screen.findByText('ngò om')).toBeInTheDocument();
    expect(screen.getByText('Ngò om (rau om) (91%)')).toBeInTheDocument();

    // Approve flow
    await user.click(screen.getByRole('button', { name: 'Duyệt' }));
    const approveDialog = await screen.findByRole('dialog');
    await user.clear(within(approveDialog).getByLabelText('Tên chuẩn hóa'));
    await user.type(within(approveDialog).getByLabelText('Tên chuẩn hóa'), 'Ngò om tươi');
    await user.selectOptions(within(approveDialog).getByLabelText('Quầy siêu thị'), '2');
    await user.click(within(approveDialog).getByLabelText('Đậu nành'));
    await user.click(within(approveDialog).getByRole('button', { name: 'Xác nhận duyệt' }));
    await waitFor(() =>
      expect(approvePayload).toEqual({
        canonicalName: 'Ngò om tươi',
        kind: 'PLANT',
        aisleCategoryId: 2,
        allergenIds: [8],
      }),
    );

    // Merge flow
    await user.click(screen.getByRole('button', { name: 'Gộp vào có sẵn' }));
    const mergeDialog = await screen.findByRole('dialog');
    await user.click(within(mergeDialog).getByRole('button', { name: 'Xác nhận gộp' }));
    await waitFor(() => expect(mergePayload).toEqual({ targetIngredientId: 44 }));

    // Reject flow
    await user.click(screen.getByRole('button', { name: 'Từ chối' }));
    const rejectDialog = await screen.findByRole('dialog');
    await user.type(within(rejectDialog).getByLabelText('Lý do từ chối (tối thiểu 5 ký tự)'), 'Tên chưa rõ ràng');
    await user.click(within(rejectDialog).getByRole('button', { name: 'Xác nhận từ chối' }));
    await waitFor(() => expect(rejectPayload).toEqual({ reason: 'Tên chưa rõ ràng' }));
  });
});
