import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import type { RouteObject } from 'react-router-dom';
import { problem, signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { getAccessToken } from '@/shared/api/session';
import { server } from '@/test/server';
import { leaveTo } from '../lib/leave';
import { DeleteAccountPage } from '../pages/DeleteAccountPage';
import { myProfile, myProfileHandler } from './fixtures';

vi.mock('../lib/leave', () => ({ leaveTo: vi.fn() }));

const routes: RouteObject[] = [{ path: '/profile/delete', element: <DeleteAccountPage /> }];
const googleOnly = { ...myProfile, account: { ...myProfile.account, hasPassword: false, googleLinked: true } };

function open(path = '/profile/delete', profile = myProfile) {
  server.use(signedInHandler(), myProfileHandler(profile));
  return renderWithAuth(routes, path);
}

const deleteButton = () => screen.findByRole('button', { name: 'Xóa tài khoản vĩnh viễn' });

async function confirmWith(user: ReturnType<typeof userEvent.setup>, word: string, password?: string) {
  if (password !== undefined) await user.type(await screen.findByLabelText('Mật khẩu của bạn'), password);
  await user.type(await screen.findByLabelText(/Gõ DELETE/), word);
}

describe('DeleteAccountPage (spec 011 T094): delete my account', () => {
  beforeEach(() => {
    vi.mocked(leaveTo).mockClear();
  });

  it('US4-1: lists what is deleted and what stays anonymous (published and archived recipes, reviews and ratings)', async () => {
    open();

    const deleted = await screen.findByRole('region', { name: 'Sẽ bị xóa' });
    expect(within(deleted).getByText(/Hồ sơ ăn uống/)).toBeInTheDocument();
    expect(within(deleted).getByText(/Kế hoạch bữa ăn/)).toBeInTheDocument();
    expect(within(deleted).getByText(/Danh sách mua sắm/)).toBeInTheDocument();
    expect(within(deleted).getByText(/Bộ sưu tập/)).toBeInTheDocument();
    expect(within(deleted).getByText(/Ảnh nấu thử/)).toBeInTheDocument();
    const kept = screen.getByRole('region', { name: 'Được giữ lại, ẩn danh' });
    expect(within(kept).getByText(/Công thức đã đăng và đã lưu trữ/)).toBeInTheDocument();
    expect(within(kept).getByText(/Đánh giá và điểm/)).toBeInTheDocument();
    expect(within(kept).getAllByText(/Người dùng đã xóa/).length).toBeGreaterThan(0);
  });

  it('US4-1, Gap 011-J: the button stays disabled until DELETE is typed exactly; delete in lower case is not enough', async () => {
    const user = userEvent.setup();
    open();
    const button = await deleteButton();
    const word = await screen.findByLabelText(/Gõ DELETE/);

    expect(button).toBeDisabled();
    await user.type(word, 'delete');
    expect(button).toBeDisabled();
    await user.clear(word);
    await user.type(word, 'DELETE');
    expect(button).toBeEnabled();
    await user.type(word, ' ');
    expect(button).toBeDisabled();
  });

  it('US4-3: re-authenticates with the password, then deletes, then clears the token and leaves for /goodbye', async () => {
    const user = userEvent.setup();
    const order: string[] = [];
    let deletion: unknown;
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', async ({ request }) => {
        order.push(`reauth:${((await request.json()) as { password: string }).password}`);
        return new HttpResponse(null, { status: 204 });
      }),
      http.post('/api/v1/me/deletion', async ({ request }) => {
        order.push('deletion');
        deletion = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await confirmWith(user, 'DELETE', 'Current-pass-1');

    await user.click(await deleteButton());

    await waitFor(() => expect(leaveTo).toHaveBeenCalledWith('/goodbye'));
    expect(order).toEqual(['reauth:Current-pass-1', 'deletion']);
    expect(deletion).toEqual({ confirmation: 'DELETE' });
    expect(getAccessToken()).toBeNull();
  });

  it('US4-2: a wrong password deletes nothing, says so once, and empties the password field', async () => {
    const user = userEvent.setup();
    let deletions = 0;
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => problem(401, 'INVALID_CREDENTIALS')),
      http.post('/api/v1/me/deletion', () => {
        deletions += 1;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await confirmWith(user, 'DELETE', 'Wrong-pass-1');

    await user.click(await deleteButton());

    expect(await screen.findByText('Mật khẩu không đúng. Chưa có gì bị xóa.')).toBeInTheDocument();
    expect(deletions).toBe(0);
    expect(screen.getByLabelText('Mật khẩu của bạn')).toHaveValue('');
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('US4-13, FR-030: after five wrong passwords the page says when to try again and deletes nothing', async () => {
    const user = userEvent.setup();
    let deletions = 0;
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => problem(429, 'PASSWORD_CHECK_LIMITED', { retryAfterSeconds: 900 })),
      http.post('/api/v1/me/deletion', () => {
        deletions += 1;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await confirmWith(user, 'DELETE', 'Wrong-pass-1');

    await user.click(await deleteButton());

    expect(await screen.findByText(/thử lại sau 15 phút/)).toBeInTheDocument();
    expect(deletions).toBe(0);
  });

  it('US4-8, Gap 011-K: the last Administrator is told to appoint another one first; nothing changes', async () => {
    const user = userEvent.setup();
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => new HttpResponse(null, { status: 204 })),
      http.post('/api/v1/me/deletion', () => problem(409, 'LAST_ADMINISTRATOR')),
    );
    await confirmWith(user, 'DELETE', 'Current-pass-1');

    await user.click(await deleteButton());

    expect(await screen.findByText(/chỉ định một Quản trị viên khác/)).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('US4-10, Gap 011-L: a suspended account is told the date the suspension ends', async () => {
    const user = userEvent.setup();
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => new HttpResponse(null, { status: 204 })),
      http.post('/api/v1/me/deletion', () => problem(403, 'ACCOUNT_SUSPENDED', { endsAt: '2026-12-20T00:00:00Z', reason: 'Spam' })),
    );
    await confirmWith(user, 'DELETE', 'Current-pass-1');

    await user.click(await deleteButton());

    expect(await screen.findByText(/20\/12\/2026/)).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('Edge: Repeated clicks: a double click sends one deletion', async () => {
    const user = userEvent.setup();
    let deletions = 0;
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => new HttpResponse(null, { status: 204 })),
      http.post('/api/v1/me/deletion', async () => {
        deletions += 1;
        await new Promise((resolve) => setTimeout(resolve, 100));
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await confirmWith(user, 'DELETE', 'Current-pass-1');

    await user.dblClick(await deleteButton());

    await waitFor(() => expect(leaveTo).toHaveBeenCalled());
    expect(deletions).toBe(1);
  });

  it('Gap 011-M: a server error keeps the page and says nothing was deleted', async () => {
    const user = userEvent.setup();
    open();
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => new HttpResponse(null, { status: 204 })),
      http.post('/api/v1/me/deletion', () => problem(500, 'INTERNAL_ERROR')),
    );
    await confirmWith(user, 'DELETE', 'Current-pass-1');

    await user.click(await deleteButton());

    expect(await screen.findByText(/Chưa có gì bị xóa/)).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('US4-1: a Google-only account has no password field and no Google button: it asks for a confirmation link (E-10)', async () => {
    open('/profile/delete', googleOnly);

    expect(await screen.findByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Xác thực lại với Google' })).not.toBeInTheDocument();
    expect(screen.queryByLabelText('Mật khẩu của bạn')).not.toBeInTheDocument();
  });

  it('US4-1: sending the link answers with a neutral message', async () => {
    const user = userEvent.setup();
    open('/profile/delete', googleOnly);
    server.use(http.post('/api/v1/auth/reauth/email-link', () => new HttpResponse(null, { status: 202 })));

    await user.click(await screen.findByRole('button', { name: 'Gửi link xác nhận' }));

    expect(await screen.findByText(/link xác nhận đang trên đường tới/)).toBeInTheDocument();
  });

  it('US4-2: ?reauth=cancelled (an old Google link): the page says so and nothing is deleted', async () => {
    open('/profile/delete?reauth=cancelled', googleOnly);

    expect(await screen.findByText(/Chưa xác nhận được/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('US4-3: after the link was opened the Google-only account deletes with the word alone, no password call', async () => {
    const user = userEvent.setup();
    let reauthCalls = 0;
    open('/profile/delete', googleOnly);
    server.use(
      http.post('/api/v1/auth/reauthenticate', () => {
        reauthCalls += 1;
        return new HttpResponse(null, { status: 204 });
      }),
      http.post('/api/v1/me/deletion', () => new HttpResponse(null, { status: 204 })),
    );
    await confirmWith(user, 'DELETE');

    await user.click(await deleteButton());

    await waitFor(() => expect(leaveTo).toHaveBeenCalledWith('/goodbye'));
    expect(reauthCalls).toBe(0);
  });

  it('US4-2: a link not opened yet, or older than 5 minutes (403 REAUTH_REQUIRED): nothing is deleted and the page asks for a link', async () => {
    const user = userEvent.setup();
    open('/profile/delete', googleOnly);
    server.use(http.post('/api/v1/me/deletion', () => problem(403, 'REAUTH_REQUIRED')));
    await confirmWith(user, 'DELETE');

    await user.click(await deleteButton());

    expect(await screen.findByText(/Chưa xác nhận hoặc đã quá 5 phút/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });
});
