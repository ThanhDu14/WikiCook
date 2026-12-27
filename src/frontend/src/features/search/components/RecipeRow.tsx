import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import type { StripDirection } from '../hooks/useMovingStrip';
import { strings } from '../strings.vi';
import type { RecipeCard as RecipeCardType } from '../types';
import { RecipeStrip } from './RecipeStrip';

/** The dishes travel from right to left, new ones coming in at the right; `right` turns every row round. */
const DIRECTION: StripDirection = 'left';
/** Of the 21 dishes of a search page; the others are behind "Xem tất cả". */
const MAX_DISHES = 12;

interface Props {
  id: string;
  title: string;
  /** One line under the title, e.g. what the row is for. */
  subtitle?: string;
  viewAllTo: string;
  load: () => Promise<{ items: RecipeCardType[] }>;
  errorText: string;
  skeletonTestId?: string;
  direction?: StripDirection;
}

/** A titled row of recipe cards that goes by itself on the home page; hidden when its search finds nothing. */
export function RecipeRow({
  id,
  title,
  subtitle,
  viewAllTo,
  load,
  errorText,
  skeletonTestId,
  direction = DIRECTION,
}: Props) {
  const [items, setItems] = useState<RecipeCardType[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  const [movable, setMovable] = useState(false);
  const [paused, setPaused] = useState(false);

  const fetchItems = useCallback(
    () =>
      load()
        .then((res) => setItems(res.items))
        .catch(() => setError(true))
        .finally(() => setLoading(false)),
    [load],
  );

  useEffect(() => {
    void fetchItems();
  }, [fetchItems]);

  const retry = () => {
    setLoading(true);
    setError(false);
    void fetchItems();
  };

  const pauseLabel = paused ? strings.home.resumeStrip(title) : strings.home.pauseStrip(title);

  if (!loading && !error && items.length === 0) return null;

  return (
    <section className="wx-home-row" aria-labelledby={id}>
      <div className="wx-home-row__head">
        <div>
          <h2 id={id}>{title}</h2>
          {subtitle && <p className="wk-muted wk-small">{subtitle}</p>}
        </div>
        <div className="wx-home-row__actions">
          {movable && (
            <button
              type="button"
              className="wk-icon-btn"
              aria-label={pauseLabel}
              title={pauseLabel}
              onClick={() => setPaused((current) => !current)}
            >
              <Icon name={paused ? 'play' : 'pause'} />
            </button>
          )}
          <Link to={viewAllTo} className="wk-link inline-flex min-h-[44px] items-center">
            {strings.home.viewAll}
          </Link>
        </div>
      </div>

      {loading && (
        <div className="wx-strip wx-strip--loading" aria-busy="true" data-testid={skeletonTestId}>
          {[0, 1, 2, 3].map((i) => (
            <div key={i} className="wk-skel min-h-[240px] rounded-md" />
          ))}
        </div>
      )}

      {!loading && error && (
        <div className="wk-state wk-state--error" role="alert">
          <p>{errorText}</p>
          <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={retry}>
            {strings.errorState.retry}
          </button>
        </div>
      )}

      {!loading && !error && (
        <RecipeStrip
          labelledBy={id}
          recipes={items.slice(0, MAX_DISHES)}
          direction={direction}
          paused={paused}
          onMovableChange={setMovable}
        />
      )}
    </section>
  );
}
