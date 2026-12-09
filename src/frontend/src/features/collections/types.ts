/** Mirrors specs/080-bookmark-collection/contracts/openapi.yaml. */

export interface CollectionSummary {
  id: number;
  name: string;
  isDefault: boolean;
  /** Includes unavailable items. */
  recipeCount: number;
  unavailableCount: number;
  full: boolean;
  updatedAt: string;
  previewImageUrls: string[];
  /** Only when the list was asked for one recipe (the dialog). */
  containsRecipe?: boolean | null;
}

export interface CollectionList {
  items: CollectionSummary[];
  limits: { maxCollections: number; maxPerCollection: number; maxSaved: number };
}

export interface CollectionRecipeItem {
  recipeId: number;
  available: boolean;
  title: string;
  addedAt: string;
  coverImageUrl: string | null;
  totalTimeMinutes: number | null;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD' | null;
  ratingAvg: number | null;
  reviewCount: number | null;
}

export interface CollectionRecipePage {
  collection: CollectionSummary;
  items: CollectionRecipeItem[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface SavedStatus {
  recipeId: number;
  saved: boolean;
  collectionIds: number[];
}

export interface UnsaveSnapshot {
  recipeId: number;
  savedAt: string | null;
  memberships: { collectionId: number; addedAt: string }[];
}

export type SortKey = 'ADDED' | 'NAME';
