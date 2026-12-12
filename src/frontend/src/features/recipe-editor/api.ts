import { api } from '@/shared/api/client';
import type { RecipeDraft as EditorDraft } from './model';
import type { RecipeDraftInput, EditorOptions, IngredientSuggestion, RecipeDraft, RecipeList, RecipeStatus } from './types';

export const recipeEditorApi = {
  options: () => api.get<EditorOptions>('/recipes/editor/options'),
  suggestions: (query: string) => api.get<{ items: IngredientSuggestion[] }>(`/ingredients/suggest?${new URLSearchParams({ q: query })}`),
  create: (clientDraftId: string): Promise<EditorDraft> => api.post<RecipeDraft>('/recipes', { clientDraftId }),
  get: async (id: number): Promise<EditorDraft> => {
    const draft = await api.get<RecipeDraft>(`/recipes/${id}/draft`);
    if (!['REVISION_REQUESTED', 'REJECTED'].includes(draft.status)) return draft;
    // The draft contract has no moderation note; My Recipes is its authoritative source.
    try {
      let page = 1;
      let list: RecipeList;
      do {
        list = await api.get<RecipeList>(`/me/recipes?${new URLSearchParams({ status: draft.status, page: String(page) })}`);
        const card = list.items.find(item => item.id === id);
        if (card) return { ...draft, lastMessage: card.lastMessage };
        page += 1;
      } while (page <= list.totalPages);
    } catch { /* The recipe remains readable; the UI states that the note is unavailable. */ }
    return draft;
  },
  save: (id: number, input: RecipeDraftInput): Promise<EditorDraft> => api.put<RecipeDraft>(`/recipes/${id}/draft`, input),
  cover: (id: number, file: File) => {
    const data = new FormData();
    data.set('file', file);
    return api.upload<{ coverImageUrl: string }>(`/recipes/${id}/cover`, data);
  },
  withdraw: (id: number): Promise<EditorDraft> => api.post<RecipeDraft>(`/recipes/${id}/withdraw`, {}),
  submit: (id: number, version: number): Promise<EditorDraft> => api.post<RecipeDraft>(`/recipes/${id}/submit`, { version }),
  list: (status: RecipeStatus, page: number) => api.get<RecipeList>(`/me/recipes?${new URLSearchParams({ status, page: String(page) })}`),
};
