import { api } from '@/shared/api/client';
import type {
  CollectionList,
  CollectionRecipePage,
  CollectionSummary,
  SavedStatus,
  SortKey,
  UnsaveSnapshot,
} from '../types';

/** The 080 endpoints (specs/080-bookmark-collection/contracts/openapi.yaml). */
export const collectionsApi = {
  list: (recipeId?: number) => api.get<CollectionList>(recipeId ? `/collections?recipeId=${recipeId}` : '/collections'),
  create: (name: string) => api.post<CollectionSummary>('/collections', { name }),
  rename: (id: number, name: string) => api.patch<CollectionSummary>(`/collections/${id}`, { name }),
  remove: (id: number) => api.delete(`/collections/${id}`),
  recipes: (id: number, sort: SortKey, page: number, size = 20) =>
    api.get<CollectionRecipePage>(`/collections/${id}/recipes?sort=${sort}&page=${page}&size=${size}`),
  addRecipe: (collectionId: number, recipeId: number) =>
    api.put<void>(`/collections/${collectionId}/recipes/${recipeId}`, undefined),
  removeRecipe: (collectionId: number, recipeId: number) =>
    api.delete(`/collections/${collectionId}/recipes/${recipeId}`),
  removeUnavailable: (collectionId: number) =>
    api.delete<{ removed: number }>(`/collections/${collectionId}/recipes/unavailable`),

  status: (recipeIds: number[]) => api.get<SavedStatus[]>(`/saved-recipes/status?recipeIds=${recipeIds.join(',')}`),
  save: (recipeId: number) => api.put<SavedStatus>(`/saved-recipes/${recipeId}`, undefined),
  unsave: (recipeId: number) => api.delete<UnsaveSnapshot>(`/saved-recipes/${recipeId}`),
  setCollections: (recipeId: number, collectionIds: number[]) =>
    api.put<SavedStatus>(`/saved-recipes/${recipeId}/collections`, { collectionIds }),
  restore: (snapshot: UnsaveSnapshot) => api.post<SavedStatus>(`/saved-recipes/${snapshot.recipeId}/restore`, snapshot),
};
