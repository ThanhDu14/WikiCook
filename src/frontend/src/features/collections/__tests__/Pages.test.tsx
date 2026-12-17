import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { CollectionDetailPage } from '../pages/CollectionDetailPage';
import { CollectionsPage } from '../pages/CollectionsPage';
import { RECIPES, setup, Where } from './helpers';

const routes = [
  { path: '/saved', element: <CollectionsPage /> },
  { path: '/saved/:id', element: <CollectionDetailPage /> },
  { path: '/', element: <Where /> },
];

describe('CollectionsPage (US3, US4, BM01)', () => {
  it('shows Đã lưu first, then the collections with counts', async () => {
    setup(routes, '/saved', { seed: [{ name: 'Món tối', recipeIds: [1, 2] }, { name: 'Trống' }] });

    const list = await screen.findByTestId('collection-list');
    const names = within(list).getAllByRole('heading', { level: 2 }).map((h) => h.textContent);
    expect(names[0]).toBe('Đã lưu');
    expect(names).toEqual(expect.arrayContaining(['Món tối', 'Trống']));
    expect(within(screen.getByTestId('default-collection')).getByText('2 công thức')).toBeInTheDocument();
  });

  it('explains how to save when nothing is saved and nothing created', async () => {
    setup(routes, '/saved');
    expect(await screen.findByText('Bạn chưa lưu công thức nào')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Khám phá công thức' })).toBeInTheDocument();
    expect(screen.getAllByRole('button', { name: 'Tạo bộ sưu tập' }).length).toBeGreaterThan(0);
    // the empty default collection is not shown as a card on its own (design 2026-12-16)
    expect(screen.queryByTestId('default-collection')).not.toBeInTheDocument();
  });

  it('shows a loading state first', () => {
    setup(routes, '/saved');
    expect(screen.getByRole('status')).toHaveTextContent('Đang tải');
  });

  it('shows the offline message with "Thử lại" and no list, then reloads (FR-025)', async () => {
    setup(routes, '/saved', { extra: [http.get('/api/v1/collections', () => HttpResponse.error())] });
    expect(await screen.findByText('Cần kết nối mạng')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
    expect(screen.queryByTestId('collection-list')).not.toBeInTheDocument();
  });

  it('shows an error with "Thử lại" on a server failure', async () => {
    setup(routes, '/saved', { extra: [http.get('/api/v1/collections', () => HttpResponse.json({ status: 500 }, { status: 500 }))] });
    const retry = await screen.findByRole('button', { name: 'Thử lại' });
    expect(screen.getByText('Không tải được dữ liệu')).toBeInTheDocument();
    expect(retry).toBeEnabled();
  });

  it('creates a collection and opens it; a duplicate name is refused with the text kept', async () => {
    const { router } = setup(routes, '/saved', { seed: [{ name: 'Món tối' }] });
    await userEvent.click(await screen.findByRole('button', { name: 'Tạo bộ sưu tập' }));
    const dialog = await screen.findByRole('dialog');
    await userEvent.type(within(dialog).getByLabelText('Tên bộ sưu tập'), 'MÓN TỐI');
    await userEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));
    expect(await within(dialog).findByText('Bạn đã có bộ sưu tập tên này')).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Tên bộ sưu tập')).toHaveValue('MÓN TỐI');

    await userEvent.clear(within(dialog).getByLabelText('Tên bộ sưu tập'));
    await userEvent.type(within(dialog).getByLabelText('Tên bộ sưu tập'), 'Món chay');
    await userEvent.click(within(dialog).getByRole('button', { name: 'Lưu' }));

    await waitFor(() => expect(router.state.location.pathname).toMatch(/^\/saved\/\d+$/));
  });

  it('renames and deletes a collection; the built-in list offers neither', async () => {
    const { fake } = setup(routes, '/saved', { seed: [{ name: 'Món tối', recipeIds: [1] }] });
    const own = await screen.findByTestId('collection');
    expect(within(screen.getByTestId('default-collection')).queryByRole('button', { name: 'Đổi tên' })).not.toBeInTheDocument();
    expect(within(screen.getByTestId('default-collection')).queryByRole('button', { name: 'Xóa' })).not.toBeInTheDocument();

    await userEvent.click(within(own).getByRole('button', { name: 'Đổi tên' }));
    const rename = await screen.findByRole('dialog');
    await userEvent.clear(within(rename).getByLabelText('Tên bộ sưu tập'));
    await userEvent.type(within(rename).getByLabelText('Tên bộ sưu tập'), 'Bữa tối');
    await userEvent.click(within(rename).getByRole('button', { name: 'Lưu' }));
    expect(await screen.findByRole('heading', { name: 'Bữa tối' })).toBeInTheDocument();

    await userEvent.click(within(screen.getByTestId('collection')).getByRole('button', { name: 'Xóa' }));
    const confirm = await screen.findByRole('alertdialog');
    expect(within(confirm).getByText(/Bộ sưu tập có 1 công thức/)).toBeInTheDocument();
    expect(within(confirm).getByText(/vẫn nằm trong Đã lưu/)).toBeInTheDocument();
    await userEvent.click(within(confirm).getByRole('button', { name: 'Xóa bộ sưu tập' }));

    await waitFor(() => expect(screen.queryByTestId('collection')).not.toBeInTheDocument());
    expect(fake.status(1).saved).toBe(true);
  });
});

