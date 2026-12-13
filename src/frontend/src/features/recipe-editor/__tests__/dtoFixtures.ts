import type { RecipeDetail } from '../../recipe-detail/types';
import type { RecipeDraft } from '../types';

/** Synthetic private DTO examples, shaped like the Java responses; no user data. */
export const nullableDraft = (): RecipeDraft => ({
  id: 44004, status: 'DRAFT', version: 2, lastWizardStep: 2,
  coverImageUrl: null, general: { title: null, description: null, cuisineId: null, categoryId: null,
    methodIds: [], tagIds: [], difficulty: null, prepTimeMinutes: null, cookTimeMinutes: null, servings: null },
  ingredients: [{ groupName: null, ingredientId: 105, proposedName: null, quantityText: null,
    unitId: 26, note: null, optional: false, ingredientName: 'Muối', proposed: false }],
  equipmentIds: [], steps: [{ content: null, timerSeconds: null }], video: null,
  issues: [{ step: 1, field: 'general.title', code: 'REQUIRED' }], updatedAt: '2026-12-11T10:00:00Z',
});

export const nullableDetail = (): RecipeDetail => ({
  id: 44004, status: 'DRAFT', title: null, description: null, coverImageUrl: null,
  cuisine: null, category: null, methods: [], tags: [], equipment: [], difficulty: null,
  prepTimeMinutes: null, cookTimeMinutes: null, totalTimeMinutes: 0, servings: null,
  ratingAvg: null, reviewCount: 0, ingredientGroups: [], steps: [], video: null,
  author: { id: 7, displayName: 'Tác giả kiểm thử' }, source: null, publishedAt: null, isOwner: true,
});
