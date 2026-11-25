import { useId } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { useRecipeNutrition } from '../hooks/useRecipeNutrition';
import { vi } from '../strings.vi';
import { DIET_LABELS, type DietLabel } from '../types';

const known = new Set<string>(DIET_LABELS);

/**
 * Diet labels suggested by the AI (US4-3), apart from the allergen warnings and styled differently (diet chips, not
 * allergen chips). Nothing is rendered without labels, while calculating, or when the estimate is missing or hidden.
 * Labels are shown by their Vietnamese name only; an unknown value from the API is dropped (NFR-005). Display only:
 * never a filter (FR-019).
 */
export function AiDietLabels({ recipeId }: { recipeId: number }) {
  const titleId = useId();
  const { data } = useRecipeNutrition(recipeId);
  const labels =
    data?.state === 'AVAILABLE' ? [...new Set(data.dietLabels)].filter((label): label is DietLabel => known.has(label)) : [];
  if (labels.length === 0) return null;
  return (
    <section className="wk-ai-labels" aria-labelledby={titleId} style={{ display: 'grid', gap: 'var(--space-2)' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
        <h2 id={titleId} className="wk-h3">
          {vi.aiLabelsTitle}
        </h2>
        <span className="wk-badge wk-badge--ai">
          <Icon name="chef" size={16} />
          {vi.aiBadge}
        </span>
      </div>
      <p className="wk-small wk-muted">{vi.aiLabelsNote}</p>
      <ul className="wk-chips" style={{ listStyle: 'none', margin: 0, padding: 0 }}>
        {labels.map((label) => (
          <li key={label}>
            <span className="wk-chip wk-chip--diet">{vi.dietLabel[label]}</span>
          </li>
        ))}
      </ul>
    </section>
  );
}
