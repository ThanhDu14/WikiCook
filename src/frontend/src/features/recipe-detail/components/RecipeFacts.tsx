import { DifficultyIcon } from '@/shared/ui/DifficultyIcon';
import { Icon } from '@/shared/ui/Icon';
import { DIFFICULTY, minutesLabel, ratingLabel } from '../lib/format';
import { detailText } from '../strings.vi';
import type { RecipeDetail } from '../types';

/** Time, difficulty, servings and rating at a glance, with the share of preparing and cooking in the total time. */
export function RecipeFacts({ recipe }: { recipe: RecipeDetail }) {
  const { totalTimeMinutes, difficulty, servings, ratingAvg, reviewCount } = recipe;
  const prep = recipe.prepTimeMinutes ?? 0;
  const cook = recipe.cookTimeMinutes ?? 0;
  return (
    <div className="wx-facts">
      <ul className="wx-facts__list">
        {totalTimeMinutes != null && (
          <li>
            <Icon name="clock" size={24} />
            <span>{minutesLabel(totalTimeMinutes)}</span>
          </li>
        )}
        <li>
          <DifficultyIcon difficulty={difficulty ?? null} />
          <span>{difficulty == null ? detailText.noDifficulty : DIFFICULTY[difficulty]}</span>
        </li>
        {servings != null && (
          <li>
            <Icon name="users" size={24} />
            <span>{detailText.servings(servings)}</span>
          </li>
        )}
        {ratingAvg != null && (
          <li className="wx-facts__rating">
            <Icon name="star" size={24} />
            <span>{ratingLabel(ratingAvg)}</span>
            <small>{detailText.reviewCount(reviewCount)}</small>
          </li>
        )}
      </ul>
      {/* with one part only, the total above already says it */}
      {prep > 0 && cook > 0 && (
        <div className="wx-time">
          <div className="wx-time__bar" aria-hidden="true">
            <span className="is-prep" style={{ flexGrow: prep }} />
            <span className="is-cook" style={{ flexGrow: cook }} />
          </div>
          <ul className="wx-time__legend">
            <li className="is-prep">{detailText.prep(minutesLabel(prep))}</li>
            <li className="is-cook">{detailText.cook(minutesLabel(cook))}</li>
          </ul>
        </div>
      )}
    </div>
  );
}
