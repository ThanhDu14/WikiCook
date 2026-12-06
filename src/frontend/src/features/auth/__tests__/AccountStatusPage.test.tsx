import { render, screen } from '@testing-library/react';
import { StrictMode } from 'react';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { AccountStatusPage } from '../pages/AccountStatusPage';
import type { AccountRestriction } from '../types';

function renderPage(state: AccountRestriction | null, strict = false) {
  const router = createMemoryRouter([{ path: '/account-status', element: <AccountStatusPage /> }, { path: '/login', element: <p>login page</p> }], {
    initialEntries: [{ pathname: '/account-status', state }],
  });
  const app = <RouterProvider router={router} />;
  render(strict ? <StrictMode>{app}</StrictMode> : app);
}

afterEach(() => window.history.replaceState(null, '', '/'));

describe('AccountStatusPage (spec 010 T063, W-AU07)', () => {
  it('a lock shows the time to try again, the neutral line and "Đặt lại mật khẩu" (Edge: Brute force)', () => {
    renderPage({ code: 'ACCOUNT_LOCKED', retryAt: '2026-11-15T07:35:00Z' });

    expect(screen.getByRole('heading', { level: 1, name: 'Không thể đăng nhập' })).toBeInTheDocument();
    expect(screen.getByText('Sai mật khẩu 5 lần')).toBeInTheDocument();
    expect(screen.getByRole('alert')).toHaveTextContent(/Đăng nhập tạm khóa đến \d{2}:\d{2}/);
    // neutral: it does not say that the account exists
    expect(screen.getByRole('alert')).toHaveTextContent('Nếu email này đã đăng ký, chúng tôi đã gửi email thông báo.');
    expect(screen.getByRole('link', { name: 'Đặt lại mật khẩu' })).toHaveAttribute('href', '/forgot-password');
  });

  it('a suspension shows the reason and the end date', () => {
    renderPage({ code: 'ACCOUNT_SUSPENDED', reason: 'Đăng nội dung spam', endsAt: '2026-12-01T03:00:00Z' });

    expect(screen.getByText('Bị kiểm duyệt viên đình chỉ')).toBeInTheDocument();
    expect(screen.getByRole('alert')).toHaveTextContent('Tài khoản bị đình chỉ đến 01/12/2026');
    expect(screen.getByRole('alert')).toHaveTextContent('Lý do: Đăng nội dung spam');
    expect(screen.queryByRole('link', { name: 'Đặt lại mật khẩu' })).not.toBeInTheDocument();
  });

  it('a ban shows the reason and no end date', () => {
    renderPage({ code: 'ACCOUNT_BANNED', reason: 'Vi phạm nhiều lần' });

    expect(screen.getByRole('alert')).toHaveTextContent('Tài khoản đã bị cấm');
    expect(screen.getByRole('alert')).toHaveTextContent('Lý do: Vi phạm nhiều lần');
    expect(screen.getByRole('alert')).not.toHaveTextContent('đến');
  });

  it("reads Google's fragment once and removes it from the address bar (FR-013)", () => {
    window.history.replaceState(null, '', '/account-status#code=ACCOUNT_SUSPENDED&reason=Spam&endsAt=2026-12-01T03%3A00%3A00Z');
    renderPage(null);

    expect(screen.getByRole('alert')).toHaveTextContent('Tài khoản bị đình chỉ đến 01/12/2026');
    expect(screen.getByRole('alert')).toHaveTextContent('Lý do: Spam');
    expect(window.location.hash).toBe('');
  });

  it("still shows Google's fragment when React renders twice (StrictMode in the dev server), and removes it", () => {
    window.history.replaceState(null, '', '/account-status#code=ACCOUNT_BANNED&reason=Spam&closureToken=abc');
    renderPage(null, true);

    expect(screen.getByRole('alert')).toHaveTextContent('Tài khoản đã bị cấm');
    expect(screen.queryByText('login page')).not.toBeInTheDocument();
    expect(window.location.hash).toBe('');
  });

  it('FR-037b, 010 R16: a banned account that gave the right password gets a link to close it, the single-use token in the fragment', () => {
    window.history.replaceState(null, '', '/account-status#code=ACCOUNT_BANNED&reason=Spam&closureToken=ab%2Bc');
    renderPage(null);

    expect(screen.getByRole('link', { name: 'Đóng tài khoản' })).toHaveAttribute('href', '/account-closure#token=ab%2Bc');
  });

  it('a ban without a closure token (the password was not given) has no link to close the account', () => {
    window.history.replaceState(null, '', '/account-status#code=ACCOUNT_BANNED&reason=Spam');
    renderPage(null);

    expect(screen.queryByRole('link', { name: 'Đóng tài khoản' })).not.toBeInTheDocument();
  });

  it('goes to /login when there is nothing to explain', () => {
    renderPage(null);

    expect(screen.getByText('login page')).toBeInTheDocument();
  });
});
