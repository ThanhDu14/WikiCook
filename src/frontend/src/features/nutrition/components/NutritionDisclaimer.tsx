import { Icon } from '@/shared/ui/Icon';
import { vi } from '../strings.vi';

/** The fixed disclaimer of FR-016; shown in every state of the block, never behind a toggle. */
export function NutritionDisclaimer() {
  return (
    <p className="wk-disclaimer">
      <Icon name="info" size={16} />
      {vi.disclaimer}
    </p>
  );
}
