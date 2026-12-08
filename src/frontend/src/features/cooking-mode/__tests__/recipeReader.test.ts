import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError, api } from '@/shared/api/client';
import { ApiRecipeReader, type RecipeDetailWire } from '../adapters/recipeReader';

const detail: RecipeDetailWire = {
  id: 42,
  status: 'PUBLISHED',
  title: 'Canh chua cá lóc',
  servings: 4,
  ingredientGroups: [
    { name: null, items: [{ ingredientId: 7, name: 'Cá lóc', quantity: 500, unit: { code: 'g', name: 'gam' }, amountText: null, note: null, optional: false }] },
    { name: 'Gia vị', items: [{ ingredientId: 7, name: 'Cá lóc', quantity: null, unit: null, amountText: 'ít', note: 'khúc đuôi', optional: true }] },
  ],
  steps: [
    { position: 2, content: 'Nấu canh.', timerSeconds: 600, imageUrls: [] },
    { position: 1, content: 'Sơ chế cá.', timerSeconds: null, imageUrls: ['/api/v1/media/a.webp'] },
  ],
};

const reader = new ApiRecipeReader();
afterEach(() => vi.restoreAllMocks());

describe('ApiRecipeReader', () => {
  it('maps GET /recipes/{id} to a cooking snapshot', async () => {
    const get = vi.spyOn(api, 'get').mockResolvedValue(detail);
    const res = await reader.loadPublished('42');

    expect(get).toHaveBeenCalledWith('/recipes/42');
    if (res.kind !== 'READY') throw new Error(res.kind);
    const s = res.snapshot;
    expect(s.recipeId).toBe('42');
    expect(s.baseServings).toBe(4);
    expect(s.steps.map((x) => x.instructionText)).toEqual(['Sơ chế cá.', 'Nấu canh.']);
    expect(s.steps[0].images[0].url).toBe('/api/v1/media/a.webp');
    expect(s.steps[1].timerSeconds).toBe(600);
    expect(s.ingredients.map((i) => i.rowId)).toEqual(['ing-1', 'ing-2']);
    expect(s.ingredients[0]).toMatchObject({ amountText: '500 gam', groupName: null });
    expect(s.ingredients[1]).toMatchObject({ amountText: 'ít', groupName: 'Gia vị', isOptional: true });
  });

  it('treats 404, a draft and a non-numeric id as unavailable', async () => {
    vi.spyOn(api, 'get').mockRejectedValueOnce(new ApiError({ status: 404, title: 'Not Found' }));
    expect((await reader.loadPublished('1')).kind).toBe('UNAVAILABLE');

    vi.spyOn(api, 'get').mockResolvedValueOnce({ ...detail, status: 'DRAFT' });
    expect((await reader.loadPublished('1')).kind).toBe('UNAVAILABLE');

    expect((await reader.loadPublished('abc')).kind).toBe('UNAVAILABLE');
  });

  it('reports network and invalid data errors', async () => {
    vi.spyOn(api, 'get').mockRejectedValueOnce(new TypeError('Failed to fetch'));
    expect(await reader.loadPublished('1')).toEqual({ kind: 'NETWORK_ERROR', retryable: true });

    vi.spyOn(api, 'get').mockResolvedValueOnce({ ...detail, steps: [] });
    expect(await reader.loadPublished('1')).toEqual({ kind: 'INVALID_DATA', retryable: false });
  });
});
