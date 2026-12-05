import { collectionsApi } from '../api/collectionsApi';
import type { SavedStatus } from '../types';

/**
 * The saved state of every recipe shown on the page, kept in memory only (FR-025: nothing about saved recipes is kept on
 * the device). Cards ask for their recipe in the same tick and one `GET /saved-recipes/status` answers all of them
 * (FR-006: one call per page of cards, not one per card).
 */
const cache = new Map<number, SavedStatus>();
const inflight = new Set<number>();
const wanted = new Set<number>();
const listeners = new Set<() => void>();
let timer: ReturnType<typeof setTimeout> | null = null;
const BATCH = 50;

function notify() {
  listeners.forEach((listener) => listener());
}

export function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function getStatus(recipeId: number): SavedStatus | undefined {
  return cache.get(recipeId);
}

export function setStatus(status: SavedStatus) {
  cache.set(status.recipeId, status);
  notify();
}

/** Forgets everything (sign-out, tests). */
export function clearSavedStore() {
  cache.clear();
  inflight.clear();
  wanted.clear();
  if (timer) clearTimeout(timer);
  timer = null;
  notify();
}

/** Asks for the state of a recipe unless it is known or already being fetched. */
export function requestStatus(recipeId: number) {
  if (cache.has(recipeId) || inflight.has(recipeId)) return;
  wanted.add(recipeId);
  timer ??= setTimeout(flush, 0);
}

async function flush() {
  timer = null;
  const ids = [...wanted];
  wanted.clear();
  for (let i = 0; i < ids.length; i += BATCH) {
    const chunk = ids.slice(i, i + BATCH);
    chunk.forEach((id) => inflight.add(id));
    try {
      const statuses = await collectionsApi.status(chunk);
      statuses.forEach((s) => cache.set(s.recipeId, s));
    } catch {
      // the icon stays in its unsaved look; the next page load asks again
    } finally {
      chunk.forEach((id) => inflight.delete(id));
    }
  }
  notify();
}
