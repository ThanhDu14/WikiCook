/**
 * Types of the nutrition API (spec 090, contracts/openapi.yaml). Diet labels are display only: never filter on them
 * (FR-019). Allergen warnings come from the ingredient catalogue, never from the AI (FR-017).
 */

export const DIET_LABELS = ['GLUTEN_FREE', 'DAIRY_FREE', 'NUT_FREE', 'LOW_SODIUM', 'VEGETARIAN', 'VEGAN'] as const;
export type DietLabel = (typeof DIET_LABELS)[number];

/** What a reader sees: a failed or hidden estimate is `NO_DATA` (US1-4, US7-4). */
export type NutritionState = 'CALCULATING' | 'NO_DATA' | 'AVAILABLE';

/** What an administrator sees in the estimates list (FR-023). */
export type AdminStatus = 'NO_DATA' | 'CALCULATING' | 'AVAILABLE' | 'LOW_CONFIDENCE' | 'FAILED' | 'HIDDEN';

export type FailureReason =
  | 'AI_ERROR'
  | 'TIMEOUT'
  | 'MALFORMED'
  | 'NEGATIVE'
  | 'OUT_OF_RANGE'
  | 'MACRO_MISMATCH'
  | 'USAGE_CAP'
  | 'NOTHING_TO_ESTIMATE'
  | 'NO_SERVINGS'
  | 'INTERRUPTED'
  | 'QUEUE_FULL'
  | 'STALE';

export type AttemptTrigger = 'APPROVAL' | 'REVISION' | 'IMPORT' | 'ADMIN_RECALC';
export type AttemptOutcome = 'SUCCESS' | 'REJECTED' | 'TIMEOUT' | 'QUOTA_CAP' | 'FAILED';

/** `GET /recipes/{recipeId}/nutrition`; numbers are per serving and only set when `state` is `AVAILABLE`. */
export interface RecipeNutrition {
  recipeId: number;
  state: NutritionState;
  lowConfidence: boolean;
  servings?: number | null;
  kcal?: number | null;
  proteinG?: number | null;
  carbsG?: number | null;
  fatG?: number | null;
  dietLabels: DietLabel[];
  /** Ingredients left out of the estimate (FR-012, FR-013); empty unless `AVAILABLE`. */
  excluded: { toTaste: string[]; optional: string[] };
  computedAt?: string | null;
}

export interface RecipeAllergen {
  code: string;
  name: string;
  /** Only present when the request carried a token (FR-018). */
  inMyProfile?: boolean;
}

/** `GET /recipes/{recipeId}/allergens`. */
export interface RecipeAllergens {
  recipeId: number;
  allergens: RecipeAllergen[];
}

export interface EstimateRow {
  recipeId: number;
  title: string;
  status: AdminStatus;
  kcal?: number | null;
  lastAttemptAt?: string | null;
  lastOutcome?: AttemptOutcome | null;
  lastReason?: FailureReason | null;
  hiddenReason?: string | null;
  /** Waiting or running in the queue. */
  queued: boolean;
}

/** `GET /admin/nutrition`. */
export interface EstimatePage {
  items: EstimateRow[];
  page: number;
  size: number;
  totalElements: number;
}

/** Query of `GET /admin/nutrition`; every field is optional (size 1–50, default 20). */
export interface EstimateQuery {
  status?: AdminStatus;
  q?: string;
  page?: number;
  size?: number;
}

/** One row of `GET /admin/nutrition/{recipeId}/attempts`, newest first, last 30 days (NFR-009). */
export interface Attempt {
  createdAt: string;
  trigger: AttemptTrigger;
  outcome: AttemptOutcome;
  calledLlm: boolean;
  reason?: FailureReason | null;
  actorName?: string | null;
}

/** `POST /admin/nutrition/{recipeId}/hide`: 1–300 characters. */
export interface HideRequest {
  reason: string;
}
