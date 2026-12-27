import { Icon } from '@/shared/ui/Icon';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { vi } from '../strings.vi';
import type { RecipeNutrition } from '../types';
import { NutritionDisclaimer } from './NutritionDisclaimer';

const KCAL_PER_GRAM = { protein: 4, carbs: 4, fat: 9 } as const;
type Macro = keyof typeof KCAL_PER_GRAM;

function Skeleton() {
  return (
    <div className="wx-nutrition__figures" aria-hidden="true">
      <div className="wk-skel wx-nutrition__ring" />
      <div className="wx-nutrition__macros">
        {[0, 1, 2].map((i) => (
          <div key={i} className="wk-skel" style={{ height: 48 }} />
        ))}
      </div>
    </div>
  );
}

/** Calories in a ring whose arcs are the share of energy from each macro; the grams next to it say the same in words. */
function EnergyRing({ kcal, grams }: { kcal: number; grams: Record<Macro, number> }) {
  const parts = (Object.keys(KCAL_PER_GRAM) as Macro[]).map((macro) => ({ macro, energy: grams[macro] * KCAL_PER_GRAM[macro] }));
  const total = parts.reduce((sum, part) => sum + part.energy, 0);
  return (
    <div className="wx-nutrition__ring">
      <svg viewBox="0 0 120 120" aria-hidden="true">
        <circle className="wx-nutrition__track" cx="60" cy="60" r="53" />
        {parts.map(({ macro, energy }, index) => {
          if (energy <= 0) return null;
          const before = parts.slice(0, index).reduce((sum, part) => sum + part.energy, 0);
          const share = (energy / total) * 100;
          return (
            <circle
              key={macro}
              className={`wx-macro--${macro}`}
              cx="60"
              cy="60"
              r="53"
              pathLength={100}
              strokeDasharray={`${share === 100 ? 100 : Math.max(share - 1, 0.5)} 100`}
              strokeDashoffset={-(before / total) * 100}
            />
          );
        })}
      </svg>
      <div>
        <strong>{kcal}</strong>
        <span>{vi.kcal}</span>
      </div>
    </div>
  );
}

function Available({ nutrition }: { nutrition: RecipeNutrition }) {
  const { servings, kcal, proteinG, carbsG, fatG, lowConfidence, excluded } = nutrition;
  const grams: Record<Macro, number> = { protein: proteinG ?? 0, carbs: carbsG ?? 0, fat: fatG ?? 0 };
  return (
    <div className="wx-nutrition__figures">
      <EnergyRing kcal={kcal ?? 0} grams={grams} />
      <div className="wx-nutrition__detail">
        <div className="wx-nutrition__head">
          <h2 className="wk-h3">{vi.perServing}</h2>
          {servings != null && (
            <span className="wk-small wk-muted wx-nutrition__servings">
              <Icon name="users" size={16} />
              <span>{vi.servings(servings)}</span>
            </span>
          )}
        </div>
        <ul className="wx-nutrition__macros">
          {(Object.keys(grams) as Macro[]).map((macro) => (
            <li key={macro} className={`wx-macro wx-macro--${macro}`}>
              <strong>{`${grams[macro]} ${vi.gram}`}</strong>
              <span>{vi[macro]}</span>
            </li>
          ))}
        </ul>
        {lowConfidence && (
          <p className="wx-nutrition__note">
            <span className="wk-badge wk-badge--ai">
              <Icon name="warning" size={16} />
              {vi.lowConfidence}
            </span>
            {excluded.toTaste.length > 0 && <span>{vi.lowConfidenceDetail(excluded.toTaste)}</span>}
          </p>
        )}
        {excluded.optional.length > 0 && (
          <p className="wk-small wk-muted">{`${vi.optionalExcluded} (${excluded.optional.join(', ')})`}</p>
        )}
      </div>
    </div>
  );
}

/**
 * Nutrition per serving of a recipe page (US1, screens NU-02 / NU-03): calculating, no data or the estimate, always
 * with the disclaimer. It takes no servings on purpose: changing servings on the page never changes these numbers
 * (US1-6). Everything from the API is rendered as text (NFR-005).
 */
export function NutritionBlock({ recipeId }: { recipeId: number }) {
  const { data, loaded } = useRecipeNutrition(recipeId);
  let content;
  if (data?.state === 'AVAILABLE') {
    content = <Available nutrition={data} />;
  } else if (data?.state === 'CALCULATING') {
    content = (
      <>
        <div className="wx-nutrition__head">
          <Icon name="history" size={16} />
          <strong>{vi.calculating}</strong>
        </div>
        <Skeleton />
      </>
    );
  } else if (loaded) {
    content = <strong className="wx-nutrition__none">{vi.noData}</strong>;
  } else {
    content = <Skeleton />;
  }
  return (
    <section className="wx-nutrition" aria-label={vi.blockTitle}>
      <div aria-live="polite">
        {content}
      </div>
      <NutritionDisclaimer />
    </section>
  );
}
