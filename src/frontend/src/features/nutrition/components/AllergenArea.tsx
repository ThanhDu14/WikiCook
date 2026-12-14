import { useEffect, useId, useState } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { nutritionApi } from '../api/nutritionApi';
import { vi } from '../strings.vi';
import type { RecipeAllergen } from '../types';

type Loaded =
  | { recipeId: number; status: 'error' }
  | { recipeId: number; status: 'ok'; allergens: RecipeAllergen[] }
  | { recipeId: null; status: 'loading' };

function unique(allergens: RecipeAllergen[]): RecipeAllergen[] {
  const seen = new Set<string>();
  return allergens.filter((allergen) => !seen.has(allergen.code) && seen.add(allergen.code));
}

/**
 * Allergen warnings of a recipe (US4, FR-017): from the ingredient catalogue, never from the AI, in a region of its
 * own outside the nutrition block. An allergen of the reader's profile carries an icon and words, not only a colour
 * (FR-018, NFR-008). When the list cannot be loaded it says nothing rather than "no allergens".
 */
export function AllergenArea({ recipeId }: { recipeId: number }) {
  const titleId = useId();
  const [answer, setAnswer] = useState<Loaded>({ recipeId: null, status: 'loading' });
  // an answer for another recipe counts as still loading
  const loaded: Loaded = answer.recipeId === recipeId ? answer : { recipeId: null, status: 'loading' };

  useEffect(() => {
    let active = true;
    nutritionApi.getAllergens(recipeId).then(
      (result) => active && setAnswer({ recipeId, status: 'ok', allergens: unique(result.allergens) }),
      () => active && setAnswer({ recipeId, status: 'error' }),
    );
    return () => {
      active = false;
    };
  }, [recipeId]);

  return (
    <section className="wk-allergens" aria-labelledby={titleId} style={{ display: 'grid', gap: 'var(--space-2)' }}>
      <h2 id={titleId} className="wk-h3">
        {vi.allergenTitle}
      </h2>
      <p className="wk-small wk-muted">{vi.allergenSource}</p>
      {loaded.status === 'ok' && loaded.allergens.length > 0 && (
        <ul className="wk-chips" style={{ listStyle: 'none', margin: 0, padding: 0 }}>
          {loaded.allergens.map((allergen) => (
            <li key={allergen.code}>
              <span
                className="wk-chip wk-chip--allergen"
                style={allergen.inMyProfile ? { outline: '2px solid var(--color-danger)' } : undefined}
              >
                <Icon name="warning" size={16} />
                <span>{allergen.name}</span>
                {allergen.inMyProfile && (
                  <>
                    {' · '}
                    <strong>{vi.inMyProfile}</strong>
                  </>
                )}
              </span>
            </li>
          ))}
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
