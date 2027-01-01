import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { server } from '@/test/server';
import { ReauthConfirmPage } from '../pages/ReauthConfirmPage';
import { problem, signedInHandler } from './handlers';
import { renderWithAuth } from './helpers';

function renderPage(hash = '#token=abc123') {
  window.history.replaceState(null, '', `/reauth/confirm${hash}`);
  const router = createMemoryRouter([{ path: '/reauth/confirm', element: <ReauthConfirmPage /> }], {
    initialEntries: ['/reauth/confirm'],
  });
  render(<RouterProvider router={router} />);
}

function renderWithAuthSession(hash = '#token=abc123') {
  window.history.replaceState(null, '', `/reauth/confirm${hash}`);
  return renderWithAuth(
    [
      { path: '/reauth/confirm', element: <ReauthConfirmPage /> },
      { path: '/admin', element: <p>admin dashboard</p> },
    ],
    '/reauth/confirm',
  );
}

afterEach(() => window.history.replaceState(null, '', '/'));

describe('ReauthConfirmPage (spec 010 T194): the page of the e-mailed re-authentication link', () => {
  it('E-9, E-11: removes the token from the address bar and calls nothing until the user presses "Xác nhận"', async () => {
    let calls = 0;
    server.use(
      http.post('/api/v1/auth/reauth/email-link/confirm', () => {
        calls += 1;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    renderPage();

    expect(await screen.findByRole('button', { name: 'Xác nhận' })).toBeInTheDocument();
    expect(window.location.hash).toBe('');
    expect(calls).toBe(0);
  });

  it('E-4, E-11: pressing "Xác nhận" sends the token once and says to go back to the page that asked', async () => {
    const user = userEvent.setup();
    let body: unknown;
    server.use(
      http.post('/api/v1/auth/reauth/email-link/confirm', async ({ request }) => {
        body = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Xác nhận' }));

    expect(await screen.findByRole('heading', { name: 'Đã xác nhận' })).toBeInTheDocument();
    expect(screen.getByText(/quay lại trang bạn đang dùng/)).toBeInTheDocument();
    expect(body).toEqual({ token: 'abc123' });
    expect(screen.queryByRole('button', { name: 'Xác nhận' })).not.toBeInTheDocument();
  });

  it('E-6: a used, expired or wrong link (410 TOKEN_INVALID) gets one generic message', async () => {
    const user = userEvent.setup();
    server.use(http.post('/api/v1/auth/reauth/email-link/confirm', () => problem(410, 'TOKEN_INVALID')));
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Xác nhận' }));

    expect(await screen.findByRole('heading', { name: 'Link không dùng được' })).toBeInTheDocument();
  });

  it('E-11: an address without a token says the link is broken and offers no button', async () => {
    renderPage('');

    expect(await screen.findByRole('heading', { name: 'Link không hợp lệ' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Xác nhận' })).not.toBeInTheDocument();
  });

  it('the page needs no sign-in: it is reachable from another browser', async () => {
    const user = userEvent.setup();
    server.use(http.post('/api/v1/auth/reauth/email-link/confirm', () => new HttpResponse(null, { status: 204 })));
    renderPage();

    await user.click(await screen.findByRole('button', { name: 'Xác nhận' }));

    expect(await screen.findByRole('heading', { name: 'Đã xác nhận' })).toBeInTheDocument();
  });

  it('links ADMINISTRATOR back to /admin after confirmation instead of /profile', async () => {
    const user = userEvent.setup();
    server.use(
      signedInHandler({ role: 'ADMINISTRATOR' }),
      http.post('/api/v1/auth/reauth/email-link/confirm', () => new HttpResponse(null, { status: 204 })),
    );
    renderWithAuthSession();

    await user.click(await screen.findByRole('button', { name: 'Xác nhận' }));

    expect(await screen.findByRole('heading', { name: 'Đã xác nhận' })).toBeInTheDocument();
    expect(await screen.findByRole('link', { name: 'Về bảng điều khiển' })).toHaveAttribute('href', '/admin');
    expect(screen.queryByRole('link', { name: 'Về tài khoản của tôi' })).not.toBeInTheDocument();
  });

  it('links ADMINISTRATOR back to /admin when the token is invalid or missing instead of /profile', async () => {
    const user = userEvent.setup();
    server.use(
      signedInHandler({ role: 'ADMINISTRATOR' }),
      http.post('/api/v1/auth/reauth/email-link/confirm', () => problem(410, 'TOKEN_INVALID')),
    );
    const { unmount } = renderWithAuthSession();

    await user.click(await screen.findByRole('button', { name: 'Xác nhận' }));
    expect(await screen.findByRole('heading', { name: 'Link không dùng được' })).toBeInTheDocument();
    expect(await screen.findByRole('link', { name: 'Về bảng điều khiển' })).toHaveAttribute('href', '/admin');
    expect(screen.queryByRole('link', { name: 'Về tài khoản của tôi' })).not.toBeInTheDocument();
    unmount();

    server.use(signedInHandler({ role: 'ADMINISTRATOR' }));
    renderWithAuthSession('');
    expect(await screen.findByRole('heading', { name: 'Link không hợp lệ' })).toBeInTheDocument();
    expect(await screen.findByRole('link', { name: 'Về bảng điều khiển' })).toHaveAttribute('href', '/admin');
  });
});
