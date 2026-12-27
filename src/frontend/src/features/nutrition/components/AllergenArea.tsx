import { useId } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { Icon } from '@/shared/ui/Icon';
import type { AllergenAnswer } from '../hooks/useRecipeAllergens';
import { vi } from '../strings.vi';

/** A signed-in reader is told when the check failed: no allergen dialog must not read as "safe". */
export function AllergensUnavailable({ answer }: { answer: AllergenAnswer }) {
  return answer.status === 'error' && answer.accountId !== null ? <Banner tone="warning" title={vi.allergensUnavailable} /> : null;
}

/**
 * The allergens of the recipe that are in the reader's profile, as chips (US4, FR-017, FR-018), inside the ingredients
 * panel and outside the nutrition block, with an icon and words, not only a colour (NFR-008). Everyone else sees
 * nothing (FR-018a).
 */
export function AllergenArea({ answer }: { answer: AllergenAnswer }) {
  const titleId = useId();
  const mine = answer.status === 'ok' ? answer.allergens.filter((allergen) => allergen.inMyProfile) : [];
  if (mine.length === 0) return null;
  return (
    <section className="wk-allergens" aria-labelledby={titleId} style={{ display: 'grid', gap: 'var(--space-2)' }}>
      <h3 id={titleId} className="wk-small wk-muted">
        {vi.allergenTitle}
      </h3>
      <ul className="wk-chips" style={{ listStyle: 'none', margin: 0, padding: 0 }}>
        {mine.map((allergen) => (
          <li key={allergen.code}>
            <span className="wk-chip wk-chip--allergen" style={{ outline: '2px solid var(--color-danger)' }}>
              <Icon name="warning" size={16} />
              <span>{allergen.name}</span>
              {' · '}
              <strong>{vi.inMyProfile}</strong>
            </span>
          </li>
        ))}
      </ul>
    </section>
  );
}
