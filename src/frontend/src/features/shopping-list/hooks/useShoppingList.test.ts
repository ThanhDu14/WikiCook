import { act, renderHook, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { makeGroup, makeItem, makeList } from '../test/fixtures';
import { useShoppingList } from './useShoppingList';

const BASE = '/api/v1/shopping-lists';

async function renderLoaded() {
  const hook = renderHook(() => useShoppingList());
  await waitFor(() => expect(hook.result.current.list).not.toBeNull());
  return hook;
}

describe('useShoppingList', () => {
  beforeEach(() => {
    localStorage.clear();
    server.use(http.get(`${BASE}/active`, () => HttpResponse.json(makeList())));
  });

  it('loads the active list on mount', async () => {
    const { result } = renderHook(() => useShoppingList());

    expect(result.current.loading).toBe(true);
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.list).toMatchObject({ id: 1, title: 'Danh sách mua sắm 31/10' });
    expect(result.current.error).toBeNull();
  });

  it('reports a load error', async () => {
    server.use(http.get(`${BASE}/active`, () => HttpResponse.error()));
    const { result } = renderHook(() => useShoppingList());

    await waitFor(() => expect(result.current.error).not.toBeNull());
    expect(result.current.list).toBeNull();
  });

  it('adds a custom item with a fresh clientUuid and the chosen aisle', async () => {
    let body: Record<string, unknown> = {};
    server.use(
      http.post(`${BASE}/active/items`, async ({ request }) => {
        body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json(makeList({ aisleGroups: [makeGroup([makeItem()])] }), { status: 201 });
      }),
    );
    const { result } = await renderLoaded();

    await act(() => result.current.addItem({ name: '  Nước mắm ', quantity: 1, unit: 'chai', aisleId: 4 }));

    expect(body).toMatchObject({ customName: 'Nước mắm', quantity: 1, unitName: 'chai', aisleCategoryId: 4 });
    expect(body.clientUuid).toMatch(/^[0-9a-f-]{36}$/);
    expect(result.current.list?.totalItems).toBe(1);
  });

  it('tells a server failure apart from a lost connection', async () => {
    server.use(
      http.post(`${BASE}/active/items`, () =>
        HttpResponse.json({ status: 500, title: 'Internal Server Error' }, { status: 500 }),
      ),
    );
    const { result } = await renderLoaded();

    await act(async () => {
      await expect(result.current.addItem({ name: 'Giấy bạc' })).rejects.toThrow();
    });

    expect(result.current.error).toMatch(/Máy chủ đang gặp sự cố/);
  });

  it('reports a 400 as invalid data, not as a lost connection', async () => {
    server.use(
      http.post(`${BASE}/active/items`, () =>
        HttpResponse.json({ status: 400, title: 'Bad Request' }, { status: 400 }),
      ),
    );
    const { result } = await renderLoaded();

    await act(async () => {
      await expect(result.current.addItem({ name: 'Giấy bạc' })).rejects.toThrow();
    });

    expect(result.current.error).toMatch(/không hợp lệ/);
  });

  it('turns the 422 capacity problem into a readable error and keeps the list', async () => {
    server.use(
      http.post(`${BASE}/active/items`, () =>
        HttpResponse.json(
          { status: 422, title: 'Shopping List Capacity Exceeded' },
          { status: 422, headers: { 'Content-Type': 'application/problem+json' } },
        ),
      ),
    );
    const { result } = await renderLoaded();

    await act(async () => {
      await expect(result.current.addItem({ name: 'Giấy bạc' })).rejects.toThrow();
    });

    expect(result.current.error).toMatch(/200 món/);
    expect(result.current.list).toMatchObject({ id: 1 });
  });

  it('renames the list', async () => {
    server.use(
      http.patch(`${BASE}/active`, async ({ request }) => {
        const { title } = (await request.json()) as { title: string };
        return HttpResponse.json(makeList({ title }));
      }),
    );
    const { result } = await renderLoaded();

    await act(() => result.current.rename('Tiệc cuối tuần'));

    expect(result.current.list?.title).toBe('Tiệc cuối tuần');
  });

  it('deletes an item and reloads the list', async () => {
    let deleted = false;
    server.use(
      http.delete(`${BASE}/active/items/item-1`, () => {
        deleted = true;
        return new HttpResponse(null, { status: 204 });
      }),
      http.get(`${BASE}/active`, () => HttpResponse.json(makeList({ title: deleted ? 'sau khi xóa' : 'trước' }))),
    );
    const { result } = await renderLoaded();

    await act(() => result.current.deleteItem('item-1'));

    expect(deleted).toBe(true);
    expect(result.current.list?.title).toBe('sau khi xóa');
  });

  it('treats a delete as done even when the refresh after it fails', async () => {
    const { result } = await renderLoaded();
    server.use(
      http.delete(`${BASE}/active/items/item-1`, () => new HttpResponse(null, { status: 204 })),
      http.get(`${BASE}/active`, () => HttpResponse.error()),
    );

    await act(() => result.current.deleteItem('item-1'));

    expect(result.current.error).toMatch(/Không kết nối được máy chủ/);
  });

  it('keeps a checked change locally while offline and retries it when online returns', async () => {
    const originalOnline = navigator.onLine;
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: false });
    let attempts = 0;
    server.use(
      http.get(`${BASE}/active`, () =>
        HttpResponse.json(makeList({ aisleGroups: [makeGroup([makeItem({ clientUuid: 'item-1', isChecked: false })])] })),
      ),
      http.patch(`${BASE}/active/items/item-1`, () => {
        attempts += 1;
        return attempts === 1
          ? HttpResponse.error()
          : HttpResponse.json(makeItem({ clientUuid: 'item-1', isChecked: true }));
      }),
    );
    const { result } = await renderLoaded();

    await act(() => result.current.setChecked('item-1', true));

    expect(result.current.list?.aisleGroups[0].items[0].isChecked).toBe(true);
    expect(result.current.error).toMatch(/sẽ đồng bộ khi có mạng/);

    Object.defineProperty(navigator, 'onLine', { configurable: true, value: true });
    await act(async () => {
      window.dispatchEvent(new Event('online'));
      await waitFor(() => expect(attempts).toBe(2));
    });

    expect(result.current.list?.aisleGroups[0].items[0].isChecked).toBe(true);
    expect(result.current.pendingChecked.size).toBe(0);
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: originalOnline });
  });

  it('adds a custom item locally while offline and syncs it (before checked updates) when online returns', async () => {
    const originalOnline = navigator.onLine;
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: false });
    const callOrder: string[] = [];
    let postedUuid: string | null = null;
    let postAttempts = 0;
    server.use(
      http.post(`${BASE}/active/items`, async ({ request }) => {
        postAttempts += 1;
        const body = (await request.json()) as { clientUuid: string; customName: string; quantity?: number; unitName?: string; aisleCategoryId?: number };
        if (postAttempts === 1) return HttpResponse.error();
        callOrder.push('add');
        postedUuid = body.clientUuid;
        return HttpResponse.json(
          makeList({
            aisleGroups: [
              makeGroup([
                makeItem({
                  clientUuid: body.clientUuid,
                  displayName: body.customName,
                  displayQuantity: body.quantity ?? null,
                  displayUnit: body.unitName ?? null,
                  aisleCategoryId: body.aisleCategoryId ?? 1,
                  isChecked: false,
                }),
              ]),
            ],
          }),
          { status: 201 },
        );
      }),
      http.patch(`${BASE}/active/items/:uuid`, ({ params }) => {
        if (!navigator.onLine) return HttpResponse.error();
        callOrder.push('check');
        return HttpResponse.json(makeItem({ clientUuid: String(params.uuid), isChecked: true }));
      }),
    );
    const { result } = await renderLoaded();

    await act(() => result.current.addItem({ name: 'Cà rốt', quantity: 2, unit: 'gói', aisleId: 1 }));

    const added = result.current.list?.aisleGroups.flatMap(g => g.items).find(i => i.displayName === 'Cà rốt');
    expect(added).toBeDefined();
    expect(added?.displayQuantity).toBe(2);
    expect(added?.displayUnit).toBe('gói');
    expect(result.current.list?.totalItems).toBe(1);
    expect(result.current.error).toMatch(/sẽ đồng bộ khi có mạng/);

    await act(() => result.current.setChecked(added!.clientUuid, true));
    expect(result.current.list?.aisleGroups[0].items[0].isChecked).toBe(true);

    Object.defineProperty(navigator, 'onLine', { configurable: true, value: true });
    await act(async () => {
      window.dispatchEvent(new Event('online'));
      await waitFor(() => expect(callOrder).toEqual(['add', 'check']));
    });

    expect(postedUuid).toBe(added?.clientUuid);
    expect(result.current.list?.aisleGroups[0].items[0].isChecked).toBe(true);
    expect(result.current.error).toBeNull();
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: originalOnline });
  });

  it('persists offline ticks and added items across a reload and syncs them when reopening online', async () => {
    const originalOnline = navigator.onLine;
    const synced: string[] = [];
    let offline = false;
    const initialList = makeList({
      aisleGroups: [makeGroup([makeItem({ clientUuid: 'existing-1', displayName: 'Hành lá', isChecked: false })])],
    });
    server.use(
      http.get(`${BASE}/active`, () => (offline ? HttpResponse.error() : HttpResponse.json(initialList))),
      http.post(`${BASE}/active/items`, async ({ request }) => {
        if (offline) return HttpResponse.error();
        const body = (await request.json()) as { clientUuid: string; customName: string; quantity?: number; unitName?: string; aisleCategoryId?: number };
        synced.push(`add:${body.customName}`);
        return HttpResponse.json(
          makeList({
            aisleGroups: [
              makeGroup([
                makeItem({ clientUuid: 'existing-1', displayName: 'Hành lá', isChecked: false }),
                makeItem({
                  clientUuid: body.clientUuid,
                  displayName: body.customName,
                  displayQuantity: body.quantity ?? null,
                  displayUnit: body.unitName ?? null,
                  aisleCategoryId: body.aisleCategoryId ?? 1,
                  isChecked: false,
                }),
              ]),
            ],
          }),
          { status: 201 },
        );
      }),
      http.patch(`${BASE}/active/items/:uuid`, ({ params }) => {
        if (offline) return HttpResponse.error();
        synced.push(`check:${String(params.uuid)}`);
        return HttpResponse.json(makeItem({ clientUuid: String(params.uuid), isChecked: true }));
      }),
    );

    try {
      // 1. Load online, then drop offline and make changes
      const firstMount = await renderLoaded();
      offline = true;
      Object.defineProperty(navigator, 'onLine', { configurable: true, value: false });

      await act(() => firstMount.result.current.setChecked('existing-1', true));
      await act(() => firstMount.result.current.addItem({ name: 'Cà chua', quantity: 3, unit: 'quả', aisleId: 1 }));
      firstMount.unmount();

      // 2. Reload while STILL offline: list, checked state, and added item are preserved from localStorage
      const offlineReload = await renderLoaded();
      const offlineItems = offlineReload.result.current.list?.aisleGroups.flatMap(g => g.items) ?? [];
      expect(offlineItems.find(i => i.clientUuid === 'existing-1')?.isChecked).toBe(true);
      expect(offlineItems.find(i => i.displayName === 'Cà chua')).toBeDefined();
      expect(offlineReload.result.current.error).toMatch(/sẽ đồng bộ khi có mạng/);
      offlineReload.unmount();

      // 3. Reopen while online: persisted queues flush automatically (add before check)
      offline = false;
      Object.defineProperty(navigator, 'onLine', { configurable: true, value: true });
      const onlineReload = await renderLoaded();
      await waitFor(() => expect(synced).toEqual(['add:Cà chua', 'check:existing-1']));
      const syncedItems = onlineReload.result.current.list?.aisleGroups.flatMap(g => g.items) ?? [];
      expect(syncedItems.find(i => i.clientUuid === 'existing-1')?.isChecked).toBe(true);
      expect(syncedItems.find(i => i.displayName === 'Cà chua')).toBeDefined();
      expect(onlineReload.result.current.error).toBeNull();
    } finally {
      Object.defineProperty(navigator, 'onLine', { configurable: true, value: originalOnline });
    }
  });

  it('keeps the existing online failure rollback behavior', async () => {
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: true });
    server.use(
      http.get(`${BASE}/active`, () =>
        HttpResponse.json(makeList({ aisleGroups: [makeGroup([makeItem({ clientUuid: 'item-1', isChecked: false })])] })),
      ),
      http.patch(`${BASE}/active/items/item-1`, () => HttpResponse.error()),
    );
    const { result } = await renderLoaded();

    await act(async () => {
      await expect(result.current.setChecked('item-1', true)).rejects.toThrow();
    });

    expect(result.current.list?.aisleGroups[0].items[0].isChecked).toBe(false);
    expect(result.current.error).toMatch(/Chưa lưu được trạng thái/);
  });

  it('archives into a fresh active list', async () => {
    server.use(http.post(`${BASE}/active/archive`, () => HttpResponse.json(makeList({ id: 2 }), { status: 201 })));
    const { result } = await renderLoaded();

    await act(() => result.current.archive());

    expect(result.current.list?.id).toBe(2);
  });

  it('restores an archived list as the active one', async () => {
    server.use(http.post(`${BASE}/7/restore`, () => HttpResponse.json(makeList({ id: 7, title: 'Đi chợ 20/10' }))));
    const { result } = await renderLoaded();

    await act(() => result.current.restore(7));

    expect(result.current.list).toMatchObject({ id: 7, title: 'Đi chợ 20/10' });
  });

  it('imports a recipe with the Idempotency-Key it is given and shows the merged list', async () => {
    let key: string | null = null;
    server.use(
      http.post(`${BASE}/active/import/recipe`, ({ request }) => {
        key = request.headers.get('Idempotency-Key');
        return HttpResponse.json(makeList({ aisleGroups: [makeGroup([makeItem({ displayName: 'Thịt bò' })])] }));
      }),
    );
    const { result } = await renderLoaded();

    await act(() =>
      result.current.importRecipe({ recipeId: 1, targetServings: 4, excludedIngredientIds: [] }, 'key-from-sheet'),
    );

    expect(key).toBe('key-from-sheet');
    expect(result.current.list?.aisleGroups[0].items[0].displayName).toBe('Thịt bò');
  });
});
