import type { CSSProperties } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { vi } from '../strings.vi';
import type { RecipeNutrition } from '../types';
import { NutritionDisclaimer } from './NutritionDisclaimer';

const between: CSSProperties = { display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 'var(--space-2)' };
const row: CSSProperties = { display: 'flex', alignItems: 'center', gap: 'var(--space-2)' };

function Skeleton() {
  return (
    <div className="wk-nutrition__grid" aria-hidden="true">
      {[0, 1, 2, 3].map((i) => (
        <div key={i} className="wk-macro">
          <div className="wk-skel" style={{ height: 28 }} />
        </div>
      ))}
    </div>
  );
}

function Available({ nutrition }: { nutrition: RecipeNutrition }) {
  const { servings, kcal, proteinG, carbsG, fatG, lowConfidence, excluded } = nutrition;
  return (
    <>
      <div style={between}>
        <h2 className="wk-h3">{servings ? vi.perServing(servings) : vi.blockTitle}</h2>
        <span className="wk-badge wk-badge--ai">
          <Icon name="chef" size={16} />
          {vi.aiBadge}
        </span>
      </div>
      <div className="wk-nutrition__grid">
        <div className="wk-macro">
          <strong>{kcal}</strong>
          <span>{vi.kcal}</span>
        </div>
        <div className="wk-macro">
          <strong>{`${proteinG} ${vi.gram}`}</strong>
          <span>{vi.protein}</span>
        </div>
        <div className="wk-macro">
          <strong>{`${carbsG} ${vi.gram}`}</strong>
          <span>{vi.carbs}</span>
        </div>
        <div className="wk-macro">
          <strong>{`${fatG} ${vi.gram}`}</strong>
          <span>{vi.fat}</span>
        </div>
      </div>
      {lowConfidence && (
        <p className="wk-small" style={{ color: 'var(--color-saffron)' }}>
          <strong>{vi.lowConfidence}</strong>
          {excluded.toTaste.length > 0 && ` · ${vi.lowConfidenceDetail(excluded.toTaste)}`}
        </p>
      )}
      {excluded.optional.length > 0 && (
        <p className="wk-small wk-muted">{`${vi.optionalExcluded} (${excluded.optional.join(', ')})`}</p>
      )}
    </>
  );
}

/**
 * Nutrition per serving of a recipe page (US1, screens NU-02 / NU-03): calculating or the estimate, always with the
 * disclaimer; without an estimate nothing is shown. It takes no servings on purpose: changing servings on the page never changes these numbers
 * (US1-6). Everything from the API is rendered as text (NFR-005).
 */
export function NutritionBlock({ recipeId }: { recipeId: number }) {
  const { data } = useRecipeNutrition(recipeId);
  let content;
  if (data?.state === 'AVAILABLE') {
    content = <Available nutrition={data} />;
  } else if (data?.state === 'CALCULATING') {
    content = (
      <>
        <div style={row}>
          <Icon name="history" size={16} />
          <strong>{vi.calculating}</strong>
        </div>
        <Skeleton />
      </>
    );
  } else {
    // no estimate (or still loading): the block is not shown at all
    return null;
  }
  return (
    <section className="wk-nutrition" aria-label={vi.blockTitle}>
      <div aria-live="polite" style={{ display: 'grid', gap: 'var(--space-3)' }}>
        {content}
      </div>
      <NutritionDisclaimer />
    </section>
  );
}
