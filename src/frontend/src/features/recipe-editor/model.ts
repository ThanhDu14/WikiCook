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
  lastMessage?: string | null;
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
  return name?.trim().toLocaleLowerCase('vi').normalize('NFD').replace(/\p{M}/gu, '').replaceAll('đ', 'd').replace(/\s+/g, ' ');
}

export function videoPreview(input: string): string | null {
  try {
    const url = new URL(input);
    if (url.protocol !== 'https:' || url.username || url.password || url.port || /:\d+$/.test(input.trim().split('/')[2] ?? '') || input.length > 500) return null;
    const host = url.hostname;
    const path = decodeURIComponent(url.pathname);
    const short = host === 'youtu.be' ? /^\/([\w-]{11})\/?$/.exec(path)?.[1] : null;
    const youtube = ['youtube.com', 'www.youtube.com', 'm.youtube.com'].includes(host);
    const id = short ?? (youtube && (['/watch', '/watch/'].includes(path)
      ? url.search.slice(1).split('&').find(pair => pair.startsWith('v='))?.slice(2) : /^\/shorts\/([\w-]{11})\/?$/.exec(path)?.[1]));
    if (id && /^[\w-]{11}$/.test(id)) return `https://www.youtube-nocookie.com/embed/${id}`;
    const tiktok = ['tiktok.com', 'www.tiktok.com', 'm.tiktok.com'].includes(host)
      && /^\/@[A-Za-z0-9._]{1,64}\/video\/(\d{1,25})\/?$/.exec(path)?.[1];
    return tiktok ? `https://www.tiktok.com/embed/v2/${tiktok}` : null;
  } catch {
    return null;
  }
}

function positiveQuantity(input = '') {
  const value = input.trim();
  const decimal = /^(\d{1,10})(?:[.,](\d{1,10}))?$/.exec(value);
  let rounded: bigint;
  if (decimal) {
    const digits = (decimal[2] ?? '').padEnd(4, '0');
    rounded = BigInt(decimal[1]) * 1000n + BigInt(digits.slice(0, 3)) + (digits[3] >= '5' ? 1n : 0n);
  } else {
    const fraction = /^(?:(\d{1,7})\s+)?(\d{1,7})\/(\d{1,7})$/.exec(value);
    if (!fraction || BigInt(fraction[3]) === 0n) return false;
    const denominator = BigInt(fraction[3]);
    const part = (2n * BigInt(fraction[2]) * 1000000n + denominator) / (2n * denominator);
    rounded = (BigInt(fraction[1] ?? '0') * 1000000n + part + 500n) / 1000n;
  }
  return rounded > 0n && rounded <= 9999999999n;
}

