import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { server } from '@/test/server';
import { CheckEmailPage } from '../pages/CheckEmailPage';
import { problem } from './handlers';

function renderPage(state: unknown) {
  const router = createMemoryRouter(
    [
      { path: '/check-email', element: <CheckEmailPage /> },
      { path: '/register', element: <p>register page</p> },
      { path: '/login', element: <p>login page</p> },
    ],
    { initialEntries: [{ pathname: '/check-email', state }] },
  );
  return render(<RouterProvider router={router} />);
}

describe('CheckEmailPage (spec 010 T087)', () => {
  it('names the address and the 10 minutes, without extra notes (US2-4)', async () => {
    renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });

    expect(await screen.findByRole('heading', { name: 'Kiểm tra hộp thư' })).toBeInTheDocument();
    expect(screen.getByText('thanhdu@gmail.com')).toBeInTheDocument();
    expect(screen.getByText(/Mã có hiệu lực trong 10 phút/)).toBeInTheDocument();
    expect(screen.queryByText(/Chưa xác minh thì chưa đăng được nội dung/)).not.toBeInTheDocument();
    expect(screen.queryByText(/Không thấy email/)).not.toBeInTheDocument();
    expect(screen.queryByText('Đổi địa chỉ email')).not.toBeInTheDocument(); // OQ-010-09
  });

  it('verifies with the code of the e-mail, pasted with a space, and leads to sign-in', async () => {
    const user = userEvent.setup();
    let body: unknown;
    server.use(
      http.post('/api/v1/auth/verification/confirm-code', async ({ request }) => {
        body = await request.json();
        return HttpResponse.json({ status: 'VERIFIED' });
      }),
    );
    renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true, redirect: '/planner' });

    await user.click(await screen.findByLabelText('Mã OTP'));
    await user.paste('012 345');
    await user.click(screen.getByRole('button', { name: 'Xác minh' }));

    expect(await screen.findByText('Email đã được xác minh')).toBeInTheDocument();
    expect(body).toEqual({ email: 'thanhdu@gmail.com', code: '012345' });
    expect(screen.getByRole('link', { name: 'Đăng nhập' })).toHaveAttribute('href', '/login?redirect=%2Fplanner');
  });

  it('does not send an incomplete code, and explains a refused one', async () => {
    const user = userEvent.setup();
    let calls = 0;
    server.use(
      http.post('/api/v1/auth/verification/confirm-code', () => {
        calls += 1;
        return problem(422, 'OTP_INVALID');
      }),
    );
    renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });

    const input = await screen.findByLabelText('Mã OTP');
    await user.type(input, '12a3');
    expect(input).toHaveValue('123');
    await user.click(screen.getByRole('button', { name: 'Xác minh' }));
    expect(screen.getByText('Mã OTP gồm 6 chữ số')).toBeInTheDocument();
    expect(calls).toBe(0);

    await user.type(input, '456');
    await user.click(screen.getByRole('button', { name: 'Xác minh' }));
    expect(await screen.findByText(/Mã không đúng hoặc đã hết hạn/)).toBeInTheDocument();
    expect(calls).toBe(1);
  });

  it('offers "Mở Gmail" only for a Gmail address (W-AU03)', async () => {
    const { unmount } = renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });
    expect(await screen.findByRole('link', { name: 'Mở Gmail' })).toHaveAttribute('href', 'https://mail.google.com');
    unmount();

    renderPage({ email: 'du@truong.edu.vn', verificationEmailSent: true });
    await screen.findByRole('heading', { name: 'Kiểm tra hộp thư' });
    expect(screen.queryByRole('link', { name: 'Mở Gmail' })).not.toBeInTheDocument();
  });

  it('goes to the register page when opened without a registration', async () => {
    renderPage(null);

    expect(await screen.findByText('register page')).toBeInTheDocument();
  });

  it('resends the e-mail and then counts down before it can be sent again', async () => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date('2026-01-01T00:00:00Z'));
    try {
      const user = userEvent.setup();
      let body: unknown;
      server.use(
        http.post('/api/v1/auth/verification/resend', async ({ request }) => {
          body = await request.json();
          return new HttpResponse(null, { status: 202 });
        }),
      );
      renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });

      await user.click(await screen.findByRole('button', { name: 'Gửi lại email' }));

      expect(await screen.findByText('Đã gửi lại email xác minh.')).toBeInTheDocument();
      expect(body).toEqual({ email: 'thanhdu@gmail.com' });
      expect(screen.getByRole('button', { name: 'Gửi lại email' })).toBeDisabled();
      expect(screen.getByText(/Gửi lại được sau 01:00/)).toBeInTheDocument();
    } finally {
      vi.useRealTimers();
    }
  });

  it('when the send limit was hit (verificationEmailSent = false) waits retryAfterSeconds first (FR-017, AF 1.9)', async () => {
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date('2026-01-01T00:00:00Z'));
    try {
      renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: false, retryAfterSeconds: 125 });

      expect(await screen.findByRole('button', { name: 'Gửi lại email' })).toBeDisabled();
      expect(screen.getByText(/Gửi lại được sau 02:05/)).toBeInTheDocument();
      expect(screen.getByText(/chưa gửi được email xác minh/)).toBeInTheDocument();
      expect(screen.queryByLabelText('Mã OTP')).not.toBeInTheDocument(); // no e-mail, no code
    } finally {
      vi.useRealTimers();
    }
  });

  it('on 429 says how many minutes to wait and blocks the button', async () => {
    const user = userEvent.setup();
    server.use(http.post('/api/v1/auth/verification/resend', () => problem(429, 'EMAIL_RATE_LIMITED', { retryAfterSeconds: 600 })));
    renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });

    await user.click(await screen.findByRole('button', { name: 'Gửi lại email' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Thử lại sau 10 phút');
    expect(screen.getByRole('button', { name: 'Gửi lại email' })).toBeDisabled();
  });

  it('the countdown reaches zero and the button works again', async () => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
    try {
      renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: false, retryAfterSeconds: 2 });
      expect(await screen.findByRole('button', { name: 'Gửi lại email' })).toBeDisabled();

      await act(async () => {
        await vi.advanceTimersByTimeAsync(2500);
      });

      expect(screen.getByRole('button', { name: 'Gửi lại email' })).toBeEnabled();
    } finally {
      vi.useRealTimers();
    }
  });

  it('starts the resend countdown at 01:00 even when Date.now advances by 1ms between calls', async () => {
    const user = userEvent.setup();
    let tick = 1_700_000_000_000;
    const nowSpy = vi.spyOn(Date, 'now').mockImplementation(() => {
      tick += 1;
      return tick;
    });
    server.use(http.post('/api/v1/auth/verification/resend', () => new HttpResponse(null, { status: 202 })));

    try {
      renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: true });

      await user.click(await screen.findByRole('button', { name: 'Gửi lại email' }));

      expect(await screen.findByText('Đã gửi lại email xác minh.')).toBeInTheDocument();
      expect(screen.getByText(/Gửi lại được sau 01:00/)).toBeInTheDocument();
      expect(screen.queryByText(/Gửi lại được sau 01:01/)).not.toBeInTheDocument();
    } finally {
      nowSpy.mockRestore();
    }
  });

  it('initializes the retryAfterSeconds countdown from a single timestamp snapshot', async () => {
    let tick = 1_700_000_000_000;
    let drifting = true;
    const nowSpy = vi.spyOn(Date, 'now').mockImplementation(() => {
      if (drifting) tick += 1000;
      return tick;
    });

    try {
      renderPage({ email: 'thanhdu@gmail.com', verificationEmailSent: false, retryAfterSeconds: 125 });
      drifting = false;

      expect(await screen.findByRole('button', { name: 'Gửi lại email' })).toBeDisabled();
      expect(screen.getByText(/Gửi lại được sau 02:05/)).toBeInTheDocument();
    } finally {
      nowSpy.mockRestore();
    }
  });
});
