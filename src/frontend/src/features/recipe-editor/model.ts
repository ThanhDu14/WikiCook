export type RecipeStatus = 'DRAFT' | 'PENDING' | 'PUBLISHED' | 'REJECTED' | 'REVISION_REQUESTED' | 'ARCHIVED';
export type Difficulty = 'EASY' | 'MEDIUM' | 'HARD';
export type Option = { id: number; slug: string; name: string };
export type IngredientSuggestion = { id: number; name: string; proposed: boolean };
export type EditorOptions = {
  cuisines: Option[];
  categories: Option[];
  methods: Option[];
  tags: Option[];
  equipment: Option[];
  units: { id: number; code: string; name: string; requiresQuantity: boolean }[];
};

export type General = {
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

export type Ingredient = {
  clientKey?: string;
  proposed?: boolean;
  ingredientId?: number | null;
  proposedName?: string | null;
  ingredientName?: string;
  groupName?: string | null;
  quantityText?: string;
  unitId?: number | null;
  note?: string | null;
  optional?: boolean;
};

export type Step = { clientKey?: string; content?: string | null; timerSeconds?: number | null };
export type DraftInput = {
  version: number;
  lastWizardStep: number;
  general: General;
  ingredients: Ingredient[];
  equipmentIds: number[];
  steps: Step[];
  video?: { url: string } | null;
};
export type Issue = { step: number; field: string; code: string };
export type RecipeDraft = DraftInput & {
  id: number;
  status: RecipeStatus;
  coverImageUrl?: string | null;
  issues: Issue[];
  updatedAt: string;
};
export type RecipeCard = Pick<RecipeDraft, 'id' | 'status' | 'coverImageUrl' | 'updatedAt' | 'lastWizardStep'> & {
  title?: string | null;
  lastMessage?: string | null;
};
export type RecipeList = { items: RecipeCard[]; page: number; totalPages: number; counts: Record<RecipeStatus, number> };

export const difficultyNames: Record<Difficulty, string> = { EASY: 'Dễ', MEDIUM: 'Vừa', HARD: 'Khó' };

export const stepNames = ['Thông tin chung', 'Nguyên liệu', 'Dụng cụ', 'Các bước', 'Video', 'Xem lại'];
export const statusNames: Record<RecipeStatus, string> = {
  DRAFT: 'Bản nháp',
  PENDING: 'Chờ duyệt',
  PUBLISHED: 'Đã xuất bản',
  REJECTED: 'Từ chối',
  REVISION_REQUESTED: 'Cần chỉnh sửa',
  ARCHIVED: 'Đã lưu trữ',
};

export const emptyDraft = (): DraftInput => ({
  version: 0,
  lastWizardStep: 1,
  general: {},
  ingredients: [],
  equipmentIds: [],
  steps: [],
  video: null,
});

export function draftInput(draft: DraftInput): DraftInput {
  const { version, lastWizardStep, general, ingredients, equipmentIds, steps, video } = draft;
  return {
    version, lastWizardStep, general,
    ingredients: ingredients.map(({ ingredientId, proposedName, groupName, quantityText, unitId, note, optional }) =>
      ({ ingredientId, proposedName, groupName, quantityText, unitId, note, optional })),
    equipmentIds,
    steps: steps.map(({ content, timerSeconds }) => ({ content, timerSeconds })),
    video: video ? { url: video.url.trim() } : video,
  };
}

export function withRowKeys(draft: DraftInput, previous?: DraftInput): DraftInput {
  return {
    ...draft,
    ingredients: draft.ingredients.map((row, index) => ({
      ...row, clientKey: row.clientKey ?? previous?.ingredients[index]?.clientKey ?? crypto.randomUUID(),
    })),
    steps: draft.steps.map((step, index) => ({
      ...step, clientKey: step.clientKey ?? previous?.steps[index]?.clientKey ?? crypto.randomUUID(),
    })),
  };
}

const ingredientGroupKey = (name?: string | null) => name?.trim().normalize('NFC').toLocaleLowerCase('vi') ?? '';

export function ingredientGroups(rows: Ingredient[]) {
  const groups = new Map<string, { key: string; name: string; rows: Ingredient[] }>();
  for (const row of rows) {
    const key = ingredientGroupKey(row.groupName);
    const group = groups.get(key);
    if (group) group.rows.push(row);
    else groups.set(key, { key, name: row.groupName?.trim() ?? '', rows: [row] });
  }
  return [...groups.values()];
}

function ingredientNameKey(name?: string | null) {
  return name?.trim().toLocaleLowerCase('vi').normalize('NFD').replace(/\p{M}/gu, '').replaceAll('đ', 'd');
}

export function videoPreview(input: string): string | null {
  try {
    const url = new URL(input);
    if (url.protocol !== 'https:' || url.username || url.password || url.port) return null;
    const host = url.hostname;
    const short = host === 'youtu.be' ? /^\/([\w-]{11})\/?$/.exec(url.pathname)?.[1] : null;
    const youtube = ['youtube.com', 'www.youtube.com', 'm.youtube.com'].includes(host);
    const id = short ?? (youtube && (url.pathname === '/watch'
      ? url.searchParams.get('v') : /^\/shorts\/([\w-]{11})\/?$/.exec(url.pathname)?.[1]));
    if (id && /^[\w-]{11}$/.test(id)) return `https://www.youtube-nocookie.com/embed/${id}`;
    const tiktok = ['tiktok.com', 'www.tiktok.com'].includes(host)
      && /^\/@[^/]+\/video\/(\d+)\/?$/.exec(url.pathname)?.[1];
    return tiktok ? `https://www.tiktok.com/embed/v2/${tiktok}` : null;
  } catch {
    return null;
  }
}

function positiveQuantity(input = '') {
  const value = input.trim().replace(',', '.');
  if (/^\d+(\.\d+)?$/.test(value)) return Number(value) > 0;
  const fraction = /^(?:(\d+)\s+)?(\d+)\/(\d+)$/.exec(value);
  return Boolean(fraction && Number(fraction[3]) > 0 && (Number(fraction[1] ?? 0) + Number(fraction[2]) > 0));
}

export function validateDraft(draft: DraftInput, cover: string | null | undefined, options: EditorOptions): Issue[] {
  const issues: Issue[] = [];
  const require = (valid: unknown, step: number, field: string, code = 'REQUIRED') => {
    if (!valid) issues.push({ step, field, code });
  };
  const inRange = (value: number | null | undefined, min: number, max: number) =>
    value != null && Number.isInteger(value) && value >= min && value <= max;
  const { general, ingredients, steps, video } = draft;
  const len = general.title?.trim().length ?? 0;
  require(len >= 5 && len <= 100, 1, 'general.title', 'TITLE_LENGTH');
  require(cover, 1, 'cover');
  require(general.cuisineId, 1, 'general.cuisineId');
  require(general.categoryId, 1, 'general.categoryId');
  require(general.methodIds?.length, 1, 'general.methodIds');
  require(general.difficulty, 1, 'general.difficulty');
  require(inRange(general.prepTimeMinutes, 0, 1440), 1, 'general.prepTimeMinutes', 'TIME_RANGE');
  require(inRange(general.cookTimeMinutes, 0, 1440), 1, 'general.cookTimeMinutes', 'TIME_RANGE');
  if (general.prepTimeMinutes === 0 && general.cookTimeMinutes === 0) {
    require(false, 1, 'general.cookTimeMinutes', 'TOTAL_TIME_ZERO');
  }
  require(inRange(general.servings, 1, 50), 1, 'general.servings', 'SERVINGS_RANGE');
  require(ingredients.length, 2, 'ingredients', 'ADD_INGREDIENT');
  const usedIngredients = new Map<string, Set<string>>();
  ingredients.forEach((row, index) => {
    const field = `ingredients[${index}].name`;
    require(row.ingredientId || row.proposedName?.trim(), 2, field);
    const name = ingredientNameKey(row.ingredientName ?? row.proposedName);
    const identities: string[] = [];
    if (row.ingredientId != null) identities.push(`id:${row.ingredientId}`);
    if (name) identities.push(`name:${name}`);
    const group = ingredientGroupKey(row.groupName);
    const used = usedIngredients.get(group) ?? new Set<string>();
    if (identities.some(identity => used.has(identity))) issues.push({ step: 2, field, code: 'DUPLICATE_INGREDIENT' });
    identities.forEach(identity => used.add(identity));
    usedIngredients.set(group, used);
    const unit = options.units.find(({ id }) => id === row.unitId);
    require(unit, 2, `ingredients[${index}].unitId`);
    if (unit?.requiresQuantity || row.quantityText?.trim()) {
      require(positiveQuantity(row.quantityText), 2, `ingredients[${index}].quantityText`, 'INVALID_QUANTITY');
    }
  });
  require(steps.length, 4, 'steps', 'ADD_STEP');
  steps.forEach((step, index) => {
    require(step.content?.trim(), 4, `steps[${index}].content`);
    if (step.timerSeconds != null) require(inRange(step.timerSeconds, 10, 86400), 4, `steps[${index}].timerSeconds`, 'TIMER_RANGE');
  });
  if (video?.url.trim()) require(videoPreview(video.url.trim()), 5, 'video.url', 'INVALID_VIDEO_URL');
  return issues;
}

const issueMessages: Record<string, string> = {
  TITLE_LENGTH: 'Nhập tên công thức từ 5 đến 100 ký tự.',
  REQUIRED: 'Bổ sung thông tin này.',
  TIME_RANGE: 'Nhập số phút từ 0 đến 1440.',
  TOTAL_TIME_ZERO: 'Tổng thời gian phải lớn hơn 0.',
  SERVINGS_RANGE: 'Nhập từ 1 đến 50 khẩu phần.',
  ADD_INGREDIENT: 'Thêm ít nhất một nguyên liệu.',
  ADD_STEP: 'Thêm ít nhất một bước nấu.',
  INACTIVE_OPTION: 'Lựa chọn này đã ngừng sử dụng. Hãy chọn giá trị khác.',
  UNKNOWN_OPTION: 'Lựa chọn này không còn tồn tại. Hãy chọn giá trị khác.',
  INVALID_QUANTITY: 'Nhập lượng lớn hơn 0, ví dụ 1/2 hoặc 0,5.',
  TIMER_RANGE: 'Hẹn giờ từ 10 đến 86400 giây.',
  INVALID_VIDEO_URL: 'Dùng liên kết video HTTPS từ YouTube hoặc TikTok.',
  DUPLICATE_INGREDIENT: 'Nguyên liệu này đã có trong nhóm. Bạn có thể giữ cả hai hoặc gộp lượng vào một dòng rồi xóa dòng còn lại.',
};

export function issueMessage(issue: Issue) {
  return issueMessages[issue.code] ?? 'Kiểm tra giá trị này.';
}
