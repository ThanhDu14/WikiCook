import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError } from '@/shared/api/client';
import { shoppingListApi } from '../services/shoppingListApi';
import {
  AISLES,
  GENERAL_AISLE_ID,
  MAX_LIST_ITEMS,
  type CreateCustomItemRequest,
  type ImportMealPlanRequest,
  type ImportRecipeRequest,
  type ShoppingList,
  type ShoppingListItem,
} from '../services/types';

export interface NewCustomItem {
  name: string;
  quantity?: number;
  unit?: string;
  aisleId?: number;
}

const OFFLINE_STORAGE_KEY = 'wikicook_shopping_list_offline_v1';

interface OfflineShoppingState {
  list: ShoppingList | null;
  queuedAdds: CreateCustomItemRequest[];
  queuedChecks: [string, boolean][];
}

function readOfflineState(): OfflineShoppingState {
  const empty: OfflineShoppingState = { list: null, queuedAdds: [], queuedChecks: [] };
  if (typeof window === 'undefined' || !window.localStorage) return empty;
  try {
    const raw = window.localStorage.getItem(OFFLINE_STORAGE_KEY);
    if (!raw) return empty;
    const parsed = JSON.parse(raw) as Partial<OfflineShoppingState> | null;
    if (!parsed || typeof parsed !== 'object') return empty;
    const list =
      parsed.list &&
      typeof parsed.list === 'object' &&
      typeof parsed.list.id === 'number' &&
      Array.isArray(parsed.list.aisleGroups)
        ? (parsed.list as ShoppingList)
        : null;
    const queuedAdds = Array.isArray(parsed.queuedAdds)
      ? parsed.queuedAdds.filter(
          (entry): entry is CreateCustomItemRequest =>
            !!entry && typeof entry === 'object' && typeof entry.clientUuid === 'string' && typeof entry.customName === 'string',
        )
      : [];
    const queuedChecks = Array.isArray(parsed.queuedChecks)
      ? parsed.queuedChecks.filter(
          (entry): entry is [string, boolean] =>
            Array.isArray(entry) && entry.length === 2 && typeof entry[0] === 'string' && typeof entry[1] === 'boolean',
        )
      : [];
    return { list, queuedAdds, queuedChecks };
  } catch {
    return empty;
  }
}

function writeOfflineState(
  list: ShoppingList | null,
  queuedAdds: Map<string, CreateCustomItemRequest>,
  queuedChecks: Map<string, boolean>,
): void {
  if (typeof window === 'undefined' || !window.localStorage) return;
  try {
    const payload: OfflineShoppingState = {
      list,
      queuedAdds: Array.from(queuedAdds.values()),
      queuedChecks: Array.from(queuedChecks.entries()),
    };
    window.localStorage.setItem(OFFLINE_STORAGE_KEY, JSON.stringify(payload));
  } catch {
    // Ignore storage quota / private-mode write errors; in-memory state still works.
  }
}

function clearOfflineState(): void {
  if (typeof window === 'undefined' || !window.localStorage) return;
  try {
    window.localStorage.removeItem(OFFLINE_STORAGE_KEY);
  } catch {
    // Ignore storage errors.
  }
}

/** Maps a failure to a message: only a fetch that never got a response counts as "cannot connect". */
function describe(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.status === 422 && error.problem?.code === 'EMPTY_MEAL_PLAN') {
      return 'Thực đơn tuần này chưa có món nào để đi chợ.';
    }
    if (error.status === 422) return `Danh sách đã đủ ${MAX_LIST_ITEMS} món. Hãy dọn bớt trước khi thêm.`;
    if (error.status === 404) return 'Không tìm thấy danh sách hoặc món này nữa.';
    if (error.status >= 500) return 'Máy chủ đang gặp sự cố. Vui lòng thử lại sau.';
    return 'Dữ liệu gửi lên không hợp lệ. Vui lòng kiểm tra lại.';
  }
  return 'Không kết nối được máy chủ. Vui lòng thử lại.';
}

