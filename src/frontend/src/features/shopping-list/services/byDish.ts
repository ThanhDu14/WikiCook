import type { ShoppingList, ShoppingListItem } from './types';

/** An ingredient as one section shows it: the quantity is that section's share (the whole item for "Dùng chung"). */
export interface DishEntry {
  item: ShoppingListItem;
  quantity: number | null;
  unit: string | null;
}

export interface DishSection {
  key: string;
  kind: 'shared' | 'dish' | 'custom';
  title: string;
  /** How many planner slots cook this dish this week ("Bánh bò ×2"); 1 for the other kinds. */
  times: number;
  /** The recipe's cover photo, when it has one (dish sections only). */
  coverUrl?: string;
  entries: DishEntry[];
}

/** An ingredient needed by this many dishes or more is listed once, in "Dùng chung nhiều món". */
export const SHARED_MIN_DISHES = 3;

/** Countable units, rounded up to a whole number as the backend does (040 FR-007, UnitConversionService). */
const DISCRETE_UNITS = new Set([
  'quả', 'trứng', 'củ', 'lon', 'gói', 'bó', 'hộp', 'miếng', 'trái', 'cây', 'lát', 'bắp', 'tép', 'nhánh',
]);

type Source = ShoppingListItem['sources'][number];

interface DishDraft extends DishSection {
  slots: Set<number>;
  /** The dish's share of the items listed in "Dùng chung", shown under the dish only when it has nothing else. */
  sharedShares: DishEntry[];
  /** When its first own ingredient was met: dishes keep the order of first appearance. */
  order: number;
}

function dishKey(recipeId: number | null, title: string | null): string {
  return recipeId != null ? `r${recipeId}` : `t${title ?? ''}`;
}

function total(item: ShoppingListItem): DishEntry {
  return { item, quantity: item.displayQuantity, unit: item.displayUnit };
}

/**
 * Regroups the aisle-ordered list by dish (design 2026-11-24): staples used by {@link SHARED_MIN_DISHES} dishes or
 * more first, then one section per dish in order of first appearance, then the items the user typed in.
 *
 * Every item is listed once, so no amount is ever counted twice. An item of two dishes is split between them when
 * each share can be worked out; otherwise (amounts in different units, or a quantity the user typed, which no longer
 * splits by dish) it is listed once with its total under "Dùng chung". A dish whose every ingredient ended up there
 * still gets its section, showing its share of those ingredients, so no planned dish vanishes from the list.
 */
export function groupByDish(list: ShoppingList): DishSection[] {
  const shared: DishEntry[] = [];
  const custom: DishEntry[] = [];
  const dishes = new Map<string, DishDraft>();
  let seen = 0;
  const addOwn = (dish: DishDraft, entry: DishEntry) => {
    if (dish.entries.length === 0) dish.order = seen++;
    dish.entries.push(entry);
  };

  const dishFor = (key: string, sources: Source[]): DishDraft => {
    let dish = dishes.get(key);
    if (!dish) {
      const recipeId = sources[0].recipeId;
      dish = {
        key,
        kind: 'dish',
        title: sources[0].recipeTitleSnapshot ?? 'Món ăn',
        times: 1,
        coverUrl: recipeId != null ? list.recipeCovers?.[String(recipeId)] : undefined,
        entries: [],
        slots: new Set(),
        sharedShares: [],
        order: Number.POSITIVE_INFINITY,
      };
      dishes.set(key, dish);
    }
    sources.forEach((s) => s.mealPlanItemId != null && dish.slots.add(s.mealPlanItemId));
    dish.times = Math.max(1, dish.slots.size);
    return dish;
  };

  for (const item of list.aisleGroups.flatMap((g) => g.items)) {
    const byDish = new Map<string, Source[]>();
    for (const source of item.sources) {
      const key = dishKey(source.recipeId, source.recipeTitleSnapshot);
      byDish.set(key, [...(byDish.get(key) ?? []), source]);
    }
    if (byDish.size === 0) {
      custom.push(total(item));
      continue;
    }
    if (byDish.size === 1) {
      const [[key, sources]] = byDish;
      addOwn(dishFor(key, sources), total(item));
      continue;
    }
    const shares = item.isManuallyEdited ? null : [...byDish].map(([key, sources]) => ({ key, sources, share: share(item, sources) }));
    if (byDish.size >= SHARED_MIN_DISHES || !shares || shares.some((s) => s.share == null)) {
      shared.push(total(item));
      for (const [key, sources] of byDish) {
        const own = shares?.find((s) => s.key === key)?.share;
        dishFor(key, sources).sharedShares.push(own ?? { item, quantity: null, unit: null });
      }
      continue;
    }
    for (const { key, sources, share: own } of shares) {
      addOwn(dishFor(key, sources), own!);
    }
  }

  const sections: DishSection[] = [];
  if (shared.length) sections.push({ key: 'shared', kind: 'shared', title: 'Dùng chung nhiều món', times: 1, entries: shared });
  // dishes with ingredients of their own in order of first appearance, then those made only of shared ones
  for (const dish of [...dishes.values()].sort((a, b) => a.order - b.order)) {
    const { key, kind, title, times, coverUrl } = dish;
    const entries = dish.entries.length ? dish.entries : dish.sharedShares;
    sections.push({ key, kind, title, times, entries, ...(coverUrl ? { coverUrl } : {}) });
  }
  if (custom.length) sections.push({ key: 'custom', kind: 'custom', title: 'Món tự thêm', times: 1, entries: custom });
  return sections;
}

/**
 * The part of an item one dish needs: its sources summed, in a unit people buy in (g ↔ kg, ml ↔ l) and rounded up
 * for a countable unit. {@code null} when the sources are in different units, so no share can be given.
 */
export function share(item: ShoppingListItem, sources: Source[]): DishEntry | null {
  const unit = sources[0].unitName;
  if (sources.some((s) => s.unitName !== unit)) return null;
  if (sources.every((s) => s.contributedQuantity == null)) return { item, quantity: null, unit };
  const sum = sources.reduce((acc, s) => acc + (s.contributedQuantity ?? 0), 0);
  return { item, ...normalize(sum, unit) };
}

const round2 = (n: number) => Math.round(n * 100) / 100;

/** The same normalisation as the backend's UnitConversionService.normalizeQuantityAndUnit. */
export function normalize(quantity: number, unit: string | null): { quantity: number; unit: string | null } {
  const u = unit?.trim().toLowerCase() ?? '';
  if (DISCRETE_UNITS.has(u)) return { quantity: Math.max(quantity > 0 ? 1 : 0, Math.ceil(quantity - 1e-9)), unit };
  if (['g', 'gram', 'gr'].includes(u)) return quantity >= 1000 ? { quantity: round2(quantity / 1000), unit: 'kg' } : { quantity: round2(quantity), unit: 'g' };
  if (['kg', 'kilogram'].includes(u)) return quantity > 0 && quantity < 1 ? { quantity: round2(quantity * 1000), unit: 'g' } : { quantity: round2(quantity), unit: 'kg' };
  if (['ml', 'mililit', 'milliliter'].includes(u)) return quantity >= 1000 ? { quantity: round2(quantity / 1000), unit: 'l' } : { quantity: round2(quantity), unit: 'ml' };
  if (['l', 'lit', 'lít', 'liter'].includes(u)) return quantity > 0 && quantity < 1 ? { quantity: round2(quantity * 1000), unit: 'ml' } : { quantity: round2(quantity), unit: 'l' };
  return { quantity: round2(quantity), unit };
}

/** Dish sections shown per page of the list. */
export const SECTIONS_PER_PAGE = 6;
