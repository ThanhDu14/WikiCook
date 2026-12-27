import { vi } from '../strings.vi';

/**
 * A calorie figure with its AI disclaimer (FR-016), for the search cards of 020 and the planner totals of 030:
 * `compact` uses the short form. Without a figure it renders nothing.
 */
export function CalorieValue({ kcal, compact = false }: { kcal: number | null | undefined; compact?: boolean }) {
  if (kcal == null) {
    return null;
  }
  return (
    <span className="wk-calorie" title={compact ? vi.disclaimer : undefined}>
      <strong>{`${kcal} ${vi.kcal}`}</strong>{' '}
      <span className="wk-small wk-muted">{compact ? vi.disclaimerShort : vi.disclaimer}</span>
    </span>
  );
}
