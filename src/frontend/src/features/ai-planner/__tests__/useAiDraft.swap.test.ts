import { act, renderHook } from '@testing-library/react';
import type { MockInstance } from 'vitest';
import { alternativesFor, clearAllAiDrafts, useAiDraft } from '../hooks/useAiDraft';
import type { AlternativeOption, DraftResponse, GenerateRequest } from '../types';
import { draftResponse, WEEK } from './fixtures';

const option = (recipeId: number, recipeName = `Món ${recipeId}`): AlternativeOption => ({
  recipeId,
  recipeName,
  coverImageUrl: `/img/${recipeId}.jpg`,
  totalTimeMinutes: 20,
  cuisineName: 'Việt Nam',
  dietType: 'NONE',
});

const request = (servings: number | null): GenerateRequest => ({
  requestId: draftResponse().requestId,
  days: ['MONDAY', 'TUESDAY'],
  meals: ['BREAKFAST', 'LUNCH', 'DINNER'],
  constraints: { allergenIds: [], excludedIngredientIds: [], dietType: 'NONE', servings, maxCookTimeMinutes: null, preferredCuisineIds: [] },
});

const withAlternatives = (overrides: Partial<DraftResponse> = {}) =>
  draftResponse({
    alternatives: [
      { day: 'MONDAY', meal: 'BREAKFAST', options: [option(31), option(8), option(32)] },
      { day: 'MONDAY', meal: 'LUNCH', options: [option(51)] },
    ],
    ...overrides,
  });

let fetchSpy: MockInstance<typeof fetch>;

beforeEach(() => {
  fetchSpy = vi.spyOn(globalThis, 'fetch');
});

afterEach(() => {
  // SC-010: swapping never calls the server, so it works offline too
  expect(fetchSpy).not.toHaveBeenCalled();
  fetchSpy.mockRestore();
  clearAllAiDrafts();
});

function setup(draft: DraftResponse, servings: number | null = 4) {
  const hook = renderHook(() => useAiDraft(WEEK));
  act(() => hook.result.current.setDraft(draft, request(servings)));
  return hook;
}

describe('useAiDraft swap (T086a, US7-10, FR-039, FR-040)', () => {
  it('replaces the dish of the meal, keeping the draft servings and the label AI', () => {
    const { result } = setup(withAlternatives());

    act(() => result.current.swap('MONDAY:BREAKFAST', option(31, 'Cháo gà')));

    const dish = result.current.draft?.items.find((i) => i.day === 'MONDAY' && i.meal === 'BREAKFAST');
    expect(dish).toEqual({
      day: 'MONDAY',
      meal: 'BREAKFAST',
      recipeId: 31,
      recipeName: 'Cháo gà',
      coverImageUrl: '/img/31.jpg',
      totalTimeMinutes: 20,
      servings: 4,
      source: 'AI',
      dietType: 'NONE',
    });
    expect(result.current.draft?.remaining).toBe(3);
  });

  it('fills a "Chọn món" meal, labelled Auto on a backup draft', () => {
    const { result } = setup(withAlternatives({ mode: 'AUTO', notice: 'AUTO_NO_AI' }), null);

    act(() => result.current.swap('MONDAY:LUNCH', option(51)));

    expect(result.current.draft?.chooseSlots).toEqual([]);
    expect(result.current.draft?.items.find((i) => i.meal === 'LUNCH')).toMatchObject({ recipeId: 51, source: 'AUTO', servings: null });
  });

  it('alternativesFor gives the options of a meal; the list stays as sent, it is not ranked again after a swap', () => {
    const { result } = setup(withAlternatives());
    const draft = result.current.draft as DraftResponse;

    expect(alternativesFor(draft, { day: 'MONDAY', meal: 'BREAKFAST' }).map((o) => o.recipeId)).toEqual([31, 8, 32]);
    expect(alternativesFor(draft, { day: 'SUNDAY', meal: 'DINNER' })).toEqual([]);
    expect(alternativesFor(draftResponse(), { day: 'MONDAY', meal: 'BREAKFAST' })).toEqual([]);

    act(() => result.current.swap('MONDAY:BREAKFAST', option(31)));
    expect(alternativesFor(result.current.draft as DraftResponse, { day: 'MONDAY', meal: 'BREAKFAST' }).map((o) => o.recipeId)).toEqual([31, 8, 32]);
  });
});
