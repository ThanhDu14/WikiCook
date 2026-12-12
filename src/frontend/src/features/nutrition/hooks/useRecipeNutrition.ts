import { useCallback, useSyncExternalStore } from 'react';
import { nutritionApi } from '../api/nutritionApi';
import type { RecipeNutrition } from '../types';

/** While `CALCULATING`, ask again every 15 s for at most 5 minutes (NFR-001, research R17). */
export const POLL_INTERVAL_MS = 15_000;
export const POLL_LIMIT_MS = 5 * 60_000;

export interface NutritionSnapshot {
  /** The last answer that arrived; kept when a later request fails (edge case "offline"). */
  data: RecipeNutrition | null;
  /** The first request has ended, well or not. */
  loaded: boolean;
}

interface Entry {
  snapshot: NutritionSnapshot;
  listeners: Set<() => void>;
  timer?: ReturnType<typeof setTimeout>;
  startedAt: number;
  closed: boolean;
}

const INITIAL: NutritionSnapshot = { data: null, loaded: false };

/**
 * One request and one poller per recipe, shared by every component that shows it (the block and the AI labels of the
 * same page), dropped when the last of them unmounts, which also stops the polling.
 */
const entries = new Map<number, Entry>();

function publish(entry: Entry, snapshot: NutritionSnapshot) {
  entry.snapshot = snapshot;
  entry.listeners.forEach((listener) => listener());
}

function load(recipeId: number, entry: Entry) {
  nutritionApi.getNutrition(recipeId).then(
    (data) => {
      if (!entry.closed) publish(entry, { data, loaded: true });
    },
    () => {
      // keep what was shown; a first failure shows "no data", never a technical error
      if (!entry.closed && !entry.snapshot.loaded) publish(entry, { ...entry.snapshot, loaded: true });
    },
  ).finally(() => {
    if (entry.closed || entry.snapshot.data?.state !== 'CALCULATING') return;
    if (Date.now() + POLL_INTERVAL_MS - entry.startedAt > POLL_LIMIT_MS) return;
    entry.timer = setTimeout(() => load(recipeId, entry), POLL_INTERVAL_MS);
  });
}

function subscribe(recipeId: number, listener: () => void): () => void {
  let entry = entries.get(recipeId);
  if (!entry) {
    entry = { snapshot: INITIAL, listeners: new Set(), startedAt: Date.now(), closed: false };
    entries.set(recipeId, entry);
    load(recipeId, entry);
  }
  const current = entry;
  current.listeners.add(listener);
  return () => {
    current.listeners.delete(listener);
    if (current.listeners.size === 0) {
      current.closed = true;
      clearTimeout(current.timer);
      entries.delete(recipeId);
    }
  };
}

/** The stored estimate of a recipe, read from our backend only (FR-003, FR-007). */
export function useRecipeNutrition(recipeId: number): NutritionSnapshot {
  const subscribeToRecipe = useCallback((listener: () => void) => subscribe(recipeId, listener), [recipeId]);
  const snapshot = useCallback(() => entries.get(recipeId)?.snapshot ?? INITIAL, [recipeId]);
  return useSyncExternalStore(subscribeToRecipe, snapshot, snapshot);
}
