import { createElement, useCallback, useState } from 'react';
import {
  registerAiPlannerDraft,
  registerAiPlannerEntry,
  registerAiPlannerSuggestions,
  type AiPlannerDraft,
  type AiPlannerPageContext,
  type AiPlannerSuggestions,
} from '@/features/meal-planner/lib/aiPlannerEntry';
import type { DraftChange } from '@/features/meal-planner/types';
import { AiGenerateButton } from './components/AiGenerateButton';
import { DraftLayer } from './components/DraftLayer';
import { LeaveDraftDialog } from './components/LeaveDraftDialog';
import { SavedNotice } from './components/SavedNotice';
import { SlotSuggestions } from './components/SlotSuggestions';
import { toPickerResult } from './lib/suggestions';
import { alternativesFor, draftDish, draftSlot, useAiDraft } from './hooks/useAiDraft';
import { useLeaveGuard } from './hooks/useLeaveGuard';
import type { ConfirmResult, SlotKey } from './types';

/**
 * The draft of a week for the meal planner page (T046, T053 – T055): its dishes on the calendar, where their changes
 * go, the banner over it and the question before leaving. Runs as long as the page is open.
 */
function usePlannerDraft(weekStart: string, page: AiPlannerPageContext = {}): AiPlannerDraft {
  const { draft, draftItems, change, add } = useAiDraft(weekStart);
  const guard = useLeaveGuard(weekStart);
  const [picking, setPicking] = useState<(SlotKey & { key: string }) | null>(null);
  const [swapping, setSwapping] = useState<(SlotKey & { key: string }) | null>(null);
  const [skipped, setSkipped] = useState<(ConfirmResult & { weekStart: string }) | null>(null);

  const onDraftChange = useCallback(
    (c: DraftChange) => {
      if (c.type !== 'replace' && c.type !== 'choose') {
        change(c);
        return;
      }
      const at = draft && draftSlot(draft, c.key);
      if (!at) return;
      const slot = { key: c.key, ...at };
      // "Đổi" offers the draft's alternatives for dishes AI or Auto chose and for "Chọn món" meals (FR-039); a dish
      // the user picked, or a meal without alternatives, goes straight to the picker
      const dish = draftDish(draft, c.key);
      const swappable = (c.type === 'choose' || (dish && dish.source !== 'MANUAL')) && alternativesFor(draft, slot).length > 0;
      if (swappable) setSwapping(slot);
      else setPicking(slot);
    },
    [change, draft],
  );

  const dismissSaved = useCallback(() => setSkipped(null), []);

  const overlay = createElement(LeaveDraftDialog, { guard, count: draft?.items.length ?? 0 });
  if (!draft) {
    if (skipped?.weekStart !== weekStart) return { overlay };
    return { overlay, banner: createElement(SavedNotice, { weekStart, result: skipped, onDismiss: dismissSaved }) };
  }
  return {
    draftItems,
    onDraftChange,
    onAddDish: (day, meal, recipe, source) => add({ day, meal }, recipe, source),
    overlay,
    banner: createElement(DraftLayer, {
      weekStart,
      picking: picking && draftItems.some((i) => i.key === picking.key) ? picking : null,
      onPickingDone: () => setPicking(null),
      swapping: swapping && draftItems.some((i) => i.key === swapping.key) ? swapping : null,
      onSwappingDone: () => setSwapping(null),
      onFindMore: (slot: SlotKey & { key: string }) => {
        setSwapping(null);
        setPicking(slot);
      },
      reload: page.reload,
      reportNetworkError: page.reportNetworkError,
      onSkipped: (result: ConfirmResult) => setSkipped({ ...result, weekStart }),
    }),
  };
}

/**
 * "Gợi ý cho bạn" in the picker of a saved meal (T089, FR-033): with a draft open on the week its dishes are left out
 * and its constraints apply (FR-040), otherwise the saved profile does.
 */
const PlannerSuggestions: AiPlannerSuggestions = ({ weekStart, day, meal, replacing, onPick }) => {
  const { draft } = useAiDraft(weekStart);
  return createElement(SlotSuggestions, {
    weekStart,
    day,
    meal,
    replacing,
    exclude: draft?.items.map((item) => item.recipeId),
    requestId: draft?.requestId ?? null,
    onPick: (suggestion) => onPick(toPickerResult(suggestion)),
  });
};

/**
 * Plugs spec 031 into the meal planner of 030 (T046, contracts/integration.md section 3): the "Tạo bằng AI" button
 * the draft shown on `WeekGrid`/`DayView` and "Gợi ý cho bạn" in its picker. Called once at start-up, before the
 * first render.
 */
export function registerAiPlanner(): void {
  registerAiPlannerEntry(AiGenerateButton);
  registerAiPlannerDraft(usePlannerDraft);
  registerAiPlannerSuggestions(PlannerSuggestions);
}
