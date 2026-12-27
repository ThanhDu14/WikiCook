import { IngredientGroups } from '@/features/recipe-detail/components/IngredientGroups';
import { useId, useMemo, useState, type ReactNode } from 'react';
import { Link } from 'react-router-dom';
import { useIngredientAggregation, type RecipeForImport } from '../hooks/useIngredientAggregation';
import { formatQuantity } from '../services/format';
import { shoppingListApi } from '../services/shoppingListApi';
import type { ImportRecipeRequest } from '../services/types';
import { Icon } from './Icon';
import { PreImportBottomSheet } from './PreImportBottomSheet';

interface RecipeIngredientsPanelProps {
  recipe: RecipeForImport;
  /** Defaults to the 040 import endpoint; the key comes from the sheet, one per opening (contracts/integration.md 3.1). */
  importRecipe?: (request: ImportRecipeRequest, idempotencyKey: string) => Promise<unknown>;
  /** Called once the recipe has been added to the shopping list. */
  onAdded?: () => void;
  /**
   * `button`: only the "Thêm vào danh sách đi chợ" button and its sheet; `list`: the ingredients to read, by group,
   * without ticks, servings or button (the recipe page, design 2026-12-16), closed until the reader opens them.
   */
  variant?: 'panel' | 'button' | 'list';
  /** `list` only: shown after the ingredients, inside the part that opens and closes. */
  children?: ReactNode;
}

const SERVINGS = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 1 });
const IMPORT_ERROR = 'Không thêm được vào danh sách đi chợ. Vui lòng thử lại.';

const defaultImport = (request: ImportRecipeRequest, idempotencyKey: string) =>
  shoppingListApi.importRecipe(request, idempotencyKey);

/** "Nguyên liệu (Cho 2 người)": an imported group name that only repeats the panel's title and its servings. */
const REPEATS_TITLE = /^nguyên liệu(\s*\(cho \d+ người\))?$/i;

/**
 * The "Nguyên liệu" panel of the recipe detail screen (W-NU01) with the shopping-list entry point of US2 (T048):
 * the serving selector rescales every quantity, and the button opens the SL-03 pre-import sheet at those servings.
 * The 020 recipe detail page mounts it with the recipe it already loaded.
 */
export function RecipeIngredientsPanel({
  recipe,
  importRecipe = defaultImport,
  onAdded,
  variant = 'panel',
  children,
}: RecipeIngredientsPanelProps) {
  const preview = useIngredientAggregation({ baseServings: recipe.baseServings, ingredients: recipe.ingredients });
  // Optional ingredients stay in the reader but are never imported (the 060 import port leaves them out), so the
  // sheet and the success count only ever count what really lands on the list.
  const importable = useMemo(
    () => ({ ...recipe, ingredients: recipe.ingredients.filter((ingredient) => !ingredient.optional) }),
    [recipe],
  );
  const hasOptional = importable.ingredients.length < recipe.ingredients.length;
  const previewRows = preview.rows;
  const groups = useMemo(() => {
    const result: { name: string | null; rows: typeof previewRows }[] = [];
    previewRows.forEach((row) => {
      const name = row.group ?? null;
      const last = result[result.length - 1];
      if (last && last.name === name) last.rows.push(row);
      else result.push({ name, rows: [row] });
    });
    return result;
  }, [previewRows]);
  const bodyId = useId();
  const [open, setOpen] = useState(false);
  const [sheetOpen, setSheetOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [addedCount, setAddedCount] = useState<number | null>(null);

  async function confirmImport(request: ImportRecipeRequest, idempotencyKey: string) {
    setError(null);
    try {
      await importRecipe(request, idempotencyKey);
    } catch (cause) {
      setError(IMPORT_ERROR);
      throw cause; // the sheet stays open so the user can retry
    }
    const excluded = new Set(request.excludedIngredientIds);
    setAddedCount(importable.ingredients.filter((ingredient) => !excluded.has(ingredient.ingredientId)).length);
    onAdded?.();
  }

  function openSheet() {
    setError(null);
    setAddedCount(null);
    setSheetOpen(true);
  }

  const sheet = sheetOpen && (
    <PreImportBottomSheet
      recipe={importable}
      initialServings={preview.servings}
      error={error}
      onConfirm={confirmImport}
      onClose={() => setSheetOpen(false)}
    />
  );

  const displayGroups = groups.map((group, groupIndex) => ({
    key: `${group.name ?? ''}-${groupIndex}`, name: group.name,
    rows: group.rows.map((row, rowIndex) => ({
      key: `${row.ingredientId}-${rowIndex}`,
      name: row.name, amount: formatQuantity(row.quantity, row.unit), note: row.note, optional: row.optional,
    })),
  }));

  if (variant === 'list') {
    return (
      <section className="wx-panel wx-ingredients" aria-labelledby="ingredients-heading">
        <div className="sx-between">
          <h2 id="ingredients-heading" className="wk-h2">Nguyên liệu</h2>
          <button
            type="button"
            className="wk-btn wk-btn--secondary wx-print-hide"
            aria-expanded={open}
            aria-controls={bodyId}
            onClick={() => setOpen(!open)}
          >
            {open ? 'Ẩn nguyên liệu' : `Xem nguyên liệu (${recipe.ingredients.length})`}
            <span className="wx-chevron"><Icon name="chevronDown" /></span>
          </button>
        </div>
        {/* stays in the page while closed, so that printing still shows it */}
        <div id={bodyId} className="wx-ingredients__body" hidden={!open}>
          <IngredientGroups
            groups={displayGroups.map((group) => (group.name && REPEATS_TITLE.test(group.name.trim()) ? { ...group, name: null } : group))}
          />
          {children}
        </div>
      </section>
    );
  }

  if (variant === 'button') {
    return (
      <>
        <button className="wk-btn wk-btn--primary" type="button" onClick={openSheet}>
          <Icon name="bag" />
          Thêm vào danh sách đi chợ
        </button>
        {sheet}
      </>
    );
  }

  return (
    <section className="wx-panel">
      <div className="sx-between">
        <h2 className="wk-h3">Nguyên liệu</h2>
        <span className="wk-serving">
          <button type="button" aria-label="Bớt khẩu phần" onClick={preview.decreaseServings}>
            <Icon name="minus" />
          </button>
          <output aria-live="polite">{`${SERVINGS.format(preview.servings)} người`}</output>
          <button type="button" aria-label="Thêm khẩu phần" onClick={preview.increaseServings}>
            <Icon name="plus" />
          </button>
        </span>
      </div>
      <IngredientGroups checkable groups={displayGroups} />
      {hasOptional && (
        <p className="wk-small wk-muted">Nguyên liệu tùy chọn không được thêm vào danh sách đi chợ.</p>
      )}
      {addedCount != null && (
        <div className="wk-banner wk-banner--success" role="status">
          <Icon name="check" />
          <div>
            {`Đã thêm ${addedCount} món vào danh sách đi chợ.`}{' '}
            <Link className="wk-link" to="/shopping-list">
              Xem danh sách
            </Link>
          </div>
        </div>
      )}
      <button className="wk-btn wk-btn--secondary wk-btn--block" type="button" onClick={openSheet}>
        <Icon name="bag" />
        Thêm vào danh sách đi chợ
      </button>
      {sheet}
    </section>
  );
}
