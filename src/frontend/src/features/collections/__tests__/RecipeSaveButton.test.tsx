import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { RecipeSaveButton } from '../components/RecipeSaveButton';
import { setup, Where } from './helpers';

const routes = [
  {
    path: '/recipes/:id',
    element: (
      <>
        <RecipeSaveButton recipeId={1} />
        <Where />
      </>
    ),
  },
  { path: '/login', element: <Where /> },
];

async function button() {
  return screen.findByRole('button', { name: /lưu/i });
}

describe('RecipeSaveButton (US1)', () => {
  it('flips at once, sends one request and offers "Thêm vào bộ sưu tập"', async () => {
    const { fake } = setup(routes, '/recipes/1');
    const save = await button();
    await waitFor(() => expect(fake.calls).toContain('GET /api/v1/saved-recipes/status?recipeIds=1'));
    expect(save).toHaveAttribute('aria-pressed', 'false');
    expect(save).toHaveAccessibleName('Lưu công thức');

    await userEvent.click(save);

    expect(await screen.findByRole('button', { name: 'Đã lưu' })).toHaveAttribute('aria-pressed', 'true');
    expect(await screen.findByText('Đã lưu công thức')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thêm vào bộ sưu tập' })).toBeInTheDocument();
    expect(fake.calls.filter((c) => c === 'PUT /api/v1/saved-recipes/1')).toHaveLength(1);
  });

  it('shows a saved recipe as saved when the page opens', async () => {
    setup(routes, '/recipes/1', { seed: [{ name: 'Món chay', recipeIds: [1] }] });
    expect(await screen.findByRole('button', { name: 'Đã lưu' })).toHaveAttribute('aria-pressed', 'true');
  });

  it('goes back to its previous state with a message when the save is not stored (FR-007)', async () => {
    const { fake } = setup(routes, '/recipes/1');
    server.use(http.put('/api/v1/saved-recipes/1', () => HttpResponse.json({ status: 500 }, { status: 500 })));
    await button();
    await waitFor(() => expect(fake.calls.length).toBeGreaterThan(0));

    await userEvent.click(await button());

    expect(await screen.findByText('Chưa lưu được thay đổi. Hãy thử lại.')).toBeInTheDocument();
    expect(await screen.findByRole('button', { name: 'Lưu công thức' })).toHaveAttribute('aria-pressed', 'false');
  });

  it('refuses at once without a connection and sends nothing (FR-024)', async () => {
    const online = vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(false);
    const { fake } = setup(routes, '/recipes/1');
    const save = await button();

    await userEvent.click(save);

    expect(await screen.findByText(/cần kết nối mạng/i)).toBeInTheDocument();
    expect(save).toHaveAttribute('aria-pressed', 'false');
    expect(fake.calls.some((c) => c.startsWith('PUT'))).toBe(false);
    online.mockRestore();
  });

  it('a recipe that is no longer available is refused with its message', async () => {
    setup(routes, '/recipes/1', { recipes: [{ id: 1, title: 'Đã gỡ', status: 'ARCHIVED' }] });
    await userEvent.click(await button());
    expect(await screen.findByText('Công thức này không còn khả dụng')).toBeInTheDocument();
    expect(await screen.findByRole('button', { name: 'Lưu công thức' })).toHaveAttribute('aria-pressed', 'false');
  });

  it('unsaving offers Undo, which puts the recipe back (FR-008)', async () => {
    const { fake } = setup(routes, '/recipes/1');
    await userEvent.click(await button());
    await screen.findByText('Đã lưu công thức');

    await userEvent.click(await screen.findByRole('button', { name: 'Đã lưu' }));
    expect(await screen.findByText('Đã bỏ lưu công thức')).toBeInTheDocument();
    expect(fake.status(1).saved).toBe(false);

    await userEvent.click(screen.getByRole('button', { name: 'Hoàn tác' }));

    await waitFor(() => expect(fake.status(1).saved).toBe(true));
    expect(await screen.findByText('Đã khôi phục công thức')).toBeInTheDocument();
  });

  it('asks before unsaving a recipe that is in collections and names how many (FR-006)', async () => {
    const { fake } = setup(routes, '/recipes/1', { seed: [{ name: 'A', recipeIds: [1] }, { name: 'B', recipeIds: [1] }] });
    const save = await screen.findByRole('button', { name: 'Đã lưu' });

    await userEvent.click(save);
    const dialog = await screen.findByRole('alertdialog');
    expect(within(dialog).getByText(/bỏ khỏi 2 bộ sưu tập/)).toBeInTheDocument();
    await userEvent.click(within(dialog).getByRole('button', { name: 'Hủy' }));
    expect(fake.status(1).saved).toBe(true);

    await userEvent.click(save);
    await userEvent.click(within(await screen.findByRole('alertdialog')).getByRole('button', { name: 'Bỏ lưu' }));
    await waitFor(() => expect(fake.status(1)).toEqual({ recipeId: 1, saved: false, collectionIds: [] }));
  });

  it('two taps while the first is still being stored send one request (FR-023)', async () => {
    setup(routes, '/recipes/1');
    let puts = 0;
    let release: () => void = () => {};
    const gate = new Promise<void>((resolve) => {
      release = resolve;
    });
    server.use(
      http.put('/api/v1/saved-recipes/1', async () => {
        puts += 1;
        await gate;
        return HttpResponse.json({ recipeId: 1, saved: true, collectionIds: [] });
      }),
    );
    const save = await button();
    fireEvent.click(save);
    fireEvent.click(save);
    release();
    await screen.findByText('Đã lưu công thức');
    expect(puts).toBe(1);
  });

  it('a guest is sent to sign-in and the page asks for the save after they come back (FR-004)', async () => {
    const { router } = setup(routes, '/recipes/1', { guest: true });
    await userEvent.click(await screen.findByRole('button', { name: 'Lưu công thức' }));

    await waitFor(() => expect(router.state.location.pathname).toBe('/login'));
    const redirect = new URLSearchParams(router.state.location.search).get('redirect');
    expect(redirect).toBe('/recipes/1?saveRecipe=1');
  });

  it('completes the save once when it returns from sign-in with ?saveRecipe', async () => {
    const { fake, router } = setup(routes, '/recipes/1?saveRecipe=1');
    await waitFor(() => expect(fake.status(1).saved).toBe(true));
    await waitFor(() => expect(router.state.location.search).toBe(''));
    expect(fake.calls.filter((c) => c === 'PUT /api/v1/saved-recipes/1')).toHaveLength(1);
  });
});
