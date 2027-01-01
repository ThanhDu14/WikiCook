import { useCallback, useEffect, useRef, useState } from 'react';
import type { ShoppingListItem } from '../services/types';

const UNDO_MS = 5000;

/**
 * Deleting with "Hoàn tác": the item is hidden at once and deleted 5 seconds later. `flush` deletes it now; call it
 * before anything that changes the whole list, which would otherwise still contain the item.
 */
export function useUndoDelete(deleteItem: (clientUuid: string) => Promise<unknown>) {
  const [hidden, setHidden] = useState<string[]>([]);
  const [removed, setRemoved] = useState<ShoppingListItem | null>(null);
  const waiting = useRef<{ item: ShoppingListItem; timer: number } | null>(null);
  const running = useRef<Promise<unknown>>();

  const show = (clientUuid: string) => setHidden((all) => all.filter((uuid) => uuid !== clientUuid));

  /** The item still waiting for its delete, taken out of the queue. */
  const take = () => {
    const item = waiting.current?.item;
    window.clearTimeout(waiting.current?.timer);
    waiting.current = null;
    setRemoved(null);
    return item;
  };

  const flush = useCallback(async () => {
    const item = take();
    if (item) {
      running.current = deleteItem(item.clientUuid)
        .catch((error: unknown) => {
          show(item.clientUuid);
          throw error;
        })
        .finally(() => {
          running.current = undefined;
        });
    }
    await running.current;
  }, [deleteItem]);

  // a failed delete is reported by useShoppingList
  const flushQuietly = useCallback(() => void flush().catch(() => undefined), [flush]);

  const remove = useCallback(
    (item: ShoppingListItem) => {
      flushQuietly();
      waiting.current = { item, timer: window.setTimeout(flushQuietly, UNDO_MS) };
      setHidden((all) => [...all, item.clientUuid]);
      setRemoved(item);
    },
    [flushQuietly],
  );

  const undo = useCallback(() => {
    const item = take();
    if (item) show(item.clientUuid);
  }, []);

  useEffect(() => flushQuietly, [flushQuietly]);

  return { hidden, removed, remove, undo, flush, flushQuietly };
}
