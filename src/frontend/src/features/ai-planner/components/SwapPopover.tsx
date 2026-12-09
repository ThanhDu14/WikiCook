import { useState } from 'react';
import { DishPhoto } from '@/features/meal-planner/components/DishPhoto';
import { Icon } from '@/features/meal-planner/components/Icon';
import { Overlay } from '@/features/meal-planner/components/Overlay';
import { dishName } from '@/features/meal-planner/lib/dishName';
import { strings } from '../strings.vi';
import type { AlternativeOption } from '../types';
import { AiDisclaimer } from './AiDisclaimer';

/** Alternatives shown at a time (US7-10). */
const PAGE = 3;

interface Props {
  title: string;
  /** the meal's alternatives as the draft brought them (`DraftResponse.alternatives`) */
  options: AlternativeOption[];
  /** recipes now in the draft: never offered */
  taken: number[];
  onSwap: (option: AlternativeOption) => void;
  /** opens the picker of 030 */
  onFindMore: () => void;
  onClose: () => void;
}

function meta(option: AlternativeOption) {
  return [option.totalTimeMinutes ? `${option.totalTimeMinutes} phút` : null, option.cuisineName].filter(Boolean).join(' · ');
}

/**
 * "Đổi" of a draft meal (T089a, US7-10, US7-11, FR-039, AI-09): three of the alternatives that came with the draft,
 * the next three on "Gợi ý khác", then only "Tìm món khác…". Everything is already here: no request, so it works
 * offline and at once (SC-010).
 */
export function SwapPopover({ title, options, taken, onSwap, onFindMore, onClose }: Props) {
  const [page, setPage] = useState(0);
  const offered = options.filter((option) => !taken.includes(option.recipeId));
  const shown = offered.slice(page * PAGE, page * PAGE + PAGE);
  const exhausted = shown.length === 0;

  return (
    <Overlay title={title} onClose={onClose} variant="modal" panelStyle={{ width: 'min(420px, 100%)', padding: 16, gap: 12 }}>
      {(titleId) => (
        <>
          <div className="wx-modal__head">
            <div className="wk-card__body">
              <h2 id={titleId} className="wk-h3">
                {title}
              </h2>
              <AiDisclaimer short />
            </div>
            <button type="button" className="wk-icon-btn wk-icon-btn--plain" aria-label={strings.close} onClick={onClose}>
              <Icon name="close" />
            </button>
          </div>
          <ul className="grid gap-ds-2">
            {shown.map((option) => (
              <li key={option.recipeId} className="wk-slot wk-slot--draft">
                <div className="wk-card wk-card--compact">
                  <DishPhoto url={option.coverImageUrl} name={option.recipeName} size={44} />
                  <div className="wk-card__body">
                    <span className="wk-card__title" title={option.recipeName} data-testid="swap-name">
                      {dishName(option.recipeName)}
                    </span>
                    <span className="wk-small wk-muted">{meta(option)}</span>
                  </div>
                  <button type="button" className="wk-btn wk-btn--primary wk-btn--sm" onClick={() => onSwap(option)}>
                    {strings.pick}
                  </button>
                </div>
              </li>
            ))}
          </ul>
          {!exhausted && (
            <button type="button" className="wk-btn wk-btn--ghost wk-btn--block" onClick={() => setPage((p) => p + 1)}>
              <Icon name="refresh" />
              {strings.moreAlternatives}
            </button>
          )}
          <button type="button" className="wk-btn wk-btn--secondary wk-btn--block" onClick={onFindMore}>
            <Icon name="search" />
            {strings.findMore}
          </button>
        </>
      )}
    </Overlay>
  );
}