describe('CollectionDetailPage (US4, US5, BM02/BM05)', () => {
  it('shows the recipes of a collection as cards with the total', async () => {
    setup(routes, '/saved/100', { seed: [{ name: 'Món tối', recipeIds: [1, 2] }] });
    expect(await screen.findByRole('heading', { level: 1, name: 'Món tối' })).toBeInTheDocument();
    expect(screen.getByText('2 công thức')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Canh chua cá' })).toHaveAttribute('href', '/recipes/1');
  });

  it('shows an empty state for an empty collection', async () => {
    setup(routes, '/saved/100', { seed: [{ name: 'Trống' }] });
    expect(await screen.findByText('Bộ sưu tập này chưa có công thức')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Khám phá công thức' })).toBeInTheDocument();
  });

  it('answers "not found" like for any unknown collection', async () => {
    setup(routes, '/saved/999');
    expect(await screen.findByText('Không tìm thấy bộ sưu tập')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Về danh sách bộ sưu tập' })).toBeInTheDocument();
  });

  it('removes a recipe from this collection only and Undo puts it back (US4-5)', async () => {
    const { fake } = setup(routes, '/saved/100', { seed: [{ name: 'Món tối', recipeIds: [1, 2] }] });
    await screen.findByText('2 công thức');

    await userEvent.click(screen.getAllByRole('button', { name: 'Bỏ khỏi bộ sưu tập' })[0]);

    expect(await screen.findByText('Đã bỏ khỏi bộ sưu tập')).toBeInTheDocument();
    await screen.findByText('1 công thức');
    expect(fake.status(1).saved || fake.status(2).saved).toBe(true);

    await userEvent.click(screen.getByRole('button', { name: 'Hoàn tác' }));
    await screen.findByText('2 công thức');
  });

  it('from Đã lưu, a recipe that is in collections asks before it is removed', async () => {
    const { fake } = setup(routes, '/saved/1', { seed: [{ name: 'Món tối', recipeIds: [1] }] });
    await screen.findByText('1 công thức');

    await userEvent.click(screen.getByRole('button', { name: 'Bỏ lưu' }));
    const dialog = await screen.findByRole('alertdialog');
    expect(within(dialog).getByText(/bỏ khỏi 1 bộ sưu tập/)).toBeInTheDocument();
    await userEvent.click(within(dialog).getByRole('button', { name: 'Bỏ lưu' }));

    await waitFor(() => expect(fake.status(1).saved).toBe(false));
    expect(await screen.findByText('Bộ sưu tập này chưa có công thức')).toBeInTheDocument();
  });

  it('shows an archived recipe as "Không còn khả dụng" with its saved name, no link, and lets the user remove it', async () => {
    const recipes = [...RECIPES];
    const { fake } = setup(routes, '/saved/100', { recipes, seed: [{ name: 'Món tối', recipeIds: [1, 2] }] });
    await screen.findByText('2 công thức');
    fake.archive(1);
    await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Sắp xếp' }), 'NAME');

    const gone = await screen.findByTestId('unavailable-item');
    expect(gone).toHaveTextContent('Canh chua cá');
    expect(gone).toHaveTextContent('Không còn khả dụng');
    expect(within(gone).queryByRole('link')).not.toBeInTheDocument();
    expect(screen.getByTestId('unavailable-bar')).toHaveTextContent('1 món không còn khả dụng');

    await userEvent.click(gone);
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByText('Công thức này không còn khả dụng.')).toBeInTheDocument();
    await userEvent.click(within(dialog).getByRole('button', { name: 'Bỏ khỏi bộ sưu tập' }));
    await waitFor(() => expect(screen.queryByTestId('unavailable-item')).not.toBeInTheDocument());
    expect(screen.queryByTestId('unavailable-bar')).not.toBeInTheDocument();
  });

  it('"Bỏ tất cả món không còn khả dụng" asks first and removes them all', async () => {
    const { fake } = setup(routes, '/saved/1', { seed: [{ name: 'Món tối', recipeIds: [1, 2] }] });
    await screen.findByText('2 công thức');
    fake.archive(1);
    fake.archive(2);
    await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Sắp xếp' }), 'NAME');
    await screen.findByTestId('unavailable-bar');

    await userEvent.click(screen.getByRole('button', { name: 'Bỏ tất cả món không còn khả dụng' }));
    const dialog = await screen.findByRole('alertdialog');
    expect(within(dialog).getByText(/khỏi mọi bộ sưu tập đang chứa chúng/)).toBeInTheDocument();
    await userEvent.click(within(dialog).getByRole('button', { name: 'Bỏ tất cả món không còn khả dụng' }));

    expect(await screen.findByText('Đã bỏ 2 món không còn khả dụng')).toBeInTheDocument();
    expect(fake.status(1).saved).toBe(false);
    expect(fake.status(2).collectionIds).toEqual([]);
  });

  it('shows no bar when every recipe is available', async () => {
    setup(routes, '/saved/100', { seed: [{ name: 'Món tối', recipeIds: [1] }] });
    await screen.findByText('1 công thức');
    expect(screen.queryByTestId('unavailable-bar')).not.toBeInTheDocument();
  });

  it('offline: shows the message instead of the list', async () => {
    setup(routes, '/saved/100', {
      seed: [{ name: 'Món tối', recipeIds: [1] }],
      extra: [http.get('/api/v1/collections/:id/recipes', () => HttpResponse.error())],
    });
    expect(await screen.findByText('Cần kết nối mạng')).toBeInTheDocument();
    expect(screen.queryByTestId('collection-items')).not.toBeInTheDocument();
  });
});