/** Update only this flag: concurrent item writes must not replace a newer whole-list snapshot. */
function withChecked(list: ShoppingList, clientUuid: string, checked: boolean): ShoppingList {
  const aisleGroups = list.aisleGroups.map(group => ({ ...group, items: group.items.map(item =>
    item.clientUuid === clientUuid ? { ...item, isChecked: checked } : item,
  ) }));
  return { ...list, aisleGroups, checkedItems: aisleGroups.flatMap(group => group.items).filter(item => item.isChecked && !item.isCleared).length };
}

function withAddedItem(list: ShoppingList, request: CreateCustomItemRequest): ShoppingList {
  const aisleId = request.aisleCategoryId ?? GENERAL_AISLE_ID;
  if (list.aisleGroups.some(group => group.items.some(item => item.clientUuid === request.clientUuid))) {
    return list;
  }
  const newItem: ShoppingListItem = {
    clientUuid: request.clientUuid,
    ingredientId: null,
    displayName: request.customName,
    displayQuantity: request.quantity ?? null,
    displayUnit: request.unitName ?? null,
    normalizedQuantity: null,
    normalizedUnit: null,
    aisleCategoryId: aisleId,
    isChecked: false,
    isCleared: false,
    isManuallyEdited: true,
    sourceRecipeCount: 0,
    sources: [],
  };
  const existingGroup = list.aisleGroups.some(group => group.aisleId === aisleId);
  const meta = AISLES.find(aisle => aisle.id === aisleId) ?? AISLES[AISLES.length - 1];
  const aisleGroups = existingGroup
    ? list.aisleGroups.map(group =>
        group.aisleId === aisleId ? { ...group, items: [...group.items, newItem] } : group,
      )
    : [
        ...list.aisleGroups,
        {
          aisleId: meta.id,
          aisleCode: meta.code,
          aisleName: meta.name,
          displayOrder: meta.id,
          items: [newItem],
        },
      ].sort((a, b) => a.displayOrder - b.displayOrder);
  const allItems = aisleGroups.flatMap(group => group.items);
  return {
    ...list,
    aisleGroups,
    totalItems: allItems.filter(item => !item.isCleared).length,
    checkedItems: allItems.filter(item => item.isChecked && !item.isCleared).length,
  };
}

function applyQueued(
  base: ShoppingList,
  queuedAdds: Map<string, CreateCustomItemRequest>,
  queuedChecks: Map<string, boolean>,
): ShoppingList {
  let merged = base;
  for (const pendingAdd of queuedAdds.values()) {
    merged = withAddedItem(merged, pendingAdd);
  }
  for (const [uuid, checked] of queuedChecks.entries()) {
    merged = withChecked(merged, uuid, checked);
  }
  return merged;
}

