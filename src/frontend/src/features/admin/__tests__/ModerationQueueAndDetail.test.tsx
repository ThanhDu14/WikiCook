import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { routes } from '@/app/routes';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';

const dashboardMetrics = {
  publishedRecipes: 120,
  publishedRecipesThisWeek: 5,
  pendingRecipes: 3,
  oldestPendingSubmittedAt: '2026-10-25T10:00:00Z',
  totalUsers: 500,
  newUsersThisWeek: 12,
  openReports: 2,
  activeUsers7d: 88,
  totalReviewsAndCooksnaps: 300,
  platformAverageRating: 4.5,
  proposedIngredients: 1,
  popularRecipes: [],
};

describe('ModerationQueuePage (AD02)', () => {
  it('renders FIFO queue with resubmitted & ownSubmission badges, locks self checkbox, and bulk approves', async () => {
    const user = userEvent.setup();
    let bulkPayload: unknown = null;

    server.use(
      signedInHandler({ id: 99, role: 'MODERATOR', displayName: 'Đức Duy' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardMetrics)),
      http.get('/api/v1/admin/moderation/recipes', () =>
        HttpResponse.json({
          items: [
            {
              id: 105,
              title: 'Bò kho bánh mì',
              authorId: 12,
              authorDisplayName: 'Thanh Du',
              cuisineName: 'Việt Nam',
              categoryName: 'Món chính',
              coverImageUrl: null,
              submittedAt: '2026-10-25T08:00:00Z',
              version: 3,
              pendingRevisionId: null,
              pendingRevisionVersion: null,
              resubmitted: true,
              ownSubmission: false,
            },
            {
              id: 106,
              title: 'Ramen tonkotsu',
              authorId: 99,
              authorDisplayName: 'Đức Duy',
              cuisineName: 'Nhật',
              categoryName: 'Mì',
              coverImageUrl: null,
              submittedAt: '2026-10-26T08:00:00Z',
              version: 0,
              pendingRevisionId: null,
              pendingRevisionVersion: null,
              resubmitted: false,
              ownSubmission: true,
            },
          ],
          totalElements: 2,
          totalPages: 1,
          page: 0,
          size: 20,
        }),
      ),
      http.post('/api/v1/admin/moderation/recipes/bulk', async ({ request }) => {
        bulkPayload = await request.json();
        return HttpResponse.json({
          processedCount: 1,
          results: [{ recipeId: 105, newStatus: 'PUBLISHED', newVersion: 4, decidedAt: '2026-10-27T09:00:00Z' }],
        });
      }),
    );

    renderWithAuth(routes, '/admin/moderation');

    expect(await screen.findByText('Bò kho bánh mì')).toBeInTheDocument();
    expect(screen.getByText('gửi lại')).toBeInTheDocument();
    expect(screen.getByText('của bạn · không tự duyệt')).toBeInTheDocument();

    const ownCheckbox = screen.getByRole('checkbox', { name: 'Chọn Ramen tonkotsu' });
    expect(ownCheckbox).toBeDisabled();

    const targetCheckbox = screen.getByRole('checkbox', { name: 'Chọn Bò kho bánh mì' });
    await user.click(targetCheckbox);
    expect(screen.getByText('Đã chọn 1')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Duyệt hàng loạt' }));
    const dialog = await screen.findByRole('dialog');
    await user.click(within(dialog).getByRole('button', { name: 'Xác nhận' }));

    await waitFor(() => expect(bulkPayload).toEqual({ items: [{ recipeId: 105, expectedVersion: 3 }], action: 'APPROVE' }));
  });

  it('shows exact Edge Case 10 empty state when queue is empty', async () => {
    server.use(
      signedInHandler({ role: 'MODERATOR' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json({ ...dashboardMetrics, pendingRecipes: 0 })),
      http.get('/api/v1/admin/moderation/recipes', () =>
        HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 }),
      ),
    );

    renderWithAuth(routes, '/admin/moderation');

    expect(await screen.findByText('Không có công thức nào chờ duyệt. Tốt lắm! 🎉')).toBeInTheDocument();
  });

  it('renders ModerationDetailPage with diff pane, validates revision note length, and handles 409 conflict', async () => {
    const user = userEvent.setup();
    let detailCalls = 0;
    let rejectPayload: unknown = null;

    const detailDto = {
      id: 105,
      title: 'Bò kho bánh mì',
      description: 'Món bò kho thơm sả gừng đậm đà.',
      authorId: 12,
      authorDisplayName: 'Thanh Du',
      cuisineName: 'Việt Nam',
      categoryName: 'Món chính',
      difficulty: 'MEDIUM',
      prepTimeMinutes: 20,
      cookTimeMinutes: 70,
      servings: 4,
      videoUrl: null,
      coverImageUrl: null,
      ingredients: [
        {
          ingredientId: 1,
          ingredientName: 'Bắp bò',
          ingredientStatus: 'APPROVED',
          groupName: null,
          quantityText: '1',
          unitName: 'kg',
          note: null,
          optional: false,
        },
      ],
      steps: [{ position: 1, title: 'Ướp thịt', content: 'Ướp bò với ngũ vị hương 30 phút.', timerSeconds: null, imageUrls: [] }],
      tags: ['Món Tết'],
      version: 2,
      submittedAt: '2026-10-25T08:00:00Z',
      submissionCount: 2,
      previousModeratorMessage: 'Vui lòng thêm ảnh cho bước 3 và ghi rõ đơn vị nguyên liệu.',
      pendingRevisionId: null,
      pendingRevisionVersion: null,
      revisionDiffs: [
        { changeType: 'ADD', summary: 'Ảnh cho bước 3' },
        { changeType: 'MODIFY', summary: '“1 ký bắp bò” → “1 kg bắp bò”' },
      ],
      ownSubmission: false,
    };

    server.use(
      signedInHandler({ id: 99, role: 'MODERATOR', displayName: 'Đức Duy' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(dashboardMetrics)),
      http.get('/api/v1/admin/moderation/recipes/105', () => {
        detailCalls += 1;
        return HttpResponse.json(detailDto);
      }),
      http.post('/api/v1/admin/moderation/recipes/105/approve', () =>
        HttpResponse.json(
          {
            type: 'https://wikicook.com/errors/concurrent-moderation-conflict',
            title: 'Conflict',
            status: 409,
            code: 'MODERATION_CONFLICT',
            detail: 'Nội dung này đã được xử lý bởi Moderator khác. Vui lòng làm mới danh sách.',
          },
          { status: 409, headers: { 'Content-Type': 'application/problem+json' } },
        ),
      ),
      http.post('/api/v1/admin/moderation/recipes/105/reject', async ({ request }) => {
        rejectPayload = await request.json();
        return HttpResponse.json({
          recipeId: 105,
          newStatus: 'REJECTED',
          newVersion: 3,
          decidedAt: '2026-10-27T09:15:00Z',
        });
      }),
      http.get('/api/v1/admin/moderation/recipes', () =>
        HttpResponse.json({ items: [], totalElements: 0, totalPages: 0, page: 0, size: 20 }),
      ),
    );

    renderWithAuth(routes, '/admin/moderation/105');

    expect(await screen.findByRole('heading', { level: 1, name: 'Bò kho bánh mì' })).toBeInTheDocument();
    expect(screen.getByText('Ảnh cho bước 3')).toBeInTheDocument();
    expect(screen.getByText('Ghi chú lần trước')).toBeInTheDocument();

    // Test Request Revision < 10 chars client validation + counter
    await user.click(screen.getByRole('button', { name: 'Yêu cầu chỉnh sửa' }));
    const revDialog = await screen.findByRole('dialog');
    await user.type(within(revDialog).getByLabelText('Nội dung yêu cầu chỉnh sửa'), 'Quá ngắn');
    expect(within(revDialog).getByText('8/1000')).toBeInTheDocument();
    await user.click(within(revDialog).getByRole('button', { name: 'Gửi yêu cầu chỉnh sửa' }));
    expect(await within(revDialog).findByText('Ghi chú yêu cầu chỉnh sửa phải có ít nhất 10 ký tự.')).toBeInTheDocument();
    await user.click(within(revDialog).getByRole('button', { name: 'Hủy' }));

    // Test 409 MODERATION_CONFLICT banner & automatic detail reload
    await user.click(screen.getByRole('button', { name: 'Duyệt và đăng' }));
    expect(await screen.findByText(/Xung đột kiểm duyệt \(409\)/)).toBeInTheDocument();
    expect(detailCalls).toBe(2);

    // Test Reject dialog submission
    await user.click(screen.getByRole('button', { name: 'Từ chối' }));
    const rejectDialog = await screen.findByRole('dialog');
    await user.selectOptions(within(rejectDialog).getByLabelText('Lý do'), 'COPYRIGHT');
    await user.type(within(rejectDialog).getByLabelText('Ghi chú cho tác giả'), 'Ảnh lấy lại từ blog khác');
    await user.click(within(rejectDialog).getByRole('button', { name: 'Từ chối' }));

    await waitFor(() =>
      expect(rejectPayload).toEqual({
        expectedVersion: 2,
        revisionId: null,
        expectedRevisionVersion: null,
        reasonCategory: 'COPYRIGHT',
        notes: 'Ảnh lấy lại từ blog khác',
      }),
    );
  });
});
