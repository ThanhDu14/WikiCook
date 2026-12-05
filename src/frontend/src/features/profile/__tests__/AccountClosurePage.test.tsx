import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider, type RouteObject } from 'react-router-dom';
import { problem } from '@/features/auth/__tests__/handlers';
import { routerFuture } from '@/app/routes';
import { server } from '@/test/server';
import { leaveTo } from '../lib/leave';
import { AccountClosurePage } from '../pages/AccountClosurePage';
import { GoodbyePage } from '../pages/GoodbyePage';

vi.mock('../lib/leave', () => ({ leaveTo: vi.fn() }));

const routes: RouteObject[] = [
  { path: '/account-closure', element: <AccountClosurePage /> },
  { path: '/goodbye', element: <GoodbyePage /> },
  { path: '/login', element: <p>login page</p> },
];

function open(hash = '#token=closure-token-1') {
  window.history.replaceState(null, '', `/account-closure${hash}`);
  const router = createMemoryRouter(routes, { initialEntries: ['/account-closure'], future: routerFuture });
  return render(<RouterProvider router={router} future={{ v7_startTransition: true }} />);
}

const closeButton = () => screen.findByRole('button', { name: 'Đóng tài khoản vĩnh viễn' });

describe('AccountClosurePage (spec 011 T095, US4-11, FR-037b): a banned user closes the account with a closure token', () => {
  beforeEach(() => {
    vi.mocked(leaveTo).mockClear();
  });

  it('reads #token= and removes it from the address at once, so it does not stay in the history or a Referer', async () => {
    open();

    await closeButton();

    expect(window.location.hash).toBe('');
    expect(window.location.pathname).toBe('/account-closure');
  });

  it('US4-11: the token and the word DELETE are sent together, no bearer is needed; then the user leaves for /goodbye', async () => {
    const user = userEvent.setup();
    let sent: unknown;
    let authorization: string | null = 'unset';
    server.use(
      http.post('/api/v1/account-closure', async ({ request }) => {
        sent = await request.json();
        authorization = request.headers.get('Authorization');
        return new HttpResponse(null, { status: 204 });
      }),
    );
    open();
    const button = await closeButton();
    expect(button).toBeDisabled();
    await user.type(screen.getByLabelText(/Gõ DELETE/), 'DELETE');

    await user.click(button);

    await waitFor(() => expect(leaveTo).toHaveBeenCalledWith('/goodbye'));
    expect(sent).toEqual({ closureToken: 'closure-token-1', confirmation: 'DELETE' });
    expect(authorization).toBeNull();
  });

  it('without a token nothing can be deleted: the page says to sign in again and offers the link', async () => {
    open('');

    expect(await screen.findByText(/Liên kết đóng tài khoản không hợp lệ/)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Đóng tài khoản vĩnh viễn' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Đăng nhập' })).toHaveAttribute('href', '/login');
  });

  it('410 TOKEN_INVALID: the link has expired or was used; the page says to sign in again for a new one', async () => {
    const user = userEvent.setup();
    server.use(http.post('/api/v1/account-closure', () => problem(410, 'TOKEN_INVALID')));
    open();
    await user.type(await screen.findByLabelText(/Gõ DELETE/), 'DELETE');

    await user.click(await closeButton());

    expect(await screen.findByText(/hết hạn hoặc đã được dùng/)).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('409 ACCOUNT_STATE_CHANGED: the ban was lifted meanwhile, nothing is deleted, the user signs in', async () => {
    const user = userEvent.setup();
    server.use(http.post('/api/v1/account-closure', () => problem(409, 'ACCOUNT_STATE_CHANGED')));
    open();
    await user.type(await screen.findByLabelText(/Gõ DELETE/), 'DELETE');

    await user.click(await closeButton());

    expect(await screen.findByText(/Trạng thái tài khoản đã thay đổi/)).toBeInTheDocument();
    expect(leaveTo).not.toHaveBeenCalled();
  });

  it('a double click sends one request', async () => {
    const user = userEvent.setup();
    let calls = 0;
    server.use(
      http.post('/api/v1/account-closure', async () => {
        calls += 1;
        await new Promise((resolve) => setTimeout(resolve, 100));
        return new HttpResponse(null, { status: 204 });
      }),
    );
    open();
    await user.type(await screen.findByLabelText(/Gõ DELETE/), 'DELETE');

    await user.dblClick(await closeButton());

    await waitFor(() => expect(leaveTo).toHaveBeenCalled());
    expect(calls).toBe(1);
  });

  it('GoodbyePage (PF08): says goodbye and links back to the home page, without a session', async () => {
    window.history.replaceState(null, '', '/goodbye');
    const router = createMemoryRouter(routes, { initialEntries: ['/goodbye'], future: routerFuture });
    render(<RouterProvider router={router} future={{ v7_startTransition: true }} />);

    expect(await screen.findByRole('heading', { name: /Tạm biệt/ })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Về trang chủ' })).toHaveAttribute('href', '/');
  });
});
