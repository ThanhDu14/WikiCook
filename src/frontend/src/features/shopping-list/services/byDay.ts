import { share, type DishEntry } from './byDish';
import type { MealSlot, ShoppingList, ShoppingListItem } from './types';

type Source = ShoppingListItem['sources'][number];

/** One ingredient of one dish: that dish's own amount, and how many other dishes need the same item. */
export interface PlanEntry extends DishEntry {
  sharedWith: number;
}

/** One dish as it is cooked: a slot of the weekly plan, a recipe added on its own, or the items typed in. */
export interface PlanDish {
  key: string;
  title: string;
  coverUrl?: string;
  meal?: MealSlot['meal'];
  servings?: number;
  entries: PlanEntry[];
}

/** A tab of the list: a day of the week, the dishes added on their own, or the items typed in. */
export interface PlanGroup {
  key: string;
  kind: 'day' | 'single' | 'custom';
  /** "Thứ Hai" … "Chủ nhật", "Món lẻ", "Đồ tự thêm" */
  label: string;
  /** "16/12" for a day */
  dateLabel?: string;
  dishes: PlanDish[];
}

const DAY_NAMES = ['', 'Thứ Hai', 'Thứ Ba', 'Thứ Tư', 'Thứ Năm', 'Thứ Sáu', 'Thứ Bảy', 'Chủ nhật'];
export const SHORT_DAY = ['', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];
export const MEAL_NAMES: Record<MealSlot['meal'], string> = { BREAKFAST: 'Bữa sáng', LUNCH: 'Bữa trưa', DINNER: 'Bữa tối' };
const MEAL_ORDER: Record<MealSlot['meal'], number> = { BREAKFAST: 0, LUNCH: 1, DINNER: 2 };

function dishKeyOf(source: Source): string {
  if (source.mealPlanItemId != null) return `m${source.mealPlanItemId}`;
  return source.recipeId != null ? `r${source.recipeId}` : `t${source.recipeTitleSnapshot ?? ''}`;
}

function dateLabel(iso: string): string {
  const [, m, d] = iso.split('-');
  return `${d}/${m}`;
}

/**
 * The list as it is cooked (design 2026-12-16): days of the weekly plan in order, each with its dishes by meal, each
 * dish with its own ingredients and amounts; then the recipes added on their own, then the items typed in. An item
 * several dishes need is shown under each of them with that dish's amount; it is still one item, so ticking it once
 * ticks it everywhere.
 */
export function groupByDay(list: ShoppingList): PlanGroup[] {
  const dishes = new Map<string, PlanDish & { slot?: MealSlot; order: number }>();
  const custom: PlanEntry[] = [];
  let seen = 0;

  for (const item of list.aisleGroups.flatMap((g) => g.items)) {
    const byDish = new Map<string, Source[]>();
    for (const source of item.sources) {
      const key = dishKeyOf(source);
      byDish.set(key, [...(byDish.get(key) ?? []), source]);
    }
    if (byDish.size === 0) {
      custom.push({ item, quantity: item.displayQuantity, unit: item.displayUnit, sharedWith: 0 });
      continue;
    }
    for (const [key, sources] of byDish) {
      let dish = dishes.get(key);
      if (!dish) {
        const first = sources[0];
        const slot = first.mealPlanItemId != null ? list.mealSlots?.[String(first.mealPlanItemId)] : undefined;
        const cover = first.recipeId != null ? list.recipeCovers?.[String(first.recipeId)] : undefined;
        dish = {
          key,
          title: first.recipeTitleSnapshot ?? 'Món ăn',
          ...(cover ? { coverUrl: cover } : {}),
          ...(slot ? { slot, meal: slot.meal, servings: first.scaledServings ?? slot.servings } : {}),
          entries: [],
          order: seen++,
        };
        dishes.set(key, dish);
      }
      // a single dish gets the item's total (it may have been edited by hand); several dishes get their own share
      const own =
        byDish.size === 1
          ? { item, quantity: item.displayQuantity, unit: item.displayUnit }
          : share(item, sources) ?? { item, quantity: null, unit: null };
      dish.entries.push({ ...own, sharedWith: byDish.size - 1 });
    }
  }

  const days = new Map<string, PlanGroup & { date: string }>();
  const single: PlanDish[] = [];
  const sorted = [...dishes.values()].sort(
    (a, b) =>
      (a.slot?.date ?? '').localeCompare(b.slot?.date ?? '') ||
      (a.slot ? MEAL_ORDER[a.slot.meal] : 0) - (b.slot ? MEAL_ORDER[b.slot.meal] : 0) ||
      a.order - b.order,
  );
  for (const entry of sorted) {
    const { slot } = entry;
    const dish: PlanDish = { key: entry.key, title: entry.title, entries: entry.entries, ...(entry.coverUrl ? { coverUrl: entry.coverUrl } : {}), ...(entry.meal ? { meal: entry.meal, servings: entry.servings } : {}) };
    if (!slot) {
      single.push(dish);
      continue;
    }
    const key = `d${slot.date}`;
    let day = days.get(key);
    if (!day) {
      day = { key, kind: 'day', label: DAY_NAMES[slot.dayOfWeek] ?? slot.date, dateLabel: dateLabel(slot.date), date: slot.date, dishes: [] };
      days.set(key, day);
    }
    day.dishes.push(dish);
  }

  const groups: PlanGroup[] = [...days.values()]
    .sort((a, b) => a.date.localeCompare(b.date))
    .map((day): PlanGroup => ({ key: day.key, kind: day.kind, label: day.label, dateLabel: day.dateLabel, dishes: day.dishes }));
  if (single.length) groups.push({ key: 'single', kind: 'single', label: 'Món lẻ', dishes: single });
  if (custom.length) {
    groups.push({ key: 'custom', kind: 'custom', label: 'Đồ tự thêm', dishes: [{ key: 'custom', title: 'Đồ tự thêm', entries: custom }] });
  }
  return groups;
}

/** "T2 16/12" for the tab of a day. */
export function shortDayLabel(group: PlanGroup): string {
  if (group.kind !== 'day') return group.label;
  const index = DAY_NAMES.indexOf(group.label);
  return `${SHORT_DAY[index] ?? group.label} ${group.dateLabel ?? ''}`.trim();
}
