import type { RecipeSnapshot } from '../domain/sessionModel';
import { api, ApiError } from '@/shared/api/client';
import { mapToRecipeSnapshot, type RawIngredientInput } from './recipeSnapshotMapper';

export type RecipeReadResult =
  | { kind: 'READY'; snapshot: RecipeSnapshot }
  | { kind: 'UNAVAILABLE' }
  | { kind: 'NETWORK_ERROR' | 'INVALID_DATA'; retryable: boolean };

export interface CookingRecipeReader {
  loadPublished(recipeId: string, signal?: AbortSignal): Promise<RecipeReadResult>;
}

/** The fields of 060's RecipeDetailDto (GET /api/v1/recipes/{id}) that Cooking Mode needs. */
export interface RecipeDetailWire {
  id: number;
  status: string;
  title: string;
  servings: number | null;
  ingredientGroups: {
    name: string | null;
    items: {
      ingredientId: number;
      name: string;
      quantity: number | null;
      unit: { code: string; name: string } | null;
      amountText: string | null;
      note: string | null;
      optional: boolean;
    }[];
  }[];
  steps: { position: number; content: string; timerSeconds: number | null; imageUrls: string[] }[];
}

/**
 * 060 stores the typed amount ("500", "1/2") apart from the unit, while scraped rows keep it in the text ("100 gr").
 * The drawer shows amountText as is, so add the unit only to a bare number, never to text that already has words.
 */
function amountLabel(text: string | null, quantity: number | null, unit: string | undefined): string | null {
  const amount = text?.trim() || (quantity != null ? String(quantity) : '');
  if (amount && !/^[\d\s.,/]+$/.test(amount)) return amount;
  return [amount, unit].filter(Boolean).join(' ') || null;
}

export function detailToSnapshot(d: RecipeDetailWire): RecipeSnapshot {
  const ingredients: RawIngredientInput[] = d.ingredientGroups.flatMap((g) =>
    g.items.map((it) => ({
      id: String(it.ingredientId),
      name: it.name,
      quantity: it.quantity,
      amountText: amountLabel(it.amountText, it.quantity, it.unit?.name),
      unitName: it.unit?.name ?? '',
      note: it.note,
      groupName: g.name,
      isOptional: it.optional,
    })),
  );
  // The same ingredient can sit in two groups, so row ids come from the flat position, not the ingredient id.
  return mapToRecipeSnapshot({
    id: String(d.id),
    status: d.status,
    title: d.title,
    servings: d.servings,
    ingredients: ingredients.map((ing, i) => ({ ...ing, rowId: `ing-${i + 1}` })),
    steps: d.steps.map((s) => ({
      position: s.position,
      content: s.content,
      timerSeconds: s.timerSeconds,
      images: s.imageUrls.map((url, i) => ({ url, position: i + 1 })),
    })),
  });
}

export class ApiRecipeReader implements CookingRecipeReader {
  async loadPublished(recipeId: string): Promise<RecipeReadResult> {
    if (!/^\d+$/.test(recipeId)) return { kind: 'UNAVAILABLE' };
    let detail: RecipeDetailWire;
    try {
      detail = await api.get<RecipeDetailWire>(`/recipes/${recipeId}`);
    } catch (e) {
      if (e instanceof ApiError && e.status === 404) return { kind: 'UNAVAILABLE' };
      return { kind: 'NETWORK_ERROR', retryable: true };
    }
    // The owner can read their own draft through the same endpoint; Cooking Mode only opens published recipes.
    if (detail && detail.status !== 'PUBLISHED') return { kind: 'UNAVAILABLE' };
    try {
      return { kind: 'READY', snapshot: detailToSnapshot(detail) };
    } catch {
      return { kind: 'INVALID_DATA', retryable: false };
    }
  }
}

export const defaultRecipeReader: CookingRecipeReader = new ApiRecipeReader();
