import { useCallback, useMemo, useSyncExternalStore } from 'react';
import { MAX_DISHES, type DraftChange, type DraftItem, type PickerResult } from '@/features/meal-planner/types';
import type { AlternativeOption, ConfirmRequest, DraftResponse, DraftResponseItem, GenerateRequest, ItemSource, SlotKey } from '../types';

/** A draft as edited so far, and the request it came from ("Tạo lại", servings of a picked dish). */
interface StoredDraft {
  draft: DraftResponse;
  request: GenerateRequest | null;
}

/**
 * The unsaved drafts, one per week, in memory only (research R13): never in localStorage, sessionStorage or the
 * server; a reload loses them. Shared so the "Tạo bằng AI" button (in the week header) and the calendar of the page
 * see the same draft.
 */
const drafts = new Map<string, StoredDraft>();
const listeners = new Set<() => void>();

function emit() {
  listeners.forEach((listener) => listener());
}

/** Calls `listener` on every change of any draft. */
export function subscribeAiDrafts(listener: () => void) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

/** Drops every draft (tests, sign-out). */
export function clearAllAiDrafts() {
  drafts.clear();
  emit();
}

/** Whether `weekStart` has a draft now (read outside React, e.g. by the leave guard while navigating). */
export function hasAiDraft(weekStart: string): boolean {
  return drafts.has(weekStart);
}

/** Drops the draft of `weekStart`. */
export function clearAiDraft(weekStart: string) {
  if (drafts.delete(weekStart)) emit();
}

/**
 * The generated entry of a meal (a dish or "Chọn món", at most one, US1) is known by its meal; a dish the user added
 * next to it by its own `addedId`, which stays the same when it moves.
 */
const keyOf = (entry: SlotKey & { addedId?: number }) =>
  entry.addedId === undefined ? `${entry.day}:${entry.meal}` : `added:${entry.addedId}`;
const sameMeal = (a: SlotKey, b: SlotKey) => a.day === b.day && a.meal === b.meal;

let nextAddedId = 1;

/** The dish of a draft key, or undefined for a "Chọn món" meal. */
export function draftDish(draft: DraftResponse, key: string): DraftResponseItem | undefined {
  return draft.items.find((item) => keyOf(item) === key);
}

/** The meal a draft key stands for now, or null when the draft no longer has it. */
export function draftSlot(draft: DraftResponse, key: string): SlotKey | null {
  const entry = draftDish(draft, key) ?? draft.chooseSlots.find((slot) => keyOf(slot) === key);
  return entry ? { day: entry.day, meal: entry.meal } : null;
}

/** The draft as dishes for `WeekGrid` / `DayView` of 030: dishes labelled AI, Auto or picked, then the "Chọn món" meals. */
export function toDraftItems(draft: DraftResponse): DraftItem[] {
  const dishes = draft.items.map<DraftItem>((item) => ({
    key: keyOf(item),
    day: item.day,
    meal: item.meal,
    recipeId: item.recipeId,
    recipeName: item.recipeName,
    coverImageUrl: item.coverImageUrl ?? null,
    totalTimeMinutes: item.totalTimeMinutes ?? null,
    servings: item.servings ?? null,
    source: item.source,
  }));
  const choose = draft.chooseSlots.map<DraftItem>((slot) => ({
    key: keyOf(slot),
    day: slot.day,
    meal: slot.meal,
    recipeId: null,
    source: draft.mode,
  }));
  return [...dishes, ...choose];
}

/** The body of `POST …/confirm`: the dishes as they are now; "Chọn món" meals left empty are not sent (FR-018). */
export function toConfirmRequest(draft: DraftResponse): ConfirmRequest {
  return {
    requestId: draft.requestId,
    items: draft.items.map((item) => ({ day: item.day, meal: item.meal, recipeId: item.recipeId, servings: item.servings ?? null, source: item.source })),
  };
}

/**
 * Moves an entry to the meal `to`. A generated one trades places with the generated entry there (dish or "Chọn món");
 * an added dish goes alone, to the end of the meal, or fills its "Chọn món".
 */
function move(draft: DraftResponse, key: string, to: SlotKey): DraftResponse {
  const from = draftSlot(draft, key);
  if (!from || sameMeal(from, to)) return draft;
  const dish = draftDish(draft, key);
  if (dish?.addedId !== undefined) return append(remove(draft, key), { ...dish, day: to.day, meal: to.meal });
  const swap = (slot: SlotKey): SlotKey => (sameMeal(slot, from) ? to : sameMeal(slot, to) ? from : slot);
  return {
    ...draft,
    items: draft.items.map((item) => (item.addedId === undefined ? { ...item, ...swap(item) } : item)),
    chooseSlots: draft.chooseSlots.map(swap),
  };
}

function remove(draft: DraftResponse, key: string): DraftResponse {
  return {
    ...draft,
    items: draft.items.filter((item) => keyOf(item) !== key),
    chooseSlots: draft.chooseSlots.filter((slot) => keyOf(slot) !== key),
  };
}

/** Puts `dish` after the dishes of its meal, or in its "Chọn món"; a full meal takes nothing more (030 FR-004). */
function append(draft: DraftResponse, dish: DraftResponseItem): DraftResponse {
  if (draft.chooseSlots.some((slot) => sameMeal(slot, dish))) {
    return put(draft, { ...dish, addedId: undefined });
  }
  if (draft.items.filter((item) => sameMeal(item, dish)).length >= MAX_DISHES) return draft;
  return { ...draft, items: [...draft.items, { ...dish, addedId: dish.addedId ?? nextAddedId++ }] };
}

