import { useState, type ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { CalorieValue } from '@/features/nutrition';
import { strings } from '@/features/search/strings.vi';
import type { RecipeCard as RecipeCardType } from '@/features/search/types';
import { Icon } from './Icon';
import { RecipeMeta } from './RecipeMeta';

export interface RecipeCardProps {
  recipe: RecipeCardType;
  horizontal?: boolean;
  featured?: boolean;
  badge?: string;
  className?: string;
  /** Top-right of the card (`wk-card__save`): the save icon of 080, put there by the page that lists the cards. */
  actions?: ReactNode;
  /** Loads the photo only near the screen, for long lists of cards. */
  lazyImage?: boolean;
}

export function RecipeCard({
  recipe,
  horizontal = false,
  featured = false,
  badge,
  className = '',
  actions,
  lazyImage = false,
}: RecipeCardProps) {
  const [failedUrl, setFailedUrl] = useState<string | null>(null);
  const showCoverImage = Boolean(recipe.coverImageUrl && failedUrl !== recipe.coverImageUrl);

  const photoBaseClass = featured
    ? 'wk-photo min-[901px]:!aspect-[16/10] max-[900px]:w-[38%] max-[900px]:!aspect-auto max-[900px]:min-h-[120px] max-[900px]:flex-none'
    : 'wk-photo';

  return (
    <article
      className={`wk-card ${horizontal ? 'wk-card--horizontal' : ''} ${featured ? 'max-[900px]:flex-row' : ''} ${className}`.trim()}
    >
      {actions && <div className="wk-card__save">{actions}</div>}
      <div className={showCoverImage ? photoBaseClass : `${photoBaseClass} wk-photo--cream`}>
        {showCoverImage && recipe.coverImageUrl ? (
          <img
            src={recipe.coverImageUrl}
            alt={strings.recipeCard.imageAlt(recipe.title)}
            loading={lazyImage ? 'lazy' : undefined}
            onError={() => setFailedUrl(recipe.coverImageUrl)}
            className="h-full w-full object-cover"
          />
        ) : (
          <span className="wx-photo-empty" role="img" aria-label={strings.recipeCard.defaultImageAlt}>
            <Icon name="bowl" />
          </span>
        )}
        {/* 090 T089: AI estimate per serving, with its short disclaimer (FR-016) */}
        {recipe.kcal != null && (
          <span className="wx-card-kcal">
            <Icon name="flame" size={16} />
            <CalorieValue kcal={recipe.kcal} compact />
          </span>
        )}
      </div>

      <div className="wk-card__body wx-card-body">
        {badge && (
          <span className="wk-badge wk-badge--ai justify-self-start">
            <svg className="wk-icon wk-icon--16" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M12 17v5" />
              <path d="M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z" />
            </svg>
            {badge}
          </span>
        )}
        <h3
          className={`wk-card__title wx-card-title ${featured ? 'min-[901px]:text-[26px] min-[901px]:leading-[32px] max-[900px]:text-[17px] max-[900px]:leading-[22px]' : ''}`.trim()}
        >
          <Link to={`/recipes/${recipe.id}`} state={{ title: recipe.title }} style={{ color: 'inherit' }} title={recipe.title}>
            {recipe.title}
          </Link>
        </h3>
        {recipe.conflicts && recipe.conflicts.length > 0 && (
          <div className="wk-chips mt-ds-1">
            {recipe.conflicts.map((conflict) => (
              <span key={conflict.name} className="wk-chip wk-chip--allergen">
                <svg className="wk-icon wk-icon--16" viewBox="0 0 24 24" aria-hidden="true">
                  <path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3" />
                  <path d="M12 9v4" />
                  <path d="M12 17h.01" />
                </svg>
                {strings.recipeCard.conflictBadge(conflict.name)}
              </span>
            ))}
          </div>
        )}
        <RecipeMeta recipe={recipe} />
      </div>
    </article>
  );
}
