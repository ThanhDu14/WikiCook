import { api } from '@/shared/api/client';
import type { DraftInput, EditorOptions, IngredientSuggestion, RecipeDraft, RecipeList, RecipeStatus } from './model';

export const recipeEditorApi = {
  options: () => api.get<EditorOptions>('/recipes/editor/options'),
  suggestions: (query: string) => api.get<{ items: IngredientSuggestion[] }>(`/ingredients/suggest?${new URLSearchParams({ q: query })}`),
  create: (clientDraftId: string) => api.post<RecipeDraft>('/recipes', { clientDraftId }),
  get: (id: number) => api.get<RecipeDraft>(`/recipes/${id}/draft`),
  save: (id: number, input: DraftInput) => api.put<RecipeDraft>(`/recipes/${id}/draft`, input),
  cover: (id: number, file: File) => {
    const data = new FormData();
    data.set('file', file);
    return api.upload<{ coverImageUrl: string }>(`/recipes/${id}/cover`, data);
  },
  submit: (id: number, version: number) => api.post<RecipeDraft>(`/recipes/${id}/submit`, { version }),
  list: (status: RecipeStatus, page: number) => api.get<RecipeList>(`/me/recipes?${new URLSearchParams({ status, page: String(page) })}`),
};
