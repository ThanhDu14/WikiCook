import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Outlet } from 'react-router-dom';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { authResponse, member, problem, signedInHandler } from '@/features/auth/__tests__/handlers';
import { SessionExpiredDialog } from '@/features/auth/components/SessionExpiredDialog';
import { RequireAuth, RedirectIfAuthenticated } from '@/features/auth/guards';
import { LoginPage } from '@/features/auth/pages/LoginPage';
import { recipeEditorHandlers } from '@/mocks/handlers/recipe';
import { server } from '@/test/server';
import { recipeEditorApi } from '../api';
import { RecipeWizardPage } from '../RecipeWizardPage';
import { draftInput, type RecipeDraft } from '../model';
import { checkpoint, recoverDrafts } from '../recovery';
import { useDraftPrivacy } from '../useDraftPrivacy';

const owner = `${member.id}:${member.email}`;
function Layout() {
  useDraftPrivacy();
  return <><Outlet /><SessionExpiredDialog /></>;
}
const routes = [{ element: <Layout />, children: [
  { element: <RequireAuth />, children: [{ path: '/recipes/:id/edit', element: <RecipeWizardPage /> }] },
  { path: '/login', element: <RedirectIfAuthenticated><LoginPage /></RedirectIfAuthenticated> },
] }];
async function fixture() {
  const key = crypto.randomUUID();
  const request = async (path: string, body: object) => (await fetch(new URL('/api/v1' + path, 'http://localhost'), {
    method: path.endsWith('/draft') ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
  })).json() as Promise<RecipeDraft>;
  const created = await request('/recipes', { clientDraftId: key });
  const draft = await request(`/recipes/${created.id}/draft`, { ...draftInput(created), general: { title: 'Canh đã lưu trên máy chủ' } });
  return { key, draft, path: `/recipes/${draft.id}/edit` };
}

describe('T030 recovery choices and the actual shared expiry/sign-in flow (MSW HTTP)', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(true);
    server.use(signedInHandler(), ...recipeEditorHandlers());
  });
  afterEach(() => vi.restoreAllMocks());

  it.each([true, false])('compares titles/times and applies only the explicitly chosen version (local=%s)', async keepLocal => {
    const user = userEvent.setup();
    const { key, draft, path } = await fixture();
    checkpoint(owner, { key, id: draft.id, status: 'DRAFT', dirty: true, issues: [],
      savedAt: draft.updatedAt, editedAt: '2026-12-09T08:10:00Z',
      document: { ...draftInput(draft), general: { title: 'Canh chưa đồng bộ trên máy' } },
    });
    const save = vi.spyOn(recipeEditorApi, 'save');
    renderWithAuth(routes, path);
    const dialog = await screen.findByRole('dialog', { name: 'Khôi phục bản nháp' });
    expect(within(dialog).getByText('Canh đã lưu trên máy chủ')).toBeInTheDocument();
    expect(within(dialog).getByText('Canh chưa đồng bộ trên máy')).toBeInTheDocument();
    expect(dialog.querySelector('time[datetime="2026-12-09T08:10:00Z"]')).not.toBeNull();
    expect(dialog.querySelector(`time[datetime="${draft.updatedAt}"]`)).not.toBeNull();
    expect(screen.getByRole('button', { name: 'Lưu nháp' })).toBeDisabled();
    expect(save).not.toHaveBeenCalled();
    await user.click(within(dialog).getByRole('button', {
      name: keepLocal ? 'Khôi phục bản trên máy này' : 'Dùng bản trên máy chủ',
    }));
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    await waitFor(() => expect(screen.getByRole('textbox', { name: 'Tên công thức' })).toHaveValue(
      keepLocal ? 'Canh chưa đồng bộ trên máy' : 'Canh đã lưu trên máy chủ',
    ));
    await screen.findByText(/Đã lưu lúc/);
    expect(save).toHaveBeenCalledTimes(keepLocal ? 1 : 0);
    expect(recoverDrafts(owner)[0].dirty).toBe(false);
  });

  it('keeps text through PUT 401 + failed refresh, the expiry dialog, login redirect and explicit recovery', async () => {
    const user = userEvent.setup();
    const { draft, path } = await fixture();
    const view = renderWithAuth(routes, path);
    const input = await screen.findByRole('textbox', { name: 'Tên công thức' });
    await waitFor(() => expect(input).toHaveValue(draft.general.title));
    fireEvent.change(input, { target: { value: 'Canh giữ sau hết phiên' } });
    let expired = true;
    let refreshes = 0;
    server.use(
      http.put(`/api/v1/recipes/${draft.id}/draft`, () => expired ? problem(401, 'UNAUTHENTICATED') : undefined),
      http.post('/api/v1/auth/refresh', () => { refreshes += 1; return expired ? problem(401, 'UNAUTHENTICATED') : authResponse(); }),
      http.post('/api/v1/auth/login', () => { expired = false; return authResponse(); }),
    );
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    const expiry = await screen.findByRole('alertdialog', { name: 'Phiên đăng nhập đã hết hạn' });
    expect(refreshes).toBe(1);
    expect(view.router.state.location.pathname).toBe(path);
    expect(input).toHaveValue('Canh giữ sau hết phiên');
    expect(recoverDrafts(owner)[0].dirty).toBe(true);
    await user.click(within(expiry).getByRole('button', { name: 'Đăng nhập lại' }));
    await user.click(await screen.findByRole('button', { name: 'Rời đi' }));
    await waitFor(() => expect(view.router.state.location.pathname).toBe('/login'));
    expect(view.router.state.location.search).toBe(`?redirect=${encodeURIComponent(path)}`);
    await user.type(screen.getByRole('textbox', { name: 'Email' }), member.email);
    await user.type(screen.getByLabelText('Mật khẩu', { exact: true }), 'LocalWizard!2026');
    await user.click(screen.getByRole('button', { name: 'Đăng nhập' }));
    const recovery = await screen.findByRole('dialog', { name: 'Khôi phục bản nháp' });
    expect(view.router.state.location.pathname).toBe(path);
    expect(within(recovery).getByText('Canh giữ sau hết phiên')).toBeInTheDocument();
    await user.click(within(recovery).getByRole('button', { name: 'Khôi phục bản trên máy này' }));
    await screen.findByText(/Đã lưu lúc/);
    expect(screen.getByRole('textbox', { name: 'Tên công thức' })).toHaveValue('Canh giữ sau hết phiên');
    expect(recoverDrafts(owner)[0].dirty).toBe(false);
    expect((await recipeEditorApi.get(draft.id)).general.title).toBe('Canh giữ sau hết phiên');
  });

  it('offers retry without losing the local copy when comparison fails', async () => {
    const user = userEvent.setup();
    const { key, draft, path } = await fixture();
    checkpoint(owner, { key, id: draft.id, status: 'DRAFT', dirty: true, issues: [], document: draftInput(draft) });
    let fail = true;
    server.use(http.get(`/api/v1/recipes/${draft.id}/draft`, () => fail ? HttpResponse.error() : undefined));
    renderWithAuth(routes, path);
    expect(await screen.findByRole('button', { name: 'Thử đối chiếu lại' })).toBeEnabled();
    expect(recoverDrafts(owner)[0].dirty).toBe(true);
    fail = false;
    await user.click(screen.getByRole('button', { name: 'Thử đối chiếu lại' }));
    expect(await screen.findByRole('dialog', { name: 'Khôi phục bản nháp' })).toBeInTheDocument();
  });
});
