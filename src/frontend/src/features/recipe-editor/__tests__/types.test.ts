import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { http, HttpResponse } from 'msw';
import { describe, expect, expectTypeOf, it } from 'vitest';
import { server } from '@/test/server';
import { recipeDetailApi } from '../../recipe-detail/api';
import type { RecipeDetail } from '../../recipe-detail/types';
import { recipeEditorApi } from '../api';
import { draftInput, fromRecipeDraft, withRowKeys } from '../lib/draftDocument';
import { validateDraft } from '../model';
import type { Difficulty, IngredientRow, MyRecipeCard, RecipeDraft, RecipeDraftInput, RecipeStatus, VideoPlatform } from '../types';
import { nullableDetail, nullableDraft } from './dtoFixtures';

const statuses = ['DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED', 'REVISION_REQUESTED', 'ARCHIVED'] as const satisfies readonly RecipeStatus[];
const difficulties = ['EASY', 'MEDIUM', 'HARD'] as const satisfies readonly Difficulty[];
const platforms = ['YOUTUBE', 'TIKTOK'] as const satisfies readonly VideoPlatform[];

function javaEnum(name: string) {
  const source = readFileSync(resolve('../backend/wikicook-app/src/main/java/com/wikicook/recipe/domain', `${name}.java`), 'utf8');
  return source.match(/public enum \w+\s*\{([^;}]*)/)?.[1].match(/\b[A-Z][A-Z_]+\b/g);
}

describe('060 T004 wire types and nullable draft DTOs', () => {
  it('shares exact enums with the current backend and rejects the obsolete status at compile time', () => {
    expect(javaEnum('RecipeStatus')).toEqual(statuses);
    expect(javaEnum('Difficulty')).toEqual(difficulties);
    expect(javaEnum('VideoPlatform')).toEqual(platforms);
    expectTypeOf<RecipeDetail['status']>().toEqualTypeOf<RecipeStatus>();
    expectTypeOf<RecipeDetail['difficulty']>().toEqualTypeOf<Difficulty | null>();
    expectTypeOf<'PENDING_REVIEW'>().not.toMatchTypeOf<RecipeStatus>();
    expectTypeOf<'OTHER'>().not.toMatchTypeOf<VideoPlatform>();
    expectTypeOf<RecipeDetail['video']>().toEqualTypeOf<{ url: string; platform: VideoPlatform } | null>();
    expectTypeOf<'clientKey'>().not.toMatchTypeOf<keyof IngredientRow>();
    expectTypeOf<'lastMessage'>().not.toMatchTypeOf<keyof RecipeDraft>();
    expectTypeOf<'lastMessage'>().toMatchTypeOf<keyof MyRecipeCard>();
    expectTypeOf<RecipeDraftInput['video']>().toEqualTypeOf<{ url?: string | null } | null | undefined>();
  });

  it('reads nullable private detail and draft responses without filling missing business values', async () => {
    server.use(
      http.get('/api/v1/recipes/44004', () => HttpResponse.json(nullableDetail())),
      http.get('/api/v1/recipes/44004/draft', () => HttpResponse.json(nullableDraft())),
    );
    expect(await recipeDetailApi.get(44004)).toEqual(nullableDetail());
    expect(await recipeEditorApi.get(44004)).toEqual(nullableDraft());
  });

  it('round-trips null quantities and general fields, stripping only client/server metadata on save', async () => {
    const wire = nullableDraft();
    const saved = structuredClone(wire);
    let body: RecipeDraftInput | undefined;
    server.use(http.put('/api/v1/recipes/44004/draft', async ({ request }) => {
      body = await request.json() as RecipeDraftInput;
      return HttpResponse.json({ ...saved, version: saved.version + 1 });
    }));
    const editable = withRowKeys(fromRecipeDraft(wire));
    const payload = draftInput(editable);
    const response = await recipeEditorApi.save(44004, payload);
    expect(body).toEqual(JSON.parse(JSON.stringify(payload)));
    expect(body?.general.title).toBeNull();
    expect(body?.general.difficulty).toBeNull();
    expect(body?.ingredients[0].quantityText).toBeNull();
    expect(body?.ingredients[0]).not.toHaveProperty('clientKey');
    expect(body?.ingredients[0]).not.toHaveProperty('ingredientName');
    expect(body?.ingredients[0]).not.toHaveProperty('proposed');
    expect(body).not.toHaveProperty('status');
    expect(response.version).toBe(3);
    expect(fromRecipeDraft(response).ingredients[0].quantityText).toBeNull();
    expect(wire).toEqual(saved);
  });

  it('keeps null fields incomplete for validation and accepts an empty qualitative quantity', () => {
    const draft = nullableDraft();
    const issues = validateDraft(draft, null, { cuisines: [], categories: [], methods: [], tags: [], equipment: [],
      units: [{ id: 26, code: 'to_taste', name: 'vừa đủ', requiresQuantity: false }] });
    expect(issues).toContainEqual({ step: 1, field: 'general.title', code: 'REQUIRED' });
    expect(issues).toContainEqual({ step: 1, field: 'general.difficulty', code: 'REQUIRED' });
    expect(issues.some(issue => issue.field === 'ingredients[0].quantityText')).toBe(false);
    expect(draft.general.title).toBeNull();
    expect(draft.general.difficulty).toBeNull();
  });
});
