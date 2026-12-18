import { useContext, useEffect, useId, useState } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { Icon } from '@/shared/ui/Icon';
import { nutritionApi } from '../api/nutritionApi';
import { vi } from '../strings.vi';
import type { RecipeAllergen } from '../types';

type Loaded =
  | { recipeId: number; status: 'error' }
  /** `accountId` is who asked: `inMyProfile` is only true of that reader. */
  | { recipeId: number; status: 'ok'; accountId: number | null; allergens: RecipeAllergen[] }
  | { recipeId: null; status: 'loading' };

function unique(allergens: RecipeAllergen[]): RecipeAllergen[] {
  const seen = new Set<string>();
  return allergens.filter((allergen) => !seen.has(allergen.code) && seen.add(allergen.code));
}

/**
 * Allergen warnings of a recipe (US4, FR-017): from the ingredient catalogue, never from the AI, in a region of its
 * own outside the nutrition block. An allergen of the reader's profile carries an icon and words, not only a colour
 * (FR-018, NFR-008). When the list cannot be loaded it says nothing rather than "no allergens". The list is asked
 * again when the signed-in account changes: after a reload the session is restored only after the first request.
 */
export function AllergenArea({ recipeId }: { recipeId: number }) {
  const titleId = useId();
  // optional: without an `AuthProvider` the reader is a guest
  const accountId = useContext(AuthContext)?.account?.id ?? null;
  const [answer, setAnswer] = useState<Loaded>({ recipeId: null, status: 'loading' });
  // an answer for another recipe counts as still loading
  const loaded: Loaded = answer.recipeId === recipeId ? answer : { recipeId: null, status: 'loading' };

  useEffect(() => {
    let active = true;
    nutritionApi.getAllergens(recipeId).then(
      (result) => active && setAnswer({ recipeId, status: 'ok', accountId, allergens: unique(result.allergens) }),
      // a list already shown for this recipe stays when asking again fails
      () => active && setAnswer((shown) => (shown.recipeId === recipeId && shown.status === 'ok' ? shown : { recipeId, status: 'error' })),
    );
    return () => {
      active = false;
    };
  }, [recipeId, accountId]);

  return (
    <section className="wk-allergens" aria-labelledby={titleId} style={{ display: 'grid', gap: 'var(--space-2)' }}>
      <h2 id={titleId} className="wk-h3">
        {vi.allergenTitle}
      </h2>
      <p className="wk-small wk-muted">{vi.allergenSource}</p>
      {loaded.status === 'ok' && loaded.allergens.length > 0 && (
        <ul className="wk-chips" style={{ listStyle: 'none', margin: 0, padding: 0 }}>
          {loaded.allergens.map((allergen) => {
            // never show another reader's mark while the list is asked again
            const mine = allergen.inMyProfile && loaded.accountId === accountId;
            return (
              <li key={allergen.code}>
                <span
                  className="wk-chip wk-chip--allergen"
                  style={mine ? { outline: '2px solid var(--color-danger)' } : undefined}
                >
                  <Icon name="warning" size={16} />
                  <span>{allergen.name}</span>
                  {mine && (
                    <>
                      {' · '}
                      <strong>{vi.inMyProfile}</strong>
                    </>
                  )}
                </span>
              </li>
            );
          })}
        </ul>
      )}
      {loaded.status === 'ok' && loaded.allergens.length === 0 && (
        <p className="wk-small">
          <Icon name="info" size={16} /> {vi.noAllergens}
        </p>
      )}
    </section>
  );
}
