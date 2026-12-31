import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { MemoryRouter } from 'react-router-dom';
import { server } from '@/test/server';
import { makeGroup, makeItem, makeList } from '../test/fixtures';
import { ArchivedHistory } from './ArchivedHistory';

const BASE = '/api/v1/shopping-lists';

const source = (recipeId: number, title: string, mealPlanItemId: number | null = null) => ({
  sourceId: recipeId * 10,
  recipeId,
  mealPlanItemId,
  recipeTitleSnapshot: title,
  contributedQuantity: 1,
  unitName: 'kg',
});

const archived = [
  // made from the plan of the week of Monday 14/12/2026
  makeList({
    id: 7,
    title: 'Đi chợ 20/10',
    status: 'ARCHIVED',
    totalItems: 18,
    checkedItems: 9,
    archivedAt: '2026-12-15T03:00:00Z',
    mealSlots: { '501': { date: '2026-12-15', dayOfWeek: 2, meal: 'DINNER', servings: 4 } },
    aisleGroups: [
      makeGroup([
        makeItem({ displayName: 'Thịt bò', displayQuantity: 1, displayUnit: 'kg', sources: [source(1, 'Bò kho', 501)] }),
      ]),
    ],
  }),
  // typed in by hand, archived the week before
  makeList({ id: 6, title: 'Tiệc sinh nhật', status: 'ARCHIVED', totalItems: 31, checkedItems: 31, archivedAt: '2026-12-09T03:00:00Z' }),
];

function renderHistory(onRestored = vi.fn()) {
  render(
    <MemoryRouter>
      <ArchivedHistory onRestored={onRestored} />
    </MemoryRouter>,
  );
  return { onRestored, user: userEvent.setup() };
}

function setup() {
  server.use(http.get(`${BASE}/history`, () => HttpResponse.json(archived)));
  return renderHistory();
}

const card = async (title: RegExp | string) => (await screen.findByRole('heading', { name: title })).closest('article')!;

describe('ArchivedHistory (SL-07)', () => {
  it('gathers archived trips by week, newest first, with dishes and purchased share', async () => {
    setup();

    const weeks = await screen.findAllByRole('region', { name: /^Tuần / });
    expect(weeks.map((w) => w.getAttribute('aria-label'))).toEqual([
      'Tuần 14/12 – 20/12/2026',
      'Tuần 07/12 – 13/12/2026',
    ]);
    // a list from the weekly plan is named after its week; one typed in keeps its title
    const planned = within(weeks[0]).getByRole('article');
    expect(within(planned).getByRole('heading', { name: 'Thực đơn tuần 14/12 – 20/12' })).toBeInTheDocument();
    expect(within(planned).getByText('Bò kho')).toBeInTheDocument();
    expect(planned).toHaveTextContent('18 nguyên liệu');
    expect(planned).toHaveTextContent('đã mua 50%');
    expect(within(weeks[1]).getByRole('heading', { name: 'Tiệc sinh nhật' })).toBeInTheDocument();
    expect(screen.getAllByRole('button', { name: 'Dùng lại danh sách này' })).toHaveLength(2);
  });

  it('shows an empty state when nothing is archived', async () => {
    server.use(http.get(`${BASE}/history`, () => HttpResponse.json([])));
    renderHistory();

    expect(await screen.findByText('Chưa có danh sách nào được lưu trữ')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Về danh sách đi chợ' })).toHaveAttribute('href', '/shopping-list');
  });

  it('shows a retryable error when history cannot load', async () => {
    server.use(http.get(`${BASE}/history`, () => HttpResponse.error()));
    renderHistory();

    expect(await screen.findByRole('button', { name: 'Thử lại' })).toBeInTheDocument();
  });

  it('opens an archived list read-only by day and dish with "Xem chi tiết"', async () => {
    const { user } = setup();

    await user.click(within(await card(/Thực đơn tuần/)).getByRole('button', { name: 'Xem chi tiết' }));

    const drawer = screen.getByRole('dialog', { name: 'Thực đơn tuần 14/12 – 20/12' });
    const dish = within(drawer).getByRole('region', { name: 'Bò kho' });
    expect(within(dish).getByText('Thịt bò')).toBeInTheDocument();
    expect(within(dish).getByText('1 kg')).toBeInTheDocument();
    expect(within(dish).getByRole('checkbox', { name: 'Thịt bò' })).toBeDisabled();
  });

  it('asks for confirmation before using a list again', async () => {
    const { user } = setup();

    await user.click(within(await card('Tiệc sinh nhật')).getByRole('button', { name: 'Dùng lại danh sách này' }));

    const dialog = screen.getByRole('dialog', { name: 'Dùng lại “Tiệc sinh nhật”?' });
    expect(within(dialog).getByText(/Danh sách đi chợ hiện tại sẽ được lưu vào lịch sử\. 31 nguyên liệu/)).toBeInTheDocument();

    await user.click(within(dialog).getByRole('button', { name: 'Hủy' }));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('restores the list and reports back', async () => {
    let restored = false;
    server.use(
      http.post(`${BASE}/7/restore`, () => {
        restored = true;
        return HttpResponse.json(makeList({ id: 7, title: 'Đi chợ 20/10' }));
      }),
    );
    const { onRestored, user } = setup();

    await user.click(within(await card(/Thực đơn tuần/)).getByRole('button', { name: 'Dùng lại danh sách này' }));
    await user.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Dùng lại' }));

    await waitFor(() => expect(onRestored).toHaveBeenCalled());
    expect(restored).toBe(true);
  });

  it('asks for confirmation before deleting an archived list and removes the card after success', async () => {
    let deleted = false;
    server.use(
      http.delete(`${BASE}/7`, () => {
        deleted = true;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    const { user } = setup();
    const trip = await card(/Thực đơn tuần/);

    await user.click(within(trip).getByRole('button', { name: 'Xóa danh sách đã lưu trữ' }));
    const dialog = screen.getByRole('dialog', { name: 'Xóa “Thực đơn tuần 14/12 – 20/12”?' });
    expect(deleted).toBe(false);
    expect(within(dialog).getByText(/bị xóa vĩnh viễn/)).toBeInTheDocument();

    await user.click(within(dialog).getByRole('button', { name: 'Xóa danh sách' }));

    await waitFor(() => expect(deleted).toBe(true));
    expect(screen.queryByRole('heading', { name: 'Thực đơn tuần 14/12 – 20/12' })).not.toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Tiệc sinh nhật' })).toBeInTheDocument();
  });

  it('keeps an archived card and shows an error when deletion fails', async () => {
    server.use(http.delete(`${BASE}/6`, () => HttpResponse.json({ status: 500 }, { status: 500 })));
    const { user } = setup();
    const trip = await card('Tiệc sinh nhật');

    await user.click(within(trip).getByRole('button', { name: 'Xóa danh sách đã lưu trữ' }));
    const dialog = screen.getByRole('dialog', { name: 'Xóa “Tiệc sinh nhật”?' });
    await user.click(within(dialog).getByRole('button', { name: 'Xóa danh sách' }));

    expect(await screen.findByText('Không xóa được danh sách. Vui lòng thử lại.')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Tiệc sinh nhật' })).toBeInTheDocument();
  });
});
