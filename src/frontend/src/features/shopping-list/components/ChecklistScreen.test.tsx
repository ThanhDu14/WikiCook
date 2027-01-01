import { vi } from 'vitest';
import { act, cleanup, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { MemoryRouter } from 'react-router-dom';
import { server } from '@/test/server';
import { makeGroup, makeItem, makeList } from '../test/fixtures';
import type { ShoppingList } from '../services/types';
import { ChecklistScreen } from './ChecklistScreen';

const BASE = '/api/v1/shopping-lists';

const beef = makeItem({
  clientUuid: 'beef',
  ingredientId: 1,
  displayName: 'Thịt bò',
  displayQuantity: 1,
  displayUnit: 'kg',
  aisleCategoryId: 2,
  sourceRecipeCount: 2,
  sources: [
    { sourceId: 1, recipeId: 1, mealPlanItemId: null, recipeTitleSnapshot: 'Bò kho', contributedQuantity: 600, unitName: 'g' },
    { sourceId: 2, recipeId: 2, mealPlanItemId: null, recipeTitleSnapshot: 'Bò xào', contributedQuantity: 400, unitName: 'g' },
  ],
});
const fishSauce = makeItem({ clientUuid: 'nm', displayName: 'Nước mắm', isChecked: true });

const fullList = makeList({
  totalItems: 2,
  checkedItems: 1,
  aisleGroups: [
    makeGroup([beef], { aisleId: 2, aisleCode: 'MEAT_SEAFOOD', aisleName: 'Thịt & Thủy hải sản', displayOrder: 2 }),
    makeGroup([fishSauce]),
  ],
});

function setup(list: ShoppingList = fullList) {
  server.use(http.get(`${BASE}/active`, () => HttpResponse.json(list)));
  render(
    <MemoryRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <ChecklistScreen />
    </MemoryRouter>,
  );
  return userEvent.setup();
}

describe('ChecklistScreen (SL-01 / SL-02)', () => {
  it('shows the empty state of SL-02 for a fresh list', async () => {
    setup(makeList());

    expect(await screen.findByRole('heading', { level: 1, name: 'Danh sách mua sắm 31/10' })).toBeInTheDocument();
    expect(screen.getByText('Danh sách đi chợ')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Danh sách đang trống' })).toBeInTheDocument();
    expect(screen.queryByRole('progressbar')).not.toBeInTheDocument();
  });

  it('groups items by dish with each dish its own share, typed-in items last', async () => {
    setup();

    const boKho = await screen.findByRole('region', { name: 'Bò kho' });
    expect(within(boKho).getByText('Thịt bò')).toBeInTheDocument();
    expect(within(boKho).getByText('600 g')).toBeInTheDocument();
    expect(within(boKho).getByText('0/1')).toBeInTheDocument();
    expect(within(screen.getByRole('region', { name: 'Bò xào' })).getByText('400 g')).toBeInTheDocument();
    expect(screen.queryByText('600 g Bò kho · 400 g Bò xào')).not.toBeInTheDocument();

    // typed-in items are their own group, after the dishes (design 2026-12-16)
    const custom = screen.getAllByRole('region', { name: 'Đồ tự thêm' })[0];
    expect(within(custom).getByText('Nước mắm')).toBeInTheDocument();
    expect(within(custom).getByText('Đã đủ')).toBeInTheDocument();
    expect(screen.getAllByRole('region').at(-1)).toHaveAccessibleName('Đồ tự thêm');
    expect(screen.getByText('Đã mua 1/2 món')).toBeInTheDocument();
    expect(screen.getByText('Còn', { exact: false, selector: 'p' })).toHaveTextContent('Còn 1 món');
  });

  it('by aisle, a list whose items have no known aisle is not named after the last aisle', async () => {
    const user = setup(makeList({ aisleGroups: [makeGroup([beef, fishSauce])] }));

    await user.click(await screen.findByRole('button', { name: 'Theo quầy' }));

    const all = screen.getByRole('region', { name: 'Tất cả nguyên liệu' });
    expect(within(all).getAllByRole('checkbox')).toHaveLength(2);
    expect(within(all).getByText('1 kg')).toBeInTheDocument();
    expect(screen.queryByText('Đồ dùng khác')).not.toBeInTheDocument();
  });

  it('by aisle, several aisles keep their names', async () => {
    const user = setup();

    await user.click(await screen.findByRole('button', { name: 'Theo quầy' }));

    expect(screen.getByRole('region', { name: 'Thịt & Thủy hải sản' })).toBeInTheDocument();
    expect(screen.getByRole('region', { name: 'Đồ dùng khác' })).toBeInTheDocument();
  });

  it('ticking an ingredient in one dish ticks it in every dish', async () => {
    const user = setup();
    server.use(http.patch(`${BASE}/active/items/:uuid`, () => HttpResponse.json({ ...beef, isChecked: true })));

    const boKho = await screen.findByRole('region', { name: 'Bò kho' });
    await user.click(within(boKho).getByRole('checkbox', { name: 'Thịt bò' }));

    expect(within(screen.getByRole('region', { name: 'Bò xào' })).getByRole('checkbox', { name: 'Thịt bò' })).toBeChecked();
    expect(screen.getByText('Đã mua 2/2 món')).toBeInTheDocument();
  });

  describe('deleting an item', () => {
    async function removeBeef() {
      const deleted: string[] = [];
      let current = fullList;
      const user = setup();
      server.use(
        http.get(`${BASE}/active`, () => HttpResponse.json(current)),
        http.get(`${BASE}/beef/provenance`, () => HttpResponse.json([])),
        http.delete(`${BASE}/active/items/:uuid`, ({ params }) => {
          deleted.push(String(params.uuid));
          current = makeList({ aisleGroups: [makeGroup([fishSauce])] });
          return new HttpResponse(null, { status: 204 });
        }),
      );
      await user.click((await screen.findAllByRole('button', { name: 'Chi tiết: Thịt bò' }))[0]);
      await user.click(screen.getByRole('button', { name: 'Xóa' }));
      return { user, deleted };
    }

    afterEach(() => vi.useRealTimers());

    it('hides it at once and "Hoàn tác" brings it back without a request', async () => {
      const { user, deleted } = await removeBeef();

      expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
      expect(screen.queryByText('Thịt bò')).not.toBeInTheDocument();
      expect(screen.getByText('Đã mua 1/1 món')).toBeInTheDocument();
      expect(screen.getByText('Đã xóa “Thịt bò”')).toBeInTheDocument();

      await user.click(screen.getByRole('button', { name: 'Hoàn tác' }));
      expect(screen.getAllByText('Thịt bò')).toHaveLength(2);
      expect(screen.queryByRole('button', { name: 'Hoàn tác' })).not.toBeInTheDocument();
      cleanup();
      await act(async () => {});
      expect(deleted).toEqual([]);
    });

    it('deletes it after 5 seconds', async () => {
      vi.useFakeTimers({ toFake: ['setTimeout', 'clearTimeout'], shouldAdvanceTime: true });
      const { deleted } = await removeBeef();

      await act(() => vi.advanceTimersByTimeAsync(4000));
      expect(deleted).toEqual([]);
      await act(() => vi.advanceTimersByTimeAsync(1500));
      await waitFor(() => expect(deleted).toEqual(['beef']));
      expect(screen.queryByRole('button', { name: 'Hoàn tác' })).not.toBeInTheDocument();
      expect(screen.queryByText('Thịt bò')).not.toBeInTheDocument();
    });

    it('deletes it right away when the page is left', async () => {
      const { deleted } = await removeBeef();

      cleanup();
      await waitFor(() => expect(deleted).toEqual(['beef']));
    });

    it('deletes it before the list is archived', async () => {
      const { user, deleted } = await removeBeef();
      let deletedAtArchive: string[] | null = null;
      server.use(
        http.post(`${BASE}/active/archive`, () => {
          deletedAtArchive = [...deleted];
          return HttpResponse.json(makeList());
        }),
      );

      await user.click(screen.getByRole('button', { name: 'Tùy chọn' }));
      await user.click(screen.getByRole('menuitem', { name: 'Lưu trữ danh sách' }));
      await user.click(screen.getByRole('button', { name: 'Lưu trữ' }));
      await waitFor(() => expect(deletedAtArchive).toEqual(['beef']));
    });

    it('brings it back with the error when the delete fails', async () => {
      const { user } = await removeBeef();
      server.use(http.delete(`${BASE}/active/items/:uuid`, () => new HttpResponse(null, { status: 500 })));

      await user.click(screen.getByRole('button', { name: 'Đóng' }));
      expect(await screen.findByRole('alert')).toBeInTheDocument();
      expect(screen.getAllByText('Thịt bò')).toHaveLength(2);
    });
  });

  it('adds a custom item into "Đồ tự thêm"', async () => {
    const user = setup(makeList());
    server.use(
      http.post(`${BASE}/active/items`, () =>
        HttpResponse.json(makeList({ aisleGroups: [makeGroup([makeItem({ displayName: 'Nước mắm' })])] }), { status: 201 }),
      ),
    );

    await user.click((await screen.findAllByRole('button', { name: 'Thêm món' }))[0]);
    await user.type(screen.getByLabelText('Tên món'), 'Nước mắm');
    await user.click(screen.getByRole('button', { name: 'Thêm vào danh sách' }));

    const custom = (await screen.findAllByRole('region', { name: 'Đồ tự thêm' }))[0];
    expect(within(custom).getByText('Nước mắm')).toBeInTheDocument();
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('renames the list inline and saves on Enter', async () => {
    let saved = '';
    server.use(
      http.patch(`${BASE}/active`, async ({ request }) => {
        saved = ((await request.json()) as { title: string }).title;
        return HttpResponse.json(makeList({ ...fullList, title: saved }));
      }),
    );
    const user = setup();

    // SL-01 has no rename icon: the title itself is the button
    await user.click(within(await screen.findByRole('heading', { level: 1 })).getByRole('button'));
    const input = screen.getByRole('textbox', { name: 'Tên danh sách' });
    expect(input).toHaveAttribute('maxLength', '60');
    await user.clear(input);
    await user.type(input, 'Tiệc cuối tuần{Enter}');

    expect(await screen.findByRole('heading', { level: 1, name: 'Tiệc cuối tuần' })).toBeInTheDocument();
    expect(saved).toBe('Tiệc cuối tuần');
  });

  it('saves the title on blur and ignores an empty title', async () => {
    let calls = 0;
    server.use(
      http.patch(`${BASE}/active`, () => {
        calls += 1;
        return HttpResponse.json(fullList);
      }),
    );
    const user = setup();

    // SL-01 has no rename icon: the title itself is the button
    await user.click(within(await screen.findByRole('heading', { level: 1 })).getByRole('button'));
    await user.clear(screen.getByRole('textbox', { name: 'Tên danh sách' }));
    await user.tab();

    expect(screen.getByRole('heading', { level: 1, name: 'Danh sách mua sắm 31/10' })).toBeInTheDocument();
    expect(calls).toBe(0);
  });

  it('archives the list after confirmation and shows the fresh list', async () => {
    server.use(
      http.post(`${BASE}/active/archive`, () =>
        HttpResponse.json(makeList({ id: 2, title: 'Danh sách mua sắm 01/11' }), { status: 201 }),
      ),
    );
    const user = setup();

    await user.click(await screen.findByRole('button', { name: 'Tùy chọn' }));
    await user.click(screen.getByRole('menuitem', { name: 'Lưu trữ danh sách' }));
    const dialog = screen.getByRole('dialog', { name: 'Lưu trữ “Danh sách mua sắm 31/10”?' });
    await user.click(within(dialog).getByRole('button', { name: 'Lưu trữ' }));

    expect(await screen.findByRole('heading', { level: 1, name: 'Danh sách mua sắm 01/11' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Danh sách đang trống' })).toBeInTheDocument();
  });

  it('links to the shopping history from the menu', async () => {
    const user = setup();

    await user.click(await screen.findByRole('button', { name: 'Tùy chọn' }));
    expect(screen.getByRole('menuitem', { name: 'Xem lịch sử' })).toHaveAttribute('href', '/shopping-list/history');
  });

  it('opens the item drawer with its provenance', async () => {
    server.use(http.get(`${BASE}/active/items/beef/provenance`, () => HttpResponse.json(beef.sources)));
    const user = setup();

    await user.click((await screen.findAllByRole('button', { name: 'Chi tiết: Thịt bò' }))[0]);

    const drawer = screen.getByRole('dialog', { name: 'Thịt bò' });
    expect(await within(drawer).findByText('Bò kho')).toBeInTheDocument();
  });

  it('shows a capacity error banner when the list is full', async () => {
    server.use(
      http.post(`${BASE}/active/items`, () =>
        HttpResponse.json({ status: 422 }, { status: 422, headers: { 'Content-Type': 'application/problem+json' } }),
      ),
    );
    const user = setup();

    await user.click((await screen.findAllByRole('button', { name: 'Thêm món' }))[0]);
    await user.type(screen.getByLabelText('Tên món'), 'Giấy bạc');
    await user.click(screen.getByRole('button', { name: 'Thêm vào danh sách' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Danh sách đã đủ 200 món');
  });

  it('offers a retry when the list cannot load', async () => {
    server.use(http.get(`${BASE}/active`, () => HttpResponse.error()));
    render(
      <MemoryRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <ChecklistScreen />
      </MemoryRouter>,
    );

    const retry = await screen.findByRole('button', { name: 'Thử lại' });
    server.use(http.get(`${BASE}/active`, () => HttpResponse.json(fullList)));
    await userEvent.click(retry);

    await waitFor(() => expect(screen.getAllByText('Thịt bò').length).toBeGreaterThan(0));
  });

  it('imports a week of the meal plan from the empty list, after its review', async () => {
    let body: unknown = null;
    let key: string | null = null;
    server.use(
      http.get(`${BASE}/active/import/meal-plan/preview`, ({ request }) =>
        HttpResponse.json({
          weekStart: new URL(request.url).searchParams.get('weekStart'),
          skippedUnavailable: 0,
          dishes: [
            {
              mealPlanItemId: 7,
              recipeId: 1,
              recipeTitle: 'Bò kho',
              baseServings: 2,
              servings: 2,
              ingredients: [{ ingredientId: 1, name: 'Thịt bò', quantity: 500, unit: 'g' }],
            },
          ],
        }),
      ),
      http.post(`${BASE}/active/import/meal-plan`, async ({ request }) => {
        body = await request.json();
        key = request.headers.get('Idempotency-Key');
        return HttpResponse.json(fullList);
      }),
    );
    const user = setup(makeList({ aisleGroups: [] }));

    await user.click((await screen.findAllByRole('button', { name: 'Nhập từ thực đơn tuần' }))[0]);
    expect(await screen.findByRole('checkbox', { name: 'Thịt bò' })).toBeChecked();
    await user.click(screen.getByRole('button', { name: 'Nhập nguyên liệu' }));

    expect((await screen.findAllByText('Thịt bò')).length).toBe(2);
    expect(body).toMatchObject({ mode: 'MERGE', excludedIngredientIds: [], servingOverrides: [] });
    expect(key).toMatch(/^[0-9a-f-]{36}$/);
  });

  it('explains an empty week and offers nothing to import', async () => {
    server.use(
      http.get(`${BASE}/active/import/meal-plan/preview`, () =>
        HttpResponse.json({ status: 422, code: 'EMPTY_MEAL_PLAN', detail: 'empty' }, { status: 422 }),
      ),
    );
    const user = setup(makeList({ aisleGroups: [] }));

    await user.click((await screen.findAllByRole('button', { name: 'Nhập từ thực đơn tuần' }))[0]);

    expect(await screen.findByText('Thực đơn tuần này chưa có món nào để đi chợ.')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Nhập nguyên liệu' })).toBeDisabled();
  });

  it('copies the list as text', async () => {
    const user = setup();
    const writeText = vi.spyOn(navigator.clipboard, 'writeText').mockResolvedValue(undefined);

    await user.click(await screen.findByRole('button', { name: 'Tùy chọn' }));
    await user.click(screen.getByRole('menuitem', { name: 'Sao chép' }));

    expect(writeText).toHaveBeenCalledWith(expect.stringContaining('Bò kho\n[ ] Thịt bò — 600 g'));
    expect(await screen.findByText(/Đã sao chép danh sách/)).toBeInTheDocument();
  });

  // three dishes of the weekly plan on Monday, Tuesday and Wednesday
  const planned = () => {
    const items = [0, 1, 2].map((n) =>
      makeItem({
        clientUuid: `i${n}`,
        displayName: `Nguyên liệu ${n}`,
        sources: [
          { sourceId: n, recipeId: n + 1, mealPlanItemId: n + 1, recipeTitleSnapshot: `Món ${n + 1}`, contributedQuantity: 1, unitName: 'g' },
        ],
      }),
    );
    return makeList({
      aisleGroups: [makeGroup(items)],
      recipeCovers: { '1': 'https://img/mon-1.jpg' },
      mealSlots: {
        '1': { date: '2026-12-14', dayOfWeek: 1, meal: 'LUNCH', servings: 2 },
        '2': { date: '2026-12-15', dayOfWeek: 2, meal: 'DINNER', servings: 2 },
        '3': { date: '2026-12-16', dayOfWeek: 3, meal: 'DINNER', servings: 2 },
      },
    });
  };

  it.each([[6, '6'], [4.5, '4,5']] as const)('shows imported %s servings over the current plan', async (count, label) => {
    const list = planned();
    list.aisleGroups[0].items[0].sources[0].scaledServings = count;
    setup(list);
    const monday = await screen.findByRole('region', { name: 'Thứ Hai' });
    expect(monday).toHaveTextContent(`Bữa trưa · ${label} người`);
    expect(screen.getByRole('region', { name: 'Thứ Ba' })).toHaveTextContent('Bữa tối · 2 người');
  });

  it('groups the dishes of the plan by day, with a tab per day and the recipe photo on its dish', async () => {
    const user = setup(planned());

    const monday = await screen.findByRole('region', { name: 'Thứ Hai' });
    const dish = within(monday).getByRole('region', { name: 'Món 1' });
    expect(dish.querySelector('img')).toHaveAttribute('src', 'https://img/mon-1.jpg');
    expect(screen.getByRole('region', { name: 'Thứ Ba' })).toBeInTheDocument();
    expect(screen.queryByRole('navigation', { name: /phân trang|trang/i })).not.toBeInTheDocument();

    await user.click(screen.getByRole('tab', { name: /T3/ }));
    expect(screen.queryByRole('region', { name: 'Thứ Hai' })).not.toBeInTheDocument();
    expect(within(screen.getByRole('region', { name: 'Thứ Ba' })).getByRole('region', { name: 'Món 2' })).toBeInTheDocument();
  });

  it('prints every day, not only the chosen tab', async () => {
    const user = setup(planned());
    await screen.findByRole('region', { name: 'Thứ Hai' });
    await user.click(screen.getByRole('tab', { name: /T3/ }));

    act(() => {
      window.dispatchEvent(new Event('beforeprint'));
    });
    expect(screen.getByRole('region', { name: 'Thứ Hai' })).toBeInTheDocument();
    expect(screen.getByRole('region', { name: 'Thứ Tư' })).toBeInTheDocument();
    act(() => {
      window.dispatchEvent(new Event('afterprint'));
    });
    expect(screen.queryByRole('region', { name: 'Thứ Hai' })).not.toBeInTheDocument();
  });
});