/** Active 040 list state for US1 (lifecycle, custom items) and US2 (recipe import). */
export function useShoppingList() {
  const [list, setList] = useState<ShoppingList | null>(null);
  const pendingRef = useRef(new Set<string>());
  const queuedRef = useRef(new Map<string, boolean>());
  const queuedAddsRef = useRef(new Map<string, CreateCustomItemRequest>());
  const flushingAddsRef = useRef(false);
  const listRef = useRef<ShoppingList | null>(null);
  const [pendingChecked, setPendingChecked] = useState<ReadonlySet<string>>(new Set());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const persist = useCallback((nextList: ShoppingList | null = listRef.current) => {
    writeOfflineState(nextList, queuedAddsRef.current, queuedRef.current);
  }, []);

  const syncChecked = useCallback(async (clientUuid: string, checked: boolean, listId: number) => {
    try {
      const saved = await shoppingListApi.setChecked(clientUuid, checked);
      queuedRef.current.delete(clientUuid);
      const next = listRef.current?.id === listId ? withChecked(listRef.current, clientUuid, saved.isChecked) : listRef.current;
      if (next) {
        listRef.current = next;
        persist(next);
      }
      setList(current => current?.id === listId ? withChecked(current, clientUuid, saved.isChecked) : current);
      return true;
    } catch (e) {
      if (!navigator.onLine) {
        queuedRef.current.set(clientUuid, checked);
        persist();
        setError('Đã cập nhật trên thiết bị; sẽ đồng bộ khi có mạng.');
        return false;
      }
      throw e;
    }
  }, [persist]);

  const retryQueued = useCallback(async () => {
    const current = listRef.current;
    if (!current || (queuedAddsRef.current.size === 0 && queuedRef.current.size === 0)) return;
    if (queuedAddsRef.current.size > 0 && !flushingAddsRef.current) {
      flushingAddsRef.current = true;
      try {
        let hadAddError = false;
        for (const [clientUuid, request] of Array.from(queuedAddsRef.current.entries())) {
          try {
            const saved = await shoppingListApi.addCustomItem(request);
            queuedAddsRef.current.delete(clientUuid);
            if (listRef.current?.id === current.id) {
              const merged = applyQueued(saved, queuedAddsRef.current, queuedRef.current);
              listRef.current = merged;
              setList(merged);
              persist(merged);
            }
          } catch (e) {
            hadAddError = true;
            if (!navigator.onLine) {
              persist();
              setError('Đã thêm trên thiết bị; sẽ đồng bộ khi có mạng.');
              return;
            }
            setError(`Chưa đồng bộ được món mới. ${describe(e)}`);
          }
        }
        if (!hadAddError && queuedAddsRef.current.size === 0 && queuedRef.current.size === 0) {
          setError(null);
        }
      } finally {
        flushingAddsRef.current = false;
      }
    }

    const latest = listRef.current;
    if (!latest || queuedRef.current.size === 0) return;
    for (const [clientUuid, checked] of Array.from(queuedRef.current.entries())) {
      if (pendingRef.current.has(clientUuid)) continue;
      pendingRef.current.add(clientUuid);
      setPendingChecked(new Set(pendingRef.current));
      void syncChecked(clientUuid, checked, latest.id)
        .then((ok) => {
          if (ok && queuedAddsRef.current.size === 0 && queuedRef.current.size === 0) {
            setError(null);
          }
        })
        .catch((e) => setError(`Chưa đồng bộ được trạng thái đã mua. ${describe(e)}`))
        .finally(() => {
          pendingRef.current.delete(clientUuid);
          setPendingChecked(new Set(pendingRef.current));
        });
    }
  }, [persist, syncChecked]);

  const reload = useCallback(async () => {
    try {
      const next = await shoppingListApi.getActive();
      const merged = applyQueued(next, queuedAddsRef.current, queuedRef.current);
      listRef.current = merged;
      setList(merged);
      persist(merged);
      setError(null);
    } catch (e) {
      setError(describe(e));
    } finally {
      setLoading(false);
    }
  }, [persist]);

  useEffect(() => {
    listRef.current = list;
  }, [list]);

  useEffect(() => {
    let active = true;
    const stored = readOfflineState();
    queuedRef.current = new Map(stored.queuedChecks);
    queuedAddsRef.current = new Map(stored.queuedAdds.map(item => [item.clientUuid, item]));
    const cachedList = stored.list;
    shoppingListApi
      .getActive()
      .then(
        (next) => {
          if (!active) return;
          if (cachedList && cachedList.id !== next.id) {
            queuedAddsRef.current.clear();
            queuedRef.current.clear();
          }
          const merged = applyQueued(next, queuedAddsRef.current, queuedRef.current);
          listRef.current = merged;
          setList(merged);
          persist(merged);
          if (navigator.onLine && (queuedAddsRef.current.size > 0 || queuedRef.current.size > 0)) {
            void retryQueued();
          }
        },
        (e: unknown) => {
          if (!active) return;
          if (e instanceof ApiError && e.status === 401) {
            queuedAddsRef.current.clear();
            queuedRef.current.clear();
            clearOfflineState();
            setError(describe(e));
            return;
          }
          if (!navigator.onLine && cachedList) {
            const restored = applyQueued(cachedList, queuedAddsRef.current, queuedRef.current);
            listRef.current = restored;
            setList(restored);
            persist(restored);
            setError(
              queuedAddsRef.current.size > 0 || queuedRef.current.size > 0
                ? 'Đang ngoại tuyến - Đã lưu thay đổi trên thiết bị; sẽ đồng bộ khi có mạng.'
                : 'Đang ngoại tuyến - Dữ liệu được lưu trên máy.',
            );
            return;
          }
          setError(describe(e));
        },
      )
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [persist, retryQueued]);

  useEffect(() => {
    const onOnline = () => {
      void retryQueued();
    };
    window.addEventListener('online', onOnline);
    return () => window.removeEventListener('online', onOnline);
  }, [retryQueued]);

  /** Runs a mutation that answers with the new list; failures set `error` and re-throw so dialogs can stay open. */
  const mutate = useCallback(async (call: () => Promise<ShoppingList>) => {
    try {
      const next = await call();
      if (listRef.current && next.id !== listRef.current.id) {
        queuedAddsRef.current.clear();
        queuedRef.current.clear();
      }
      listRef.current = next;
      setList(next);
      persist(next);
      setError(null);
      return next;
    } catch (e) {
      setError(describe(e));
      throw e;
    }
  }, [persist]);

  const setChecked = useCallback(async (clientUuid: string, checked: boolean) => {
    const previous = list?.aisleGroups.flatMap(group => group.items).find(item => item.clientUuid === clientUuid);
    if (!list || !previous || pendingRef.current.has(clientUuid)) return;
    const listId = list.id;
    pendingRef.current.add(clientUuid);
    setPendingChecked(new Set(pendingRef.current));
    const applyFlag = (value: boolean) => {
      const updated = listRef.current?.id === listId ? withChecked(listRef.current, clientUuid, value) : null;
      if (updated) listRef.current = updated;
      setList(current => current?.id === listId ? withChecked(current, clientUuid, value) : current);
    };
    applyFlag(checked);
    setError(null);
    try {
      const synced = await syncChecked(clientUuid, checked, listId);
      if (!synced) return;
    } catch (e) {
      applyFlag(previous.isChecked);
      setError(`Chưa lưu được trạng thái đã mua. ${describe(e)}`);
      throw e;
    } finally {
      pendingRef.current.delete(clientUuid);
      setPendingChecked(new Set(pendingRef.current));
    }
  }, [list, syncChecked]);

  const rename = useCallback((title: string) => mutate(() => shoppingListApi.rename(title)), [mutate]);

  const addItem = useCallback(
    async ({ name, quantity, unit, aisleId }: NewCustomItem) => {
      const request: CreateCustomItemRequest = {
        clientUuid: crypto.randomUUID(),
        customName: name.trim(),
        quantity,
        unitName: unit?.trim() || undefined,
        aisleCategoryId: aisleId ?? GENERAL_AISLE_ID,
      };
      try {
        const next = await shoppingListApi.addCustomItem(request);
        listRef.current = next;
        setList(next);
        persist(next);
        setError(null);
        return next;
      } catch (e) {
        const current = listRef.current;
        if (!navigator.onLine && current) {
          const next = withAddedItem(current, request);
          queuedAddsRef.current.set(request.clientUuid, request);
          listRef.current = next;
          setList(next);
          persist(next);
          setError('Đã thêm trên thiết bị; sẽ đồng bộ khi có mạng.');
          return next;
        }
        setError(describe(e));
        throw e;
      }
    },
    [persist],
  );

  /**
   * Rejects only when the DELETE itself fails. A failed refresh afterwards just sets `error`,
   * so the caller does not report a successful delete as failed.
   */
  const deleteItem = useCallback(
    async (clientUuid: string) => {
      try {
        await shoppingListApi.deleteItem(clientUuid);
      } catch (e) {
        setError(describe(e));
        throw e;
      }
      await reload();
    },
    [reload],
  );

  const archive = useCallback(() => mutate(() => shoppingListApi.archive()), [mutate]);

  const restore = useCallback((id: number) => mutate(() => shoppingListApi.restore(id)), [mutate]);

  /** The caller owns `idempotencyKey` so a retry of the same confirm reuses it (contracts/integration.md 3.1). */
  const importRecipe = useCallback(
    (request: ImportRecipeRequest, idempotencyKey: string) =>
      mutate(() => shoppingListApi.importRecipe(request, idempotencyKey)),
    [mutate],
  );

  /** As importRecipe: the dialog keeps one key per request so its retry is recognised as a repeat (FR-004). */
  const importMealPlan = useCallback(
    (request: ImportMealPlanRequest, idempotencyKey: string) =>
      mutate(() => shoppingListApi.importMealPlan(request, idempotencyKey)),
    [mutate],
  );

  return { list, loading, error, pendingChecked, setChecked, reload, rename, addItem, deleteItem, archive, restore, importRecipe, importMealPlan };
}
