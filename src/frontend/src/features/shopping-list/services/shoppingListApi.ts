import { api, API_BASE, fetchJson } from '@/shared/api/client';
import type {
  CreateCustomItemRequest,
  ImportMealPlanRequest,
  ImportRecipeRequest,
  ItemProvenance,
  MealPlanImportPreview,
  ShoppingList,
  ShoppingListItem,
} from './types';

const BASE = '/shopping-lists';

/** 040 endpoints (ShoppingListController); every call goes through the shared client. */
export const shoppingListApi = {
  getActive: () => api.get<ShoppingList>(`${BASE}/active`),

  rename: (title: string) => api.patch<ShoppingList>(`${BASE}/active`, { title }),

  addCustomItem: (request: CreateCustomItemRequest) => api.post<ShoppingList>(`${BASE}/active/items`, request),

  setChecked: (clientUuid: string, isChecked: boolean) =>
    api.patch<ShoppingListItem>(`${BASE}/active/items/${encodeURIComponent(clientUuid)}`, { isChecked }),

  deleteItem: (clientUuid: string) => api.delete(`${BASE}/active/items/${encodeURIComponent(clientUuid)}`),

  archive: () => api.post<ShoppingList>(`${BASE}/active/archive`, {}),

  getHistory: () => api.get<ShoppingList[]>(`${BASE}/history`),

  deleteArchived: (id: number) => api.delete(`${BASE}/${id}`),

  getById: (id: number) => api.get<ShoppingList>(`${BASE}/${id}`),

  restore: (id: number) => api.post<ShoppingList>(`${BASE}/${id}/restore`, {}),

  /** The Idempotency-Key lets the backend drop a double-click repeat (contracts/integration.md 3.1). */
  importRecipe: (request: ImportRecipeRequest, idempotencyKey: string) =>
    fetchJson<ShoppingList>(`${API_BASE}${BASE}/active/import/recipe`, {
      method: 'POST',
      body: JSON.stringify(request),
      headers: { 'Idempotency-Key': idempotencyKey },
    }),

  /** The dishes and ingredients a meal-plan import of this week would use, for the review before it (Q10). */
  previewMealPlan: (weekStart: string) =>
    api.get<MealPlanImportPreview>(`${BASE}/active/import/meal-plan/preview?weekStart=${encodeURIComponent(weekStart)}`),

  /** Every available dish of a week, scaled and summed (US2 FR-004). */
  importMealPlan: (request: ImportMealPlanRequest, idempotencyKey: string) =>
    fetchJson<ShoppingList>(`${API_BASE}${BASE}/active/import/meal-plan`, {
      method: 'POST',
      body: JSON.stringify(request),
      headers: { 'Idempotency-Key': idempotencyKey },
    }),

  getProvenance: (clientUuid: string) =>
    api.get<ItemProvenance[]>(`${BASE}/active/items/${encodeURIComponent(clientUuid)}/provenance`),
};
