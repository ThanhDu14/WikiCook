import { useContext, useEffect, useState } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { nutritionApi } from '../api/nutritionApi';
import type { RecipeAllergen } from '../types';

type Loaded =
  | { recipeId: number; status: 'error' }
  /** `accountId` is who asked: `inMyProfile` is only true of that reader. */
  | { recipeId: number; status: 'ok'; accountId: number | null; allergens: RecipeAllergen[] };

/** `accountId` is the reader now; an allergen is `inMyProfile` only when the answer was given to that same reader. */
export type AllergenAnswer = { accountId: number | null } & (
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'ok'; allergens: RecipeAllergen[] }
);

function unique(allergens: RecipeAllergen[]): RecipeAllergen[] {
  const seen = new Set<string>();
  return allergens.filter((allergen) => !seen.has(allergen.code) && seen.add(allergen.code));
}

/**
 * The allergens of a recipe (US4, FR-017), from the ingredient catalogue, never from the AI; `null` asks nothing. The
 * list is asked again when the signed-in account changes: after a reload the session is restored only after the first
 * request.
 */
export function useRecipeAllergens(recipeId: number | null): AllergenAnswer {
  // optional: without an `AuthProvider` the reader is a guest
  const auth = useContext(AuthContext);
  const accountId = auth?.account?.id ?? null;
  const [loaded, setLoaded] = useState<Loaded | null>(null);

  useEffect(() => {
    if (recipeId === null) return undefined;
    let active = true;
    nutritionApi.getAllergens(recipeId).then(
      (result) => active && setLoaded({ recipeId, status: 'ok', accountId, allergens: unique(result.allergens) }),
      // A list already shown stays when asking again fails, but not for a reader who has just signed in: whether it
      // holds their allergens is unknown, and the page must say so.
      () =>
        active &&
        setLoaded((shown) =>
          shown?.recipeId === recipeId && shown.status === 'ok' && (accountId === null || shown.accountId === accountId)
            ? shown
            : { recipeId, status: 'error' },
        ),
    );
    return () => {
      active = false;
    };
  }, [recipeId, accountId]);

  // an answer for another recipe counts as still loading
  if (!loaded || loaded.recipeId !== recipeId) return { accountId, status: 'loading' };
  if (loaded.status === 'error') return { accountId, status: 'error' };
  const mine = loaded.accountId === accountId;
  // a signed-in answer without the mark: the backend could not read the profile, so nothing is known about this reader
  if (mine && accountId !== null && loaded.allergens.some((allergen) => allergen.inMyProfile === undefined)) {
    return { accountId, status: 'error' };
  }
  return {
    accountId,
    status: 'ok',
    allergens: loaded.allergens.map((allergen) => ({ ...allergen, inMyProfile: mine && allergen.inMyProfile === true })),
  };
}
