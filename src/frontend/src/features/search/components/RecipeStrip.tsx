import { useEffect, useRef } from 'react';
import { RecipeSaveButton } from '@/features/collections/components/RecipeSaveButton';
import { RecipeCard } from '@/shared/ui/RecipeCard';
import { useMovingStrip, type StripDirection } from '../hooks/useMovingStrip';
import type { RecipeCard as RecipeCardType } from '../types';

interface Props {
  /** Id of the heading that names the list. */
  labelledBy: string;
  recipes: RecipeCardType[];
  direction: StripDirection;
  paused: boolean;
  /** Tells whether the strip moves by itself, i.e. whether a pause button makes sense. */
  onMovableChange: (movable: boolean) => void;
}

/** Recipe cards in one line that goes by itself; a plain scrollable line when it cannot or must not move. */
export function RecipeStrip({ labelledBy, recipes, direction, paused, onMovableChange }: Props) {
  const ref = useRef<HTMLUListElement>(null);
  const { movable, handlers } = useMovingStrip(ref, { direction, paused });

  useEffect(() => onMovableChange(movable), [movable, onMovableChange]);

  return (
    <ul ref={ref} className={`wx-strip${movable ? ' is-movable' : ''}`} aria-labelledby={labelledBy} {...handlers}>
      {recipes.map((recipe) => (
        <li key={recipe.id}>
          <RecipeCard recipe={recipe} lazyImage actions={<RecipeSaveButton recipeId={recipe.id} />} />
        </li>
      ))}
    </ul>
  );
}
