/** 040 API shapes, mirroring the backend DTOs in com.wikicook.shoppinglist.dto (contracts/openapi.yaml). */

export interface ItemProvenance {
  sourceId: number;
  scaledServings?: number;
  recipeId: number | null;
  mealPlanItemId: number | null;
  recipeTitleSnapshot: string | null;
  contributedQuantity: number | null;
  unitName: string | null;
}

export interface ShoppingListItem {
  clientUuid: string;
  ingredientId: number | null;
  displayName: string;
  displayQuantity: number | null;
  displayUnit: string | null;
  normalizedQuantity: number | null;
  normalizedUnit: string | null;
  aisleCategoryId: number;
  isChecked: boolean;
  isCleared: boolean;
  isManuallyEdited: boolean;
  sourceRecipeCount: number;
  sources: ItemProvenance[];
}

export interface AisleGroup {
  aisleId: number;
  aisleCode: string;
  aisleName: string;
  displayOrder: number;
  items: ShoppingListItem[];
}

export interface ShoppingList {
  id: number;
  title: string;
  status: 'ACTIVE' | 'ARCHIVED';
  totalItems: number;
  checkedItems: number;
  clearedItems: number;
  aisleGroups: AisleGroup[];
  /** Recipe id → cover photo URL, for the recipes of the list that have one. */
  recipeCovers?: Record<string, string>;
  /** Meal plan item id → its day and meal, for the dishes that came from the weekly plan. */
  mealSlots?: Record<string, MealSlot>;
  /** ISO instants; `archivedAt` is null for the active list. */
  createdAt?: string;
  archivedAt?: string | null;
}

export interface MealSlot {
  /** yyyy-MM-dd */
  date: string;
  /** 1 = Monday … 7 = Sunday */
  dayOfWeek: number;
  meal: 'BREAKFAST' | 'LUNCH' | 'DINNER';
  servings: number;
}

export interface CreateCustomItemRequest {
  clientUuid: string;
  customName: string;
  quantity?: number;
  unitName?: string;
  aisleCategoryId?: number;
}

/** Body of POST /shopping-lists/active/import/meal-plan (US2 FR-004); the week is its Monday (yyyy-MM-dd). */
export interface ImportMealPlanRequest {
  weekStart: string;
  mode: 'MERGE' | 'ARCHIVE_AND_NEW';
  /** Ingredients deselected in the review, left out of every dish of the week. */
  excludedIngredientIds?: number[];
  /** Servings changed in the review, per dish of the plan. */
  servingOverrides?: { mealPlanItemId: number; targetServings: number }[];
}

/** GET /shopping-lists/import/meal-plan/preview: what the weekly import would use, unscaled (Q10). */
export interface MealPlanImportPreview {
  weekStart: string;
  skippedUnavailable: number;
  dishes: {
    mealPlanItemId: number;
    recipeId: number;
    recipeTitle: string;
    baseServings: number;
    servings: number;
    ingredients: { ingredientId: number; name: string; quantity: number | null; unit: string | null }[];
  }[];
}

export interface ImportRecipeRequest {
  recipeId: number;
  targetServings: number;
  excludedIngredientIds: number[];
}

/** Aisle categories seeded by the backend (ShoppingListService.AISLE_METADATA), in display order. */
export const AISLES = [
  { id: 1, code: 'PRODUCE', name: 'Rau củ & Trái cây' },
  { id: 2, code: 'MEAT_SEAFOOD', name: 'Thịt & Thủy hải sản' },
  { id: 3, code: 'DAIRY_EGGS', name: 'Trứng & Sữa' },
  { id: 4, code: 'PANTRY_SPICES', name: 'Gia vị & Đồ khô' },
  { id: 5, code: 'FROZEN', name: 'Đồ đông lạnh' },
  { id: 6, code: 'GENERAL', name: 'Đồ dùng khác' },
] as const;

export const GENERAL_AISLE_ID = 6;

/** Backend capacity limit per list (FR, ShoppingListService.MAX_LIST_CAPACITY). */
export const MAX_LIST_ITEMS = 200;
