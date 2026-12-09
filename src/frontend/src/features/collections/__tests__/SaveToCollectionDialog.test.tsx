import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { RecipeSaveControl } from '../components/RecipeSaveControl';
import { setup } from './helpers';

const routes = [{ path: '/recipes/:id', element: <RecipeSaveControl recipeId={1} /> }];

async function openDialog() {
  await userEvent.click(await screen.findByRole('button', { name: 'Lưu vào bộ sưu tập' }));
  return screen.findByRole('dialog');
}

describe('SaveToCollectionDialog (US2, BM03)', () => {
  const seed = [{ name: 'Món tối' }, { name: 'Cuối tuần', recipeIds: [1] }];

  it('lists the collections ticked for those that hold the recipe, without "Đã lưu"', async () => {
    setup(routes, '/recipes/1', { seed });
    const dialog = await openDialog();

    expect(await within(dialog).findByLabelText('Cuối tuần')).toBeChecked();
    expect(within(dialog).getByLabelText('Món tối')).not.toBeChecked();
    expect(within(dialog).queryByLabelText('Đã lưu')).not.toBeInTheDocument();
  });

  it('applies every tick and untick in one request and says how many (FR-013)', async () => {
    const { fake } = setup(routes, '/recipes/1', { seed });
    const dialog = await openDialog();
    await userEvent.click(await within(dialog).findByLabelText('Món tối'));
    await userEvent.click(within(dialog).getByLabelText('Cuối tuần'));
    await userEvent.click(within(dialog).getByLabelText('Cuối tuần'));

    await userEvent.click(within(dialog).getByRole('button', { name: 'Xong' }));

    expect(await screen.findByText('Đã thêm vào 2 bộ sưu tập')).toBeInTheDocument();
    expect(fake.calls.filter((c) => c === 'PUT /api/v1/saved-recipes/1/collections')).toHaveLength(1);
    expect(fake.status(1).collectionIds).toHaveLength(2);
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByTestId('saved-line')).toHaveTextContent('Đã lưu · trong 2 bộ sưu tập');
  });

  it('creates a collection inline and ticks it', async () => {
    const { fake } = setup(routes, '/recipes/1', { seed });
    const dialog = await openDialog();
    await within(dialog).findByLabelText('Món tối');

    await userEvent.type(within(dialog).getByLabelText('Tạo bộ sưu tập mới'), 'Món chay');
    await userEvent.click(within(dialog).getByRole('button', { name: 'Tạo' }));

    expect(await within(dialog).findByLabelText('Món chay')).toBeChecked();
    await userEvent.click(within(dialog).getByRole('button', { name: 'Xong' }));
    await waitFor(() => expect(fake.status(1).collectionIds).toHaveLength(2));
  });

  it('refuses a duplicate name and keeps what was typed (US3-2)', async () => {
    setup(routes, '/recipes/1', { seed });
    const dialog = await openDialog();
    await within(dialog).findByLabelText('Món tối');

    await userEvent.type(within(dialog).getByLabelText('Tạo bộ sưu tập mới'), 'món TỐI');
    await userEvent.click(within(dialog).getByRole('button', { name: 'Tạo' }));

    expect(await within(dialog).findByText('Bạn đã có bộ sưu tập tên này')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Tạo bộ sưu tập mới')).toHaveValue('món TỐI');
  });

  it('cannot tick a full collection (FR-012)', async () => {
    setup(routes, '/recipes/1', { seed });
    server.use(
      http.get('/api/v1/collections', () =>
        HttpResponse.json({
          items: [
            { id: 1, name: 'Đã lưu', isDefault: true, recipeCount: 0, unavailableCount: 0, full: false, updatedAt: '2026-12-05T10:00:00Z', previewImageUrls: [] },
            { id: 7, name: 'Đầy ắp', isDefault: false, recipeCount: 500, unavailableCount: 0, full: true, updatedAt: '2026-12-05T10:00:00Z', previewImageUrls: [], containsRecipe: false },
          ],
          limits: { maxCollections: 50, maxPerCollection: 500, maxSaved: 1000 },
        }),
      ),
    );
    const dialog = await openDialog();

    expect(await within(dialog).findByLabelText(/Đầy ắp/)).toBeDisabled();
    expect(within(dialog).getByText('Đã đầy')).toBeInTheDocument();
  });

  it('keeps the dialog open with the choices when the change is not stored (US2-9)', async () => {
    setup(routes, '/recipes/1', { seed });
    server.use(http.put('/api/v1/saved-recipes/1/collections', () => HttpResponse.json({ status: 500 }, { status: 500 })));
    const dialog = await openDialog();
    await userEvent.click(await within(dialog).findByLabelText('Món tối'));

    await userEvent.click(within(dialog).getByRole('button', { name: 'Xong' }));

    expect(await within(dialog).findByText('Chưa lưu được thay đổi. Hãy thử lại.')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Món tối')).toBeChecked();
    expect(within(dialog).getByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
  });

  it('shows an empty state when there are no collections', async () => {
    setup(routes, '/recipes/1');
    const dialog = await openDialog();
    expect(await within(dialog).findByText(/chưa có bộ sưu tập nào/)).toBeInTheDocument();
  });

  it('closes with Escape and changes nothing (US2-6)', async () => {
    const { fake } = setup(routes, '/recipes/1', { seed });
    const dialog = await openDialog();
    await within(dialog).findByLabelText('Món tối');
    await userEvent.keyboard('{Escape}');
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(fake.calls.some((c) => c.startsWith('PUT'))).toBe(false);
  });
});
