import type { RecipeDetail, RecipeIngredient } from '../../features/recipe-detail/types';
import { videoPreview, type EditorOptions, type RecipeDraft } from '../../features/recipe-editor/model';

/** The 060 OpenAPI RecipeDetail example, recreated for each mock instance. */
export function recipeDetailExample(): RecipeDetail {
  return {
    id: 101, status: 'PUBLISHED', title: 'Gà kho gừng', description: 'Món kho đậm đà cho ngày mưa',
    coverImageUrl: 'https://cdn.example.com/recipes/101.jpg',
    cuisine: { id: 1, slug: 'viet-nam', name: 'Việt Nam' }, category: { id: 4, slug: 'mon-kho', name: 'Món kho' },
    methods: [{ id: 15, slug: 'kho', name: 'Kho' }], tags: [], equipment: [], difficulty: 'EASY',
    prepTimeMinutes: 10, cookTimeMinutes: 15, totalTimeMinutes: 25, servings: 3, ratingAvg: 4.7, reviewCount: 88,
    ingredientGroups: [{ name: null, items: [
      { ingredientId: 12, name: 'Thịt gà', quantity: 500, unit: { code: 'g', name: 'g' }, amountText: '500', note: 'chặt miếng', optional: false },
      { ingredientId: 31, name: 'Gừng', quantity: 1, unit: { code: 'cu', name: 'củ' }, amountText: '1', note: null, optional: false },
    ] }],
    steps: [
      { position: 1, title: null, content: 'Ướp gà với gừng và nước mắm 15 phút.', timerSeconds: 900, imageUrls: [] },
      { position: 2, title: null, content: 'Kho lửa nhỏ đến khi sệt.', timerSeconds: null, imageUrls: [] },
    ],
    video: null, author: { id: 1, displayName: 'WikiCook' }, source: { name: 'angingon.com', url: 'https://angingon.com/ga-kho-gung' },
    publishedAt: '2026-11-08T10:00:00Z', isOwner: false,
  };
}

/** Backend permits nulls on incomplete private drafts; the existing public FE type is narrower (T004). */
type MockDetail = Omit<RecipeDetail, 'title' | 'difficulty'> & {
  title: string | null; difficulty: RecipeDetail['difficulty'] | null;
};

/** Read-side NUMERIC(10,3) conversion, matching QuantityParser rounding without changing editor validation. */
function quantity(text = ''): number | null {
  const value = text.trim();
  const decimal = /^(\d{1,10})(?:[.,](\d{1,10}))?$/.exec(value);
  let rounded: bigint;
  if (decimal) {
    const digits = (decimal[2] ?? '').padEnd(4, '0');
    rounded = BigInt(decimal[1]) * 1000n + BigInt(digits.slice(0, 3)) + (digits[3] >= '5' ? 1n : 0n);
  } else {
    const fraction = /^(?:(\d{1,7})\s+)?(\d{1,7})\/(\d{1,7})$/.exec(value);
    if (!fraction || BigInt(fraction[3]) === 0n) return null;
    const denominator = BigInt(fraction[3]);
    const part = (2n * BigInt(fraction[2]) * 1000000n + denominator) / (2n * denominator);
    rounded = (BigInt(fraction[1] ?? '0') * 1000000n + part + 500n) / 1000n;
  }
  return rounded > 0n && rounded <= 9999999999n ? Number(rounded) / 1000 : null;
}

export function draftDetail(draft: RecipeDraft & { publishedAt?: string | null }, options: EditorOptions, catalogue: { id: number; name: string }[],
  author: RecipeDetail['author'], isOwner: boolean): MockDetail {
  const { general } = draft;
  // RecipeDetailService puts ungrouped rows first; names are not editor-normalized on the read side.
  const byGroup = new Map<string | null, RecipeIngredient[]>([[null, []]]);
  for (const row of draft.ingredients) {
    // Unsaved proposals without a catalogue ID cannot be persisted recipe_ingredients rows.
    if (row.ingredientId == null) continue;
    const groupName = row.groupName ?? '';
    const name = groupName.trim() ? groupName : null;
    const unit = options.units.find(unit => unit.id === row.unitId);
    const items = byGroup.get(name) ?? [];
    items.push({ ingredientId: row.ingredientId, name: catalogue.find(item => item.id === row.ingredientId)?.name ?? row.ingredientName ?? '',
      quantity: quantity(row.quantityText ?? ''), unit: { code: unit?.code ?? '', name: unit?.name ?? '' },
      amountText: row.quantityText ?? null, note: row.note ?? null, optional: row.optional ?? false });
    byGroup.set(name, items);
  }
  const pick = (ids: number[], list: EditorOptions['tags']) => list.filter(option => ids.includes(option.id));
  const videoUrl = draft.video?.url.trim();
  const embed = videoUrl ? videoPreview(videoUrl) : null;
  return {
    id: draft.id, status: draft.status, title: general.title ?? null, description: general.description ?? null,
    coverImageUrl: draft.coverImageUrl ?? null,
    cuisine: options.cuisines.find(option => option.id === general.cuisineId) ?? null,
    category: options.categories.find(option => option.id === general.categoryId) ?? null,
    methods: pick(general.methodIds ?? [], options.methods), tags: pick(general.tagIds ?? [], options.tags),
    equipment: pick(draft.equipmentIds, options.equipment), difficulty: general.difficulty ?? null,
    prepTimeMinutes: general.prepTimeMinutes ?? null, cookTimeMinutes: general.cookTimeMinutes ?? null,
    totalTimeMinutes: (general.prepTimeMinutes ?? 0) + (general.cookTimeMinutes ?? 0), servings: general.servings ?? null,
    ratingAvg: null, reviewCount: 0,
    ingredientGroups: [...byGroup].filter(([, items]) => items.length).map(([name, items]) => ({ name, items })),
    steps: draft.steps.map((step, index) => ({ position: index + 1, title: null, content: step.content ?? null,
      timerSeconds: step.timerSeconds ?? null, imageUrls: [] })),
    video: embed && videoUrl ? { url: videoUrl, platform: embed.startsWith('https://www.tiktok.com/') ? 'TIKTOK' : 'YOUTUBE' } : null,
    author, source: null, publishedAt: draft.publishedAt ?? null, isOwner,
  };
}
