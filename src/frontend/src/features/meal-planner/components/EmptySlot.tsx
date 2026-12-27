import { vi } from '../strings.vi';
import type { Day, Meal } from '../types';
import { Icon } from './Icon';

/** An empty slot (W-MP01): quiet, so that the chosen dishes lead; the whole cell is the button that opens the picker. */
export function EmptySlot({ day, meal, onAdd }: { day: Day; meal: Meal; onAdd: () => void }) {
  return (
    <div role="group" aria-label={vi.slotLabel(vi.dayLong[day], vi.mealLong[meal])} className="grid h-full">
      <button
        type="button"
        className="mp-add mp-add--slot"
        aria-label={`${vi.addDish}: ${vi.dayLong[day]}, ${vi.mealLong[meal]}`}
        title={vi.addDish}
        onClick={onAdd}
      >
        <Icon name="plus" />
      </button>
    </div>
  );
}