export function validateDraft(draft: DraftInput, cover: string | null | undefined, options: EditorOptions, level: 'save' | 'submit' = 'submit'): Issue[] {
  const issues: Issue[] = [];
  const submit = level === 'submit';
  const add = (step: number, field: string, code: string) => issues.push({ step, field, code });
  const required = (value: unknown, step: number, field: string) => { if (submit && !value) add(step, field, 'REQUIRED'); };
  const text = (value: string | null | undefined, max: number, step: number, field: string) => {
    if ((value?.length ?? 0) > max) add(step, field, 'TOO_LONG');
  };
  const range = (value: number | null | undefined, min: number, max: number, step: number, field: string) => {
    if (value == null) required(false, step, field);
    else if (!Number.isInteger(value) || value < min || value > max) add(step, field, 'OUT_OF_RANGE');
  };
  const option = (id: number | null | undefined, values: { id: number }[], step: number, field: string) => {
    if (id == null) required(false, step, field);
    else if (!values.some(value => value.id === id)) add(step, field, 'UNKNOWN_OPTION');
  };
  const tags = (ids: number[], values: Option[], step: number, field: string) => ids.forEach((id, i) => option(id, values, step, `${field}[${i}]`));
  const { general: g, ingredients, steps, video } = draft;
  required(g.title?.trim(), 1, 'general.title');
  text(g.title, 100, 1, 'general.title');
  if (submit && g.title?.trim() && g.title.trim().length < 5) add(1, 'general.title', 'TOO_SHORT');
  text(g.description, 500, 1, 'general.description');
  required(cover, 1, 'cover');
  option(g.cuisineId, options.cuisines, 1, 'general.cuisineId');
  option(g.categoryId, options.categories, 1, 'general.categoryId');
  required(g.methodIds?.length, 1, 'general.methodIds');
  tags(g.methodIds ?? [], options.methods, 1, 'general.methodIds');
  if ((g.tagIds?.length ?? 0) > 10) add(1, 'general.tagIds', 'TOO_MANY');
  else tags(g.tagIds ?? [], options.tags, 1, 'general.tagIds');
  required(g.difficulty, 1, 'general.difficulty');
  range(g.prepTimeMinutes, 0, 1440, 1, 'general.prepTimeMinutes');
  range(g.cookTimeMinutes, 0, 1440, 1, 'general.cookTimeMinutes');
  if (submit && g.prepTimeMinutes === 0 && g.cookTimeMinutes === 0) add(1, 'general.cookTimeMinutes', 'TOTAL_TIME_ZERO');
  range(g.servings, 1, 50, 1, 'general.servings');
  required(ingredients.length, 2, 'ingredients');
  if (ingredients.length > 50) add(2, 'ingredients', 'TOO_MANY');
  const seen = new Set<string>();
  ingredients.forEach((row, i) => {
    const path = `ingredients[${i}].`;
    const hasName = Boolean(row.proposedName?.trim());
    const nameField = path + (hasName ? 'proposedName' : 'ingredientId');
    // Even an incomplete save must identify every included ingredient row (RecipeValidator).
    if (row.ingredientId == null && !hasName) add(2, path + 'ingredientId', 'REQUIRED');
    if (row.ingredientId != null && hasName) add(2, path + 'proposedName', 'TOO_MANY');
    text(row.proposedName, 100, 2, path + 'proposedName');
    text(row.groupName, 60, 2, path + 'groupName');
    text(row.note, 100, 2, path + 'note');
    text(row.quantityText, 20, 2, path + 'quantityText');
    // Match the backend: group names are trimmed, ingredient names are accent/case insensitive.
    const identity = `${row.groupName?.trim() ?? ''}\0${hasName ? `name:${ingredientNameKey(row.proposedName)}` : `id:${row.ingredientId}`}`;
    if (submit && (row.ingredientId != null || hasName)) {
      if (seen.has(identity)) add(2, nameField, 'DUPLICATE_INGREDIENT');
      seen.add(identity);
    }
    if (row.unitId == null) add(2, path + 'unitId', 'REQUIRED');
    else option(row.unitId, options.units, 2, path + 'unitId');
    const unit = options.units.find(unit => unit.id === row.unitId);
    if (row.quantityText?.trim() && !positiveQuantity(row.quantityText)) add(2, path + 'quantityText', 'INVALID_QUANTITY');
    else if (submit && unit?.requiresQuantity && !row.quantityText?.trim()) add(2, path + 'quantityText', 'REQUIRED');
  });
  tags(draft.equipmentIds, options.equipment, 3, 'equipmentIds');
  required(steps.length, 4, 'steps');
  if (steps.length > 30) add(4, 'steps', 'TOO_MANY');
  steps.forEach((step, i) => {
    required(step.content?.trim(), 4, `steps[${i}].content`);
    text(step.content, 1000, 4, `steps[${i}].content`);
    if (step.timerSeconds != null) range(step.timerSeconds, 10, 86400, 4, `steps[${i}].timerSeconds`);
  });
  if (video?.url.trim() && !videoPreview(video.url)) add(5, 'video.url', 'INVALID_VIDEO_URL');
  return issues;
}

export const validDraftKey = (value: string) => /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value);
export const statusClass = (status: RecipeStatus) => 'wk-badge wk-badge--status wk-badge--' +
  (status === 'REVISION_REQUESTED' ? 'revision' : status.toLowerCase());

export function issueMessage({ field, code }: Issue) {
  if (field === 'general.title' && ['REQUIRED', 'TOO_SHORT', 'TOO_LONG'].includes(code)) return 'Nhập tên công thức từ 5 đến 100 ký tự.';
  if (code === 'OUT_OF_RANGE') {
    if (field.endsWith('timerSeconds')) return 'Hẹn giờ từ 10 đến 86400 giây.';
    if (field === 'general.servings') return 'Nhập từ 1 đến 50 khẩu phần.';
    return 'Nhập số phút từ 0 đến 1440.';
  }
  if (code === 'REQUIRED' && field === 'ingredients') return 'Thêm ít nhất một nguyên liệu.';
  if (code === 'REQUIRED' && field === 'steps') return 'Thêm ít nhất một bước nấu.';
  const messages: Record<string, string> = {
    REQUIRED: 'Bổ sung thông tin này.', TOO_SHORT: 'Nội dung chưa đủ dài.', TOO_LONG: 'Nội dung vượt giới hạn ký tự.',
    TOO_MANY: 'Có quá nhiều lựa chọn hoặc mục nhập. Hãy giảm số lượng.',
    TOTAL_TIME_ZERO: 'Tổng thời gian phải lớn hơn 0.',
    INACTIVE_OPTION: 'Lựa chọn này đã ngừng sử dụng. Hãy chọn giá trị khác.',
    UNKNOWN_OPTION: 'Lựa chọn này không còn tồn tại. Hãy chọn giá trị khác.',
    INVALID_QUANTITY: 'Nhập lượng lớn hơn 0, ví dụ 1/2 hoặc 0,5.',
    INVALID_VIDEO_URL: 'Dùng liên kết video HTTPS từ YouTube hoặc TikTok.',
    DUPLICATE_INGREDIENT: 'Nguyên liệu này đã có trong nhóm. Bạn có thể giữ cả hai hoặc gộp lượng vào một dòng rồi xóa dòng còn lại.',
  };
  return messages[code] ?? 'Kiểm tra giá trị này.';
}