/** The swaps sent with the draft for `slot` (FR-039); as sent, not ranked again after a change. */
export function alternativesFor(draft: DraftResponse, slot: SlotKey): AlternativeOption[] {
  return draft.alternatives?.find((a) => sameMeal(a, slot))?.options ?? [];
}

/** The draft's servings: those of the generation, else those of the dish at `key` (FR-040). */
function servingsAt(stored: StoredDraft, key?: string): number | null {
  if (stored.request) return stored.request.constraints.servings;
  return (key ? draftDish(stored.draft, key)?.servings : null) ?? null;
}

/** Puts `dish` in the place of the entry with the same key: the dish there or its "Chọn món". */
function put(draft: DraftResponse, dish: DraftResponseItem): DraftResponse {
  const key = keyOf(dish);
  const index = draft.items.findIndex((item) => keyOf(item) === key);
  return {
    ...draft,
    items: index >= 0 ? draft.items.map((item, i) => (i === index ? dish : item)) : [...draft.items, dish],
    chooseSlots: draft.chooseSlots.filter((slot) => keyOf(slot) !== key),
  };
}

/** A dish of the picker for `at`: `MANUAL`, or `AI` when it came from "Gợi ý cho bạn" (FR-038). */
function fromPicker(at: SlotKey, recipe: PickerResult, servings: number | null, source: ItemSource): DraftResponseItem {
  return {
    day: at.day,
    meal: at.meal,
    recipeId: recipe.recipeId,
    recipeName: recipe.title,
    coverImageUrl: recipe.coverImageUrl ?? null,
    totalTimeMinutes: recipe.totalTimeMinutes ?? null,
    servings,
    source,
  };
}

/** Where a replacing dish goes: the meal of `key`, keeping the id of an added dish. */
function placeOf(draft: DraftResponse, key: string): (SlotKey & { addedId?: number }) | null {
  const slot = draftSlot(draft, key);
  if (!slot) return null;
  const addedId = draftDish(draft, key)?.addedId;
  return addedId === undefined ? slot : { ...slot, addedId };
}

function place(stored: StoredDraft, key: string, recipe: PickerResult, source: ItemSource): DraftResponse {
  const at = placeOf(stored.draft, key);
  return at ? put(stored.draft, { ...fromPicker(at, recipe, servingsAt(stored, key), source), ...at }) : stored.draft;
}

/** One of the draft's alternatives at `key`, labelled like the draft: AI, or Auto for a backup draft (FR-039). */
function swap(stored: StoredDraft, key: string, option: AlternativeOption): DraftResponse {
  const at = placeOf(stored.draft, key);
  if (!at) return stored.draft;
  return put(stored.draft, {
    ...at,
    recipeId: option.recipeId,
    recipeName: option.recipeName,
    coverImageUrl: option.coverImageUrl ?? null,
    totalTimeMinutes: option.totalTimeMinutes ?? null,
    servings: servingsAt(stored, key),
    source: stored.draft.mode,
    dietType: option.dietType,
  });
}

const NONE: DraftItem[] = [];

/**
 * The draft of `weekStart` (T044, T053): `setDraft` after a generation (a new one replaces the old, US2-5), `change`
 * for a move or removal from the calendar, `add` for one more dish in a meal, `place` for a dish chosen in the picker
 * instead of another, `swap` for one of the draft's alternatives, `clear` for "Bỏ nháp". Nothing here calls the server (FR-017, SC-010).
 */
export function useAiDraft(weekStart: string) {
  const stored = useSyncExternalStore(subscribeAiDrafts, () => drafts.get(weekStart) ?? null);
  const draft = stored?.draft ?? null;
  const draftItems = useMemo(() => (draft ? toDraftItems(draft) : NONE), [draft]);

  const update = useCallback(
    (edit: (current: StoredDraft) => DraftResponse) => {
      const current = drafts.get(weekStart);
      if (!current) return;
      drafts.set(weekStart, { ...current, draft: edit(current) });
      emit();
    },
    [weekStart],
  );

  const setDraft = useCallback(
    (next: DraftResponse, request: GenerateRequest | null = null) => {
      drafts.set(weekStart, { draft: next, request });
      emit();
    },
    [weekStart],
  );
  const clear = useCallback(() => clearAiDraft(weekStart), [weekStart]);

  /** Move and remove; "replace" and "choose" open the picker, which then calls `place`. */
  const change = useCallback(
    (c: DraftChange) => {
      if (c.type === 'move') update(({ draft: d }) => move(d, c.key, c.to));
      else if (c.type === 'remove') update(({ draft: d }) => remove(d, c.key));
    },
    [update],
  );
  const placeDish = useCallback(
    (key: string, recipe: PickerResult, source: ItemSource = 'MANUAL') => update((s) => place(s, key, recipe, source)),
    [update],
  );
  /** "Thêm món" while the draft is open: saved with it, so confirming does not find the meal taken (FR-018, FR-019). */
  const add = useCallback(
    (at: SlotKey, recipe: PickerResult, source: ItemSource = 'MANUAL') =>
      update((s) => append(s.draft, fromPicker(at, recipe, servingsAt(s), source))),
    [update],
  );
  const swapDish = useCallback((key: string, option: AlternativeOption) => update((s) => swap(s, key, option)), [update]);

  return { draft, request: stored?.request ?? null, draftItems, setDraft, clear, change, add, place: placeDish, swap: swapDish };
}
