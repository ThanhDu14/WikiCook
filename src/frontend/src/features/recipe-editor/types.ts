/** 060 wire DTOs: recipe/dto Java records and contracts/openapi.yaml. No client row identity. */
export type RecipeStatus = 'DRAFT' | 'PENDING' | 'PUBLISHED' | 'REJECTED' | 'REVISION_REQUESTED' | 'ARCHIVED';
export type Difficulty = 'EASY' | 'MEDIUM' | 'HARD';
export type VideoPlatform = 'YOUTUBE' | 'TIKTOK';
export type LookupOption = { id: number; slug: string; name: string };
export type UnitOption = { id: number; code: string; name: string; requiresQuantity: boolean };
export type IngredientSuggestion = { id: number; name: string; proposed: boolean };
export type EditorOptions = {
  cuisines: LookupOption[];
  categories: LookupOption[];
  methods: LookupOption[];
  tags: LookupOption[];
  equipment: LookupOption[];
  units: UnitOption[];
};
export type GeneralInput = {
  title?: string | null;
  description?: string | null;
  cuisineId?: number | null;
  categoryId?: number | null;
  methodIds?: number[];
  tagIds?: number[];
  difficulty?: Difficulty | null;
  prepTimeMinutes?: number | null;
  cookTimeMinutes?: number | null;
  servings?: number | null;
};
export type IngredientRowInput = {
  ingredientId?: number | null;
  proposedName?: string | null;
  groupName?: string | null;
  quantityText?: string | null;
  unitId?: number | null;
  note?: string | null;
  optional?: boolean | null;
};
export type IngredientRow = Omit<IngredientRowInput, 'optional'> & {
  ingredientName: string | null;
  optional: boolean;
  proposed: boolean;
};
export type StepInput = { content?: string | null; timerSeconds?: number | null };
export type RecipeDraftInput = {
  version: number;
  lastWizardStep: number;
  general: GeneralInput;
  ingredients: IngredientRowInput[];
  equipmentIds: number[];
  steps: StepInput[];
  video?: { url?: string | null } | null;
};
export type Issue = { step: number; field: string; code: string };
export type RecipeDraft = Omit<RecipeDraftInput, 'ingredients' | 'video'> & {
  id: number;
  status: RecipeStatus;
  coverImageUrl: string | null;
  ingredients: IngredientRow[];
  video: { url: string; platform: VideoPlatform } | null;
  issues: Issue[];
  updatedAt: string;
};
/** lastMessage is supplied by MyRecipesPageDto.MyRecipeCardDto, not RecipeDraftDto. */
export type MyRecipeCard = Pick<RecipeDraft, 'id' | 'status' | 'updatedAt' | 'lastWizardStep'> & {
  title?: string | null;
  coverImageUrl?: string | null;
  lastMessage?: string | null;
};
export type RecipeList = { items: MyRecipeCard[]; page: number; totalPages: number; counts: Record<RecipeStatus, number> };
