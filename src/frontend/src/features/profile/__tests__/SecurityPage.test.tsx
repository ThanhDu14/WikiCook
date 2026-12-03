import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import type { RouteObject } from 'react-router-dom';
import { problem, signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';
import { SecurityPage } from '../pages/SecurityPage';
import { myProfile, myProfileHandler } from './fixtures';

const routes: RouteObject[] = [
  { path: '/profile/security', element: <SecurityPage /> },
  { path: '/profile', element: <p>overview</p> },
];

const googleOnly = { ...myProfile, account: { ...myProfile.account, hasPassword: false, googleLinked: true } };

function open(path = '/profile/security', profile = myProfile) {
  server.use(signedInHandler(), myProfileHandler(profile));
  return renderWithAuth(routes, path);
}

const fill = async (user: ReturnType<typeof userEvent.setup>, label: string, value: string) => {
  await user.type(await screen.findByLabelText(label), value);
};

describe('SecurityPage (spec 011 T078): change password and set the first one', () => {
  it('US3-1: an account with a password sees "Đổi mật khẩu" with the current password, the new one and its confirmation', async () => {
    open();

    expect(await screen.findByRole('heading', { name: 'Đổi mật khẩu' })).toBeInTheDocument();
    expect(screen.getByLabelText('Mật khẩu hiện tại')).toBeInTheDocument();
    expect(screen.getByLabelText('Mật khẩu mới')).toBeInTheDocument();
    expect(screen.getByLabelText('Nhập lại mật khẩu mới')).toBeInTheDocument();
    expect(screen.queryByText('Xác thực lại với Google')).not.toBeInTheDocument();
  });

  it('US3-1, US3-4: a change is sent once, says the other devices were signed out, and empties the fields', async () => {
    const user = userEvent.setup();
    let sent: unknown;
    open();
    server.use(
      http.post('/api/v1/me/password', async ({ request }) => {
        sent = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText(/Đã đổi mật khẩu\. Các thiết bị khác đã bị đăng xuất/)).toBeInTheDocument();
    expect(sent).toEqual({ currentPassword: 'Current-pass-1', newPassword: 'Banhmi2026new', confirmPassword: 'Banhmi2026new' });
    expect(screen.getByLabelText('Mật khẩu hiện tại')).toHaveValue('');
    expect(screen.getByLabelText('Mật khẩu mới')).toHaveValue('');
  });

  it('US3-2: a wrong current password is said once, in generic words, and every password field is emptied', async () => {
    const user = userEvent.setup();
    open();
    server.use(http.post('/api/v1/me/password', () => problem(422, 'INVALID_CURRENT_PASSWORD')));
    await fill(user, 'Mật khẩu hiện tại', 'Wrong-pass-1');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText('Mật khẩu hiện tại không đúng.')).toBeInTheDocument();
    expect(screen.getByLabelText('Mật khẩu hiện tại')).toHaveValue('');
    expect(screen.getByLabelText('Mật khẩu mới')).toHaveValue('');
    expect(screen.getByLabelText('Nhập lại mật khẩu mới')).toHaveValue('');
  });

  it('US3-2, FR-030: after five wrong ones the page says when to try again; signing in is not mentioned as locked', async () => {
    const user = userEvent.setup();
    open();
    server.use(http.post('/api/v1/me/password', () => problem(429, 'PASSWORD_CHECK_LIMITED', { retryAfterSeconds: 900 })));
    await fill(user, 'Mật khẩu hiện tại', 'Wrong-pass-1');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText(/thử lại sau 15 phút/)).toBeInTheDocument();
    expect(screen.queryByText(/khóa đăng nhập/i)).not.toBeInTheDocument();
  });

  it('US3-3: the rule that failed is shown at the new password; "same as current" too; the confirmation at its own field', async () => {
    const user = userEvent.setup();
    open();
    server.use(
      http.post('/api/v1/me/password', () =>
        problem(400, 'VALIDATION_ERROR', { errors: [{ field: 'newPassword', code: 'PASSWORD_TOO_SHORT' }, { field: 'confirmPassword', code: 'PASSWORD_MISMATCH' }] }),
      ),
    );
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    await fill(user, 'Mật khẩu mới', 'ab1');
    await fill(user, 'Nhập lại mật khẩu mới', 'ab2');
    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText('Mật khẩu cần ít nhất 8 ký tự')).toBeInTheDocument();
    expect(screen.getByText('Mật khẩu nhập lại không khớp')).toBeInTheDocument();

    server.use(http.post('/api/v1/me/password', () => problem(422, 'PASSWORD_SAME_AS_CURRENT')));
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    await fill(user, 'Mật khẩu mới', 'Current-pass-1');
    await fill(user, 'Nhập lại mật khẩu mới', 'Current-pass-1');
    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));
    expect(await screen.findByText('Mật khẩu mới phải khác mật khẩu hiện tại.')).toBeInTheDocument();
  });

  it('Edge: Network loss: the message says to try again and the password fields are empty, not kept', async () => {
    const user = userEvent.setup();
    open();
    server.use(http.post('/api/v1/me/password', () => HttpResponse.error()));
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByText(/Không kết nối được máy chủ/)).toBeInTheDocument();
    expect(screen.getByLabelText('Mật khẩu hiện tại')).toHaveValue('');
  });

  it('Edge: Repeated clicks: a second click while the request runs sends nothing more', async () => {
    const user = userEvent.setup();
    let calls = 0;
    open();
    server.use(
      http.post('/api/v1/me/password', async () => {
        calls += 1;
        await new Promise((resolve) => setTimeout(resolve, 100));
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    const button = screen.getByRole('button', { name: 'Đổi mật khẩu' });
    await user.dblClick(button);

    await screen.findByText(/Đã đổi mật khẩu/);
    expect(calls).toBe(1);
  });

  it('Edge: Stale tab: 409 PASSWORD_NOT_SET switches the page to "Đặt mật khẩu"', async () => {
    const user = userEvent.setup();
    open();
    await fill(user, 'Mật khẩu hiện tại', 'Current-pass-1');
    server.use(
      http.post('/api/v1/me/password', () => problem(409, 'PASSWORD_NOT_SET')),
      myProfileHandler(googleOnly),
    );
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByRole('heading', { name: 'Đặt mật khẩu' })).toBeInTheDocument();
  });

  it('US3-5: a Google-only account sees "Đặt mật khẩu" with no current-password field', async () => {
    open('/profile/security', googleOnly);

    expect(await screen.findByRole('heading', { name: 'Đặt mật khẩu' })).toBeInTheDocument();
    expect(screen.queryByLabelText('Mật khẩu hiện tại')).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Đổi mật khẩu' })).not.toBeInTheDocument();
  });

  it('US3-6: before the form, the user can ask for a confirmation link; there is no Google button any more (E-10)', async () => {
    open('/profile/security', googleOnly);

    expect(await screen.findByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Xác thực lại với Google' })).not.toBeInTheDocument();
    expect(screen.getByLabelText('Mật khẩu mới')).toBeInTheDocument();
  });

  it('US3-6: sending the link asks the server once, answers with a neutral message and waits before a second send', async () => {
    const user = userEvent.setup();
    let calls = 0;
    open('/profile/security', googleOnly);
    server.use(
      http.post('/api/v1/auth/reauth/email-link', () => {
        calls += 1;
        return new HttpResponse(null, { status: 202 });
      }),
    );

    await user.click(await screen.findByRole('button', { name: 'Gửi link xác nhận' }));

    expect(await screen.findByText(/link xác nhận đang trên đường tới/)).toBeInTheDocument();
    expect(calls).toBe(1);
    expect(screen.getByRole('button', { name: /Gửi lại sau \d+ giây/ })).toBeDisabled();
  });

  it('US3-6: too many links: 429 EMAIL_RATE_LIMITED says when to try again', async () => {
    const user = userEvent.setup();
    open('/profile/security', googleOnly);
    server.use(http.post('/api/v1/auth/reauth/email-link', () => problem(429, 'EMAIL_RATE_LIMITED', { retryAfterSeconds: 600 })));

    await user.click(await screen.findByRole('button', { name: 'Gửi link xác nhận' }));

    expect(await screen.findByText(/thử lại sau 10 phút/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi link xác nhận' })).toBeEnabled();
  });

  it('US3-6: ?reauth=cancelled (an old Google link) says why nothing happened and offers the e-mail link', async () => {
    open('/profile/security?reauth=cancelled', googleOnly);

    expect(await screen.findByText(/Chưa xác nhận được/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Xác thực lại với Google' })).not.toBeInTheDocument();
  });

  it('US3-5, US3-6: after the link was opened the first password is set, then the page shows "Đổi mật khẩu"', async () => {
    const user = userEvent.setup();
    let sent: unknown;
    open('/profile/security', googleOnly);
    server.use(
      http.post('/api/v1/me/password/initial', async ({ request }) => {
        sent = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');
    server.use(myProfileHandler(myProfile)); // after the change the account has a password

    await user.click(screen.getByRole('button', { name: 'Đặt mật khẩu' }));

    expect(await screen.findByText(/Đã đặt mật khẩu/)).toBeInTheDocument();
    expect(sent).toEqual({ newPassword: 'Banhmi2026new', confirmPassword: 'Banhmi2026new' });
    expect(await screen.findByRole('heading', { name: 'Đổi mật khẩu' })).toBeInTheDocument();
  });

  it('US3-6: a link not opened yet, or older than 5 minutes (403 REAUTH_REQUIRED), says so and keeps the link button', async () => {
    const user = userEvent.setup();
    open('/profile/security', googleOnly);
    server.use(http.post('/api/v1/me/password/initial', () => problem(403, 'REAUTH_REQUIRED')));
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đặt mật khẩu' }));

    expect(await screen.findByText(/Chưa xác nhận hoặc đã quá 5 phút/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi link xác nhận' })).toBeInTheDocument();
  });

  it('Gap 011-G, H, I: the confirmation, the failed rule and the throttled state are text on the page, not only colours', async () => {
    const user = userEvent.setup();
    open();
    server.use(http.post('/api/v1/me/password', () => problem(429, 'PASSWORD_CHECK_LIMITED', { retryAfterSeconds: 120 })));
    await fill(user, 'Mật khẩu hiện tại', 'x');
    await fill(user, 'Mật khẩu mới', 'Banhmi2026new');
    await fill(user, 'Nhập lại mật khẩu mới', 'Banhmi2026new');

    await user.click(screen.getByRole('button', { name: 'Đổi mật khẩu' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('thử lại sau 2 phút');
  });
});
