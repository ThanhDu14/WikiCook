/**
 * Nutrition API (spec 090, contracts/openapi.yaml) through the shared client: it adds the access token when signed
 * in, so `getAllergens` can mark the user's own allergens (FR-018). Only our backend is called, never the AI provider
 * (FR-003). Errors are the client's `ApiError`, with the backend `code` in `problem.code`.
 */

import { api } from '@/shared/api/client';
import type { Attempt, EstimatePage, EstimateQuery, HideRequest, RecipeAllergens, RecipeNutrition } from '../types';

const recipe = (recipeId: number) => `/recipes/${encodeURIComponent(recipeId)}`;
const admin = (recipeId: number) => `/admin/nutrition/${encodeURIComponent(recipeId)}`;

function query(params: EstimateQuery): string {
  const search = new URLSearchParams();
  if (params.status) search.set('status', params.status);
  if (params.q) search.set('q', params.q);
  if (params.page !== undefined) search.set('page', String(params.page));
  if (params.size !== undefined) search.set('size', String(params.size));
  const text = search.toString();
  return text ? `?${text}` : '';
}

export const nutritionApi = {
  /** GET /recipes/{recipeId}/nutrition — public, read from the database only (FR-007). */
  getNutrition: (recipeId: number) => api.get<RecipeNutrition>(`${recipe(recipeId)}/nutrition`),

  /** GET /recipes/{recipeId}/allergens — from the ingredient catalogue, never from the AI (FR-017). */
  getAllergens: (recipeId: number) => api.get<RecipeAllergens>(`${recipe(recipeId)}/allergens`),

  /** GET /admin/nutrition — Administrators only (FR-023). */
  listEstimates: (params: EstimateQuery = {}) => api.get<EstimatePage>(`/admin/nutrition${query(params)}`),

  /** GET /admin/nutrition/{recipeId}/attempts — newest first, last 30 days. */
  listAttempts: (recipeId: number) => api.get<Attempt[]>(`${admin(recipeId)}/attempts`),

  /** POST /admin/nutrition/{recipeId}/recalculate — 202, queued (FR-024). */
  recalculate: (recipeId: number) => api.post<void>(`${admin(recipeId)}/recalculate`, undefined),

  /** POST /admin/nutrition/{recipeId}/hide — 204 (FR-025). */
  hide: (recipeId: number, body: HideRequest) => api.post<void>(`${admin(recipeId)}/hide`, body),

  /** POST /admin/nutrition/{recipeId}/unhide — 204 (FR-025). */
  unhide: (recipeId: number) => api.post<void>(`${admin(recipeId)}/unhide`, undefined),
};
