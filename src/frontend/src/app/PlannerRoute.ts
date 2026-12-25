import { registerAiPlanner } from '@/features/ai-planner/register';

// Load both planner modules together and register the extension before the first render.
registerAiPlanner();
export { MealPlannerPage } from '@/features/meal-planner/pages/MealPlannerPage';
