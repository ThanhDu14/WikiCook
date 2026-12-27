import { useRef, useState } from 'react';
import { useIngredientAggregation, type RecipeForImport } from '../hooks/useIngredientAggregation';
import { formatQuantity } from '../services/format';
import type { ImportRecipeRequest } from '../services/types';
import { Icon } from './Icon';
import { IngredientChecklist } from './IngredientChecklist';
import { Overlay } from './Overlay';

interface PreImportBottomSheetProps {
  recipe: RecipeForImport;
  /** Servings currently chosen on the recipe page; defaults to the recipe's base servings. */
  initialServings?: number;
  /** Import failure to show inside the sheet, which covers the page while it is open. */
  error?: string | null;
  /**
   * `idempotencyKey` is created once per opening of the sheet and reused when the user retries,
   * so a double click or a retry after a lost response cannot import the recipe twice.
   */
  onConfirm: (request: ImportRecipeRequest, idempotencyKey: string) => Promise<unknown>;
  onClose: () => void;
}

const SERVINGS = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 1 });

/** SL-03 pre-import preview: every ingredient checked, one-tap staple filter, then import (US2 scenarios 1 and 8). */
export function PreImportBottomSheet({ recipe, initialServings, error, onConfirm, onClose }: PreImportBottomSheetProps) {
  const preview = useIngredientAggregation({
    baseServings: recipe.baseServings,
    initialServings,
    ingredients: recipe.ingredients,
  });
  const [idempotencyKey] = useState(() => crypto.randomUUID());
  const [saving, setSaving] = useState(false);
  // A ref, not `saving`, guards re-entry: two clicks in a row both run before React re-renders.
  const inFlight = useRef(false);

  async function confirm() {
    if (inFlight.current) return;
    inFlight.current = true;
    setSaving(true);
    try {
      await onConfirm(
        {
          recipeId: recipe.recipeId,
          targetServings: preview.servings,
          excludedIngredientIds: preview.excludedIngredientIds,
        },
        idempotencyKey,
      );
      onClose();
    } catch {
      // the caller shows the error; keep the sheet so the user can retry with the same key
    } finally {
      inFlight.current = false;
      setSaving(false);
    }
  }

  return (
    <Overlay
      title="Thêm vào danh sách đi chợ"
      subtitle={`${recipe.title} · ${recipe.ingredients.length} nguyên liệu`}
      onClose={onClose}
    >
      {recipe.ingredients.length === 0 ? (
        <div className="wk-state">
          <div className="wk-state__art">
            <Icon name="info" className="wk-icon--32" />
          </div>
          <p>Công thức này chưa có nguyên liệu để thêm.</p>
        </div>
      ) : (
        <>
          <div className="sx-between" style={{ flexWrap: 'wrap' }}>
            <span className="wk-serving">
              <button type="button" aria-label="Bớt khẩu phần" onClick={preview.decreaseServings}>
                <Icon name="minus" />
              </button>
              <output aria-live="polite">{`${SERVINGS.format(preview.servings)} người`}</output>
              <button type="button" aria-label="Thêm khẩu phần" onClick={preview.increaseServings}>
                <Icon name="plus" />
              </button>
            </span>
            <button className="wk-btn wk-btn--secondary wk-btn--sm" type="button" onClick={preview.deselectStaples}>
              <Icon name="check" />
              Bỏ chọn gia vị cơ bản
            </button>
          </div>
          <IngredientChecklist
            rows={preview.rows.map((row) => ({ ...row, amount: formatQuantity(row.quantity, row.unit) }))}
            onToggle={preview.toggle}
          />
        </>
      )}
      {error && (
        <div className="wk-banner wk-banner--danger" role="alert">
          <Icon name="info" />
          <div>{error}</div>
        </div>
      )}
      <div className="wk-dialog__actions">
        <button className="wk-btn wk-btn--secondary" type="button" onClick={onClose}>
          Hủy
        </button>
        {recipe.ingredients.length > 0 && (
          <button
            className={`wk-btn wk-btn--primary${saving ? ' is-loading' : ''}`}
            type="button"
            disabled={preview.selectedCount === 0 || saving}
            aria-busy={saving || undefined}
            onClick={() => void confirm()}
          >
            {`Thêm ${preview.selectedCount} món`}
          </button>
        )}
      </div>
    </Overlay>
  );
}
