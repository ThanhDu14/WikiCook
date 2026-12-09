import type { PickerResult } from '@/features/meal-planner/types';
import type { Suggestion } from '../types';

/** A suggestion as the picker of 030 adds it: suited to the meal, without conflicts (the hard rules removed those). */
export function toPickerResult(suggestion: Suggestion): PickerResult {
  return {
    recipeId: suggestion.recipeId,
    title: suggestion.title,
    coverImageUrl: suggestion.coverImageUrl ?? null,
    totalTimeMinutes: suggestion.totalTimeMinutes ?? null,
    cuisineName: suggestion.cuisineName ?? null,
    mealSuited: true,
    conflicts: [],
  };
}
