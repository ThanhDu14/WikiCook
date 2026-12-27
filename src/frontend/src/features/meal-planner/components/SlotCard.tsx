import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Icon as UiIcon } from '@/shared/ui/Icon';
import { vi } from '../strings.vi';
import type { Day, Meal, PlanItem } from '../types';
import { DishPhoto } from './DishPhoto';
import { Icon } from './Icon';
import { dishName } from '../lib/dishName';

interface Props {
  day: Day;
  meal: Meal;
  item: PlanItem;
  onOpen: () => void;
  /** A thumbnail beside the name when the meal has several dishes. */
  dense?: boolean;
  /** "Thay món" and "Xóa" right on a dish that is no longer available (US6-1, W-MP01 `wk-slot--needs`). */
  onReplace?: () => void;
  onRemove?: () => void;
  /** Touch layout (MP-01): the menu button always shows and is 44 px (NFR-003). */
  touch?: boolean;
}

/** Cooking time and servings; a draft dish without servings takes the household size when it is saved. */
function DishMeta({ item }: { item: PlanItem }) {
  return (
    <span className="mp-dish__meta">
      {item.totalTimeMinutes ? (
        <span>
          <UiIcon name="clock" size={16} />
          {vi.minutes(item.totalTimeMinutes)}
        </span>
      ) : null}
      {item.servings > 0 && (
        <span>
          <UiIcon name="users" size={16} />
          {vi.portions(item.servings)}
        </span>
      )}
    </span>
  );
}

/**
 * One dish of a meal, as in W-MP01: a card led by its picture (then name linking to the recipe, time and servings).
 * Clicking it opens its menu. The "⋮" menu button, its only control, stays out of sight until the dish is hovered
 * or focused, so the grid looks like the screen and still works with the keyboard (T045, NFR-003).
 * A dish whose recipe was archived or deleted keeps its name, does not link to the recipe and offers
 * "Thay món" and "Xóa" (T086, FR-020); its name explains the recipe was removed (US6-2).
 */
export function SlotCard({ day, meal, item, onOpen, dense = false, onReplace, onRemove, touch = false }: Props) {
  const [explained, setExplained] = useState(false);
  const label = vi.slotLabel(vi.dayLong[day], vi.mealLong[meal], item.recipeName);
  // the photo leads: over the name in the grid, large beside it on a phone, a thumbnail in a full meal
  const layout = touch ? 'mp-dish--touch' : dense ? 'mp-dish--dense' : '';
  const titleClass = 'wk-card__title line-clamp-2';
  return (
    // Clicking anywhere on the dish is a pointer shortcut; keyboard users reach the same menu through its button.
    // eslint-disable-next-line jsx-a11y/click-events-have-key-events, jsx-a11y/no-noninteractive-element-interactions
    <div
      role="group"
      aria-label={label}
      className="group relative cursor-pointer"
      onClick={(event) => {
        if (!(event.target as HTMLElement).closest('a, button')) onOpen();
      }}
    >
      <div className={`wk-card wk-card--compact mp-dish ${layout}`.trim()}>
        {item.available ? (
          <DishPhoto url={item.coverImageUrl} name={item.recipeName} />
        ) : (
          <div className="wk-photo wk-photo--cream" role="img" aria-label={vi.noPhoto}>
            <Icon name="warning" />
          </div>
        )}
        <div className="wk-card__body min-w-0">
          {item.available && item.recipeId ? (
            <Link to={`/recipes/${item.recipeId}`} className={titleClass} title={item.recipeName}>
              {dishName(item.recipeName)}
            </Link>
          ) : (
            <button
              type="button"
              className={titleClass}
              style={{ padding: 0, border: 0, background: 'transparent', textAlign: 'left', cursor: 'pointer' }}
              title={item.recipeName}
              aria-label={item.recipeName}
              onClick={() => setExplained(true)}
            >
              {dishName(item.recipeName)}
            </button>
          )}
          {item.available ? (
            <DishMeta item={item} />
          ) : (
            <span className="wk-caption" style={{ color: 'var(--color-danger)' }}>
              {vi.unavailable}
            </span>
          )}
          {item.source !== 'MANUAL' && (
            <span className="wk-badge wk-badge--ai" style={{ justifySelf: 'start' }}>
              {item.source === 'AI' ? vi.sourceAi : vi.sourceAuto}
            </span>
          )}
        </div>
      </div>
      {!item.available && explained && (
        <p role="status" className="wk-caption" style={{ marginTop: 4 }}>
          {vi.recipeRemoved}
        </p>
      )}
      {!item.available && (onReplace || onRemove) && (
        <div className="sx-row" style={{ marginTop: 4, flexWrap: 'wrap' }}>
          {onReplace && (
            <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" aria-label={`${vi.replaceShort}: ${item.recipeName}`} onClick={onReplace}>
              {vi.replaceShort}
            </button>
          )}
          {onRemove && (
            <button type="button" className="wk-btn wk-btn--ghost wk-btn--sm" aria-label={`${vi.removeShort}: ${item.recipeName}`} onClick={onRemove}>
              {vi.removeShort}
            </button>
          )}
        </div>
      )}
      <div
        className={`absolute right-0 top-0 flex ${touch ? '' : 'opacity-0 transition-opacity focus-within:opacity-100 group-hover:opacity-100'}`}
      >
        <button
          type="button"
          className="wk-icon-btn wk-icon-btn--plain"
          aria-label={vi.options(item.recipeName)}
          onClick={onOpen}
          style={touch ? { width: 44, height: 44, minHeight: 44 } : { width: 44, height: 44, minHeight: 44, background: 'var(--color-surface)' }}
        >
          <Icon name="more" size={16} />
        </button>
      </div>
    </div>
  );
}
