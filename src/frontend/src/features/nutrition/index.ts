/**
 * What other features embed from the nutrition module (contracts/integration.md 3.3): the recipe page of 060, the
 * search cards of 020 and the planner of 030. None of them passes servings: the numbers are per serving (US1-6).
 */
export { NutritionBlock } from './components/NutritionBlock';
export { AllergenArea, AllergensUnavailable } from './components/AllergenArea';
export { AllergenDialog } from './components/AllergenDialog';
export { AllergenCheck } from './components/AllergenCheck';
export { useRecipeAllergens } from './hooks/useRecipeAllergens';
export { AiDietLabels } from './components/AiDietLabels';
export { CalorieValue } from './components/CalorieValue';
export { NutritionDisclaimer } from './components/NutritionDisclaimer';
export type { DietLabel, NutritionState, RecipeAllergen, RecipeAllergens, RecipeNutrition } from './types';
