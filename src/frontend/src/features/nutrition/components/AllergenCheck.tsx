import { useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { nutritionApi } from '../api/nutritionApi';
import { vi } from '../strings.vi';

/**
 * Shown after the reader saves the recipe or adds it to the shopping list: whether it holds an allergen of their
 * profile (from the checked ingredient catalogue, never the AI, FR-017/FR-018), then the ingredients of the recipe.
 */
export function AllergenCheck({ recipeId, ingredients }: { recipeId: number; ingredients: string[] }) {
  const [mine, setMine] = useState<string[] | null>(null);

  useEffect(() => {
    let active = true;
    nutritionApi.getAllergens(recipeId).then(
      (result) => {
        if (!active) return;
        const names = result.allergens.filter((a) => a.inMyProfile).map((a) => a.name);
        setMine([...new Set(names)]);
      },
      () => active && setMine(null),
    );
    return () => {
      active = false;
    };
  }, [recipeId]);

  if (mine === null) return null;
  const list = [...new Set(ingredients)].join(', ');
  return mine.length > 0 ? (
    <Banner tone="danger" alert title={vi.allergenCheck.conflict(mine.join(', '))}>
      {list && <p className="wk-small">{vi.allergenCheck.ingredients(list)}</p>}
    </Banner>
  ) : (
    <Banner tone="success" title={vi.allergenCheck.clear}>
      {list && <p className="wk-small">{vi.allergenCheck.ingredients(list)}</p>}
    </Banner>
  );
}
