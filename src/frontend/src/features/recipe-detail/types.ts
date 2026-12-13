/** GET /api/v1/recipes/{id}: RecipeDetailDto, including the owner's incomplete draft. */
import type { Difficulty, LookupOption, RecipeStatus, VideoPlatform } from '../recipe-editor/types';
export type { LookupOption } from '../recipe-editor/types';

export interface RecipeIngredient {
  ingredientId: number;
  name: string;
  quantity: number | null;
  unit: { code: string; name: string };
  amountText: string | null;
  note: string | null;
  optional: boolean;
}

export interface RecipeStep {
  position: number;
  title: string | null;
  content: string | null;
  timerSeconds: number | null;
  imageUrls: string[];
}

export interface RecipeDetail {
  id: number;
  status: RecipeStatus;
  title: string | null;
  description: string | null;
  coverImageUrl: string | null;
  cuisine: LookupOption | null;
  category: LookupOption | null;
  methods: LookupOption[];
  tags: LookupOption[];
  equipment: LookupOption[];
  difficulty: Difficulty | null;
  prepTimeMinutes: number | null;
  cookTimeMinutes: number | null;
  totalTimeMinutes: number | null;
  servings: number | null;
  ratingAvg: number | null;
  reviewCount: number;
  ingredientGroups: { name: string | null; items: RecipeIngredient[] }[];
  steps: RecipeStep[];
  video: { url: string; platform: VideoPlatform } | null;
  author: { id: number | null; displayName: string };
  source: { name: string; url: string } | null;
  publishedAt: string | null;
  isOwner: boolean;
}
