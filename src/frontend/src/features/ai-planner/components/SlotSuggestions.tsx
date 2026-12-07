import { useEffect, useId, useState } from 'react';
import { DishPhoto } from '@/features/meal-planner/components/DishPhoto';
import { dishName } from '@/features/meal-planner/lib/dishName';
import { aiPlannerApi } from '../api/aiPlannerApi';
import { strings } from '../strings.vi';
import type { Day, Meal, Suggestion } from '../types';
import { AiDisclaimer } from './AiDisclaimer';

/** FR-037: past this the list is not shown at all, rather than late. */
const TIMEOUT_MS = 3_000;

interface Props {
  weekStart: string;
  day: Day;
  meal: Meal;
  /** recipes of the open draft, treated as planned */
  exclude?: number[];
  /** the open draft's generation, whose constraints apply (FR-040) */
  requestId?: string | null;
  /** the dish being replaced: dishes of its kind come last (FR-041) */
  replacing?: number | null;
  onPick: (suggestion: Suggestion) => void;
  timeoutMs?: number;
}

type State = { status: 'loading' } | { status: 'hidden' } | { status: 'shown'; items: Suggestion[] };

/**
 * "Gợi ý cho bạn" above the results of the picker (T089, US7, AI-09): up to five dishes with a short reason. Hidden
 * without a word when the server fails or takes longer than 3 s, so the picker always works on its own (FR-037).
 */
export function SlotSuggestions({ weekStart, day, meal, exclude, requestId, replacing, onPick, timeoutMs = TIMEOUT_MS }: Props) {
  const [state, setState] = useState<State>({ status: 'loading' });
  const titleId = useId();
  const excludeKey = (exclude ?? []).join(',');

  useEffect(() => {
    let current = true;
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), timeoutMs);
    aiPlannerApi
      .getSuggestions(
        weekStart,
        { day, meal, exclude: excludeKey ? excludeKey.split(',').map(Number) : undefined, requestId, replacing },
        controller.signal,
      )
      // an error, a 503 or the time running out all hide the list, without a message
      .then(
        (list) => current && setState({ status: 'shown', items: list.items }),
        () => current && setState({ status: 'hidden' }),
      )
      .finally(() => clearTimeout(timer));
    return () => {
      current = false;
      clearTimeout(timer);
      controller.abort();
    };
  }, [weekStart, day, meal, excludeKey, requestId, replacing, timeoutMs]);

  if (state.status !== 'shown') return null;
  return (
    <section className="grid gap-ds-2" aria-labelledby={titleId}>
      <div className="sx-between">
        <h3 id={titleId} className="wk-label">
          {strings.suggestionsTitle}
        </h3>
        <AiDisclaimer short />
      </div>
      {state.items.length === 0 ? (
        <p className="wk-small wk-muted">{strings.noSuggestions}</p>
      ) : (
        <ul className="grid gap-ds-2">
          {state.items.map((item) => (
            <li key={item.recipeId} className="wk-slot wk-slot--draft">
              <div className="wk-card wk-card--compact">
                <DishPhoto url={item.coverImageUrl} name={item.title} size={48} />
                <div className="wk-card__body">
                  <span className="wk-card__title" title={item.title}>
                    {dishName(item.title)}
                  </span>
                  <span className="wk-small wk-muted">{item.reason}</span>
                </div>
                <button type="button" className="wk-btn wk-btn--primary wk-btn--sm" onClick={() => onPick(item)}>
                  {strings.pick}
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
