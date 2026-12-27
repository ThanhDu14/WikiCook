import { strings } from '@/features/search/strings.vi';
import type { RecipeCard } from '@/features/search/types';
import { DifficultyIcon } from './DifficultyIcon';
import { Icon } from './Icon';

const RATING = new Intl.NumberFormat('vi-VN', { minimumFractionDigits: 1, maximumFractionDigits: 1 });

/** The featured card embedded in the home page (nginx `home.js`) has no rating. */
type Facts = Pick<RecipeCard, 'totalTimeMinutes' | 'difficulty'> & Partial<Pick<RecipeCard, 'ratingAvg' | 'reviewCount'>>;

/** Time, difficulty and rating of a recipe in one line; what the recipe does not have is left out. */
export function RecipeMeta({ recipe }: { recipe: Facts }) {
  const { totalTimeMinutes, difficulty, ratingAvg = null, reviewCount = 0 } = recipe;
  return (
    <div className="wk-meta wx-recipe-meta">
      {totalTimeMinutes > 0 && (
        <span>
          <Icon name="clock" size={16} />
          {strings.recipeCard.timeMinutes(totalTimeMinutes)}
        </span>
      )}
      <span>
        <DifficultyIcon difficulty={difficulty} size={16} />
        {strings.difficulty[difficulty] ?? difficulty}
      </span>
      {ratingAvg !== null && reviewCount > 0 && (
        <span className="wk-rating" role="img" aria-label={strings.recipeCard.ratingAriaLabel(RATING.format(ratingAvg), reviewCount)}>
          <Icon name="star" size={16} />
          <strong>{RATING.format(ratingAvg)}</strong>
          <span>({reviewCount})</span>
        </span>
      )}
    </div>
  );
}
