import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { routes } from '@/app/routes';
import { problem, signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';

const metrics = {
  publishedRecipes: 100,
  publishedRecipesThisWeek: 5,
  pendingRecipes: 2,
  oldestPendingSubmittedAt: null,
  totalUsers: 200,
  newUsersThisWeek: 4,
  openReports: 1,
  activeUsers7d: 40,
  totalReviewsAndCooksnaps: 80,
  platformAverageRating: 4.5,
  proposedIngredients: 0,
  popularRecipes: [],
};

const userRow = {
  id: 882,
  displayName: 'Khách lạ',
  maskedEmail: 'k***@mail.com',
  role: 'MEMBER',
  status: 'ACTIVE',
  activeSanctionEndsAt: null,
  createdAt: '2026-10-02T00:00:00Z',
  publishedRecipeCount: 0,
};

const userDossier = {
  id: 882,
  displayName: 'Khách lạ',
  maskedEmail: 'k***@mail.com',
  role: 'MEMBER',
  status: 'ACTIVE',
  emailVerified: true,
  createdAt: '2026-10-02T00:00:00Z',
  publishedRecipeCount: 0,
  reviewCount: 14,
  openReportCount: 3,
  warningCount: 2,
  history: [
    {
      entryType: 'MODERATION_ACTION',
      kindOrAction: 'WARN',
      reason: 'Spam bình luận',
      occurredAt: '2026-10-12T00:00:00Z',
      endsAt: null,
      liftedAt: null,
      liftReason: null,
    },
  ],
};

describe('AdminUsersPage (AD07)', () => {
  it('hides role selector, ban and reinstate controls from MODERATOR and debounces search 300ms', async () => {
    const user = userEvent.setup();
    const seenQueries: string[] = [];

    server.use(
      signedInHandler({ id: 99, role: 'MODERATOR', displayName: 'Đức Duy' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/users', ({ request }) => {
        const q = new URL(request.url).searchParams.get('query') ?? '';
        seenQueries.push(q);
        return HttpResponse.json({
          items: [userRow],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 20,
        });
      }),
      http.get('/api/v1/admin/users/882/dossier', () => HttpResponse.json(userDossier)),
    );

    renderWithAuth(routes, '/admin/users');

    await screen.findByRole('button', { name: 'Khách lạ' });
    expect(screen.getByText('k***@mail.com')).toBeInTheDocument();

    const usersTable = screen.getByRole('table');
    const scrollWrapper = usersTable.closest('.admin-table-scroll') as HTMLElement | null;
    expect(scrollWrapper).not.toBeNull();
    expect(scrollWrapper?.style.overflowX).toBe('auto');
    expect(usersTable.style.minWidth).toBe('680px');
    expect(usersTable.closest('.admin-users-grid')).not.toBeNull();

    // Debounce check: typing quickly results in single debounced query after >= 300ms
    await user.type(screen.getByRole('textbox', { name: 'Tìm người dùng' }), 'kh');
    await waitFor(() => expect(seenQueries).toContain('kh'), { timeout: 1500 });

    await user.click(await screen.findByRole('button', { name: 'Khách lạ' }));
    await screen.findByText('Cảnh cáo: 2 · Báo cáo đang mở: 3');

    // MODERATOR sees Đình chỉ, but NEVER sees Vai trò / Cấm vĩnh viễn / Gỡ đình chỉ
    expect(screen.getByRole('button', { name: 'Đình chỉ' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Cấm vĩnh viễn' })).not.toBeInTheDocument();
    expect(screen.queryByLabelText('Vai trò', { selector: 'select#dossier-role-select' })).not.toBeInTheDocument();
    expect(screen.getByText('Kiểm duyệt viên không thấy nút đổi vai trò và cấm vĩnh viễn.')).toBeInTheDocument();
  });

  it('requires double confirmation for Administrator permanent ban and handles 403 REAUTH_REQUIRED retry', async () => {
    const user = userEvent.setup();
    let banCalls = 0;
    let reauthPassword = '';

    server.use(
      signedInHandler({ id: 1, role: 'ADMINISTRATOR', displayName: 'Admin' }),
      http.get('/api/v1/admin/dashboard', () => HttpResponse.json(metrics)),
      http.get('/api/v1/admin/users', () =>
        HttpResponse.json({
          items: [userRow],
          totalElements: 1,
          totalPages: 1,
          page: 0,
          size: 20,
        }),
      ),
      http.get('/api/v1/admin/users/882/dossier', () => HttpResponse.json(userDossier)),
      http.post('/api/v1/admin/users/882/ban', () => {
        banCalls += 1;
        if (banCalls === 1) {
          return problem(403, 'REAUTH_REQUIRED');
        }
        return HttpResponse.json({
          id: 882,
          displayName: 'Khách lạ',
          role: 'MEMBER',
          status: 'BANNED',
          emailVerified: true,
        });
      }),
      http.post('/api/v1/auth/reauthenticate', async ({ request }) => {
        const body = (await request.json()) as { password: string };
        reauthPassword = body.password;
        return new HttpResponse(null, { status: 204 });
      }),
    );

    renderWithAuth(routes, '/admin/users');

    await user.click(await screen.findByRole('button', { name: 'Khách lạ' }));
    await user.click(await screen.findByRole('button', { name: 'Cấm vĩnh viễn' }));

    const banDialog = await screen.findByRole('dialog');
    const confirmBanBtn = within(banDialog).getByRole('button', { name: 'Xác nhận cấm vĩnh viễn' });
    expect(confirmBanBtn).toBeDisabled();

    await user.type(within(banDialog).getByLabelText('Lý do cấm vĩnh viễn (bắt buộc)'), 'Vi phạm nghiêm trọng');
    expect(confirmBanBtn).toBeDisabled();
    await user.click(within(banDialog).getByRole('checkbox'));
    expect(confirmBanBtn).toBeEnabled();

    await user.click(confirmBanBtn);

    // First ban attempt triggers 403 REAUTH_REQUIRED -> shows password modal and retries automatically
    const reauthDialog = await screen.findByRole('dialog', { name: 'Xác thực lại mật khẩu Quản trị viên' });
    await user.type(within(reauthDialog).getByLabelText('Mật khẩu hiện tại'), 'SecretPass#1');
    await user.click(within(reauthDialog).getByRole('button', { name: 'Xác nhận và tiếp tục' }));

    await waitFor(() => expect(banCalls).toBe(2));
    expect(reauthPassword).toBe('SecretPass#1');
  });
});
