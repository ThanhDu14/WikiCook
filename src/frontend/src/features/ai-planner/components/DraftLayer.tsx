import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { RecipePicker } from '@/features/meal-planner/components/RecipePicker';
import { aiPlannerApi, AiPlannerApiError } from '../api/aiPlannerApi';
import { vi as mealPlannerStrings } from '@/features/meal-planner/strings.vi';
import { alternativesFor, clearAiDraft, toConfirmRequest, useAiDraft } from '../hooks/useAiDraft';
import { toPickerResult } from '../lib/suggestions';
import { shoppingImportPath } from '../lib/paths';
import { strings } from '../strings.vi';
import type { ConfirmResult, GenerationOptions, SlotKey } from '../types';
import { AiGenerateDialog } from './AiGenerateDialog';
import { DraftBar } from './DraftBar';
import { SlotSuggestions } from './SlotSuggestions';
import { SwapPopover } from './SwapPopover';

interface Props {
  weekStart: string;
  /** the meal of the draft whose dish the picker replaces or fills, or null */
  picking: SlotKey & { key: string } | null;
  onPickingDone: () => void;
  /** the meal whose "Đổi" is open (FR-039), or null */
  swapping?: SlotKey & { key: string } | null;
  onSwappingDone?: () => void;
  /** "Tìm món khác…" of the swap: the picker for that meal */
  onFindMore?: (slot: SlotKey & { key: string }) => void;
  /** 030 reads the week again after saving */
  reload?: () => void;
  /** 030 shows its offline notice */
  reportNetworkError?: () => void;
  /** saved with some dishes skipped: the page says so instead of leaving at once (US2-6) */
  onSkipped: (result: ConfirmResult) => void;
}

/**
 * Everything over the calendar while a draft is open (T053, T055): `DraftBar` with "Bỏ nháp" / "Tạo lại" /
 * "Lưu thực đơn", the swap of a meal from the draft's alternatives (FR-039), the picker of 030 with "Gợi ý cho bạn"
 * for replacing a dish or filling "Chọn món" (FR-040), and the dialog of "Tạo lại".
 */
export function DraftLayer({
  weekStart,
  picking,
  onPickingDone,
  swapping = null,
  onSwappingDone,
  onFindMore,
  reload,
  reportNetworkError,
  onSkipped,
}: Props) {
  const { draft, request, setDraft, clear, place, swap } = useAiDraft(weekStart);
  const navigate = useNavigate();
  const location = useLocation();
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [regenerate, setRegenerate] = useState<GenerationOptions | null>(null);
  if (!draft) return null;

  const save = async () => {
    setSaving(true);
    setError(null);
    try {
      const result = await aiPlannerApi.confirm(weekStart, toConfirmRequest(draft));
      clear();
      reload?.();
      if (result.skippedOccupied + result.skippedUnavailable > 0) onSkipped(result);
      else navigate(shoppingImportPath(weekStart));
    } catch (e) {
      const code = e instanceof AiPlannerApiError ? e.code : 'UNKNOWN';
      if (code === 'UNAUTHENTICATED' || (e instanceof AiPlannerApiError && e.status === 401)) {
        // an expired session loses the draft; sign-in comes back to the same week (edge case)
        clearAiDraft(weekStart);
        navigate(`/login?redirect=${encodeURIComponent(location.pathname + location.search)}`, { replace: true });
        return;
      }
      if (code === 'NETWORK') {
        clearAiDraft(weekStart);
        reportNetworkError?.();
        return;
      }
      setError(strings.errors[code]);
      setSaving(false);
    }
  };

  const openRegenerate = async () => {
    try {
      const options = await aiPlannerApi.getOptions(weekStart);
      if (options.selectableDays.length > 0 && options.emptySlots.length > 0) setRegenerate(options);
      else setError(strings.errors.NO_EMPTY_SLOT);
    } catch (e) {
      setError(strings.errors[e instanceof AiPlannerApiError ? e.code : 'UNKNOWN']);
    }
  };

  return (
    <>
      <DraftBar draft={draft} saving={saving} error={error} onDiscard={clear} onRegenerate={() => void openRegenerate()} onSave={() => void save()} />
      {swapping && (
        <SwapPopover
          title={strings.swapTitle(mealPlannerStrings.meal[swapping.meal], mealPlannerStrings.dayShort[swapping.day])}
          options={alternativesFor(draft, swapping)}
          taken={draft.items.map((item) => item.recipeId)}
          onClose={() => onSwappingDone?.()}
          onSwap={(option) => {
            swap(swapping.key, option);
            onSwappingDone?.();
          }}
          onFindMore={() => onFindMore?.(swapping)}
        />
      )}
      {picking && (
        <RecipePicker
          day={picking.day}
          meal={picking.meal}
          onClose={onPickingDone}
          onPick={async (recipe, source) => {
            place(picking.key, recipe, source ?? 'MANUAL');
            onPickingDone();
            return null;
          }}
          suggestionsSlot={({ pick }) => (
            <SlotSuggestions
              weekStart={weekStart}
              day={picking.day}
              meal={picking.meal}
              exclude={draft.items.map((item) => item.recipeId)}
              requestId={draft.requestId}
              replacing={draft.items.find((item) => item.day === picking.day && item.meal === picking.meal)?.recipeId ?? null}
              onPick={(suggestion) => pick(toPickerResult(suggestion), 'AI')}
            />
          )}
        />
      )}
      {regenerate && (
        <AiGenerateDialog
          weekStart={weekStart}
          options={regenerate}
          initial={request}
          avoidRecipeIds={draft.items.map((item) => item.recipeId)}
          onClose={() => setRegenerate(null)}
          onDraft={(next, nextRequest) => {
            setDraft(next, nextRequest);
            setRegenerate(null);
          }}
        />
      )}
    </>
  );
}
