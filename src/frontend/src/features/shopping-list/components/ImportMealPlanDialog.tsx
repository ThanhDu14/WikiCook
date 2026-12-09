import { useEffect, useMemo, useRef, useState } from 'react';
import { isStaple, scaleQuantity } from '../hooks/useIngredientAggregation';
import { formatQuantity } from '../services/format';
import { shoppingListApi } from '../services/shoppingListApi';
import type { ImportMealPlanRequest, MealPlanImportPreview } from '../services/types';
import { addWeeks, weekLabel } from '../services/week';
import { Icon } from './Icon';
import { Overlay } from './Overlay';

interface Props {
  /** The week to start on (yyyy-MM-dd Monday): the one the planner sent, otherwise this week. */
  initialWeek: string;
  /** The active list already has items: the user chooses to merge or to start a new list (Q3). */
  listHasItems: boolean;
  /** Dishes of the week the planner left out because they are no longer available (030 FR-025). */
  skippedUnavailable?: number;
  /**
   * `idempotencyKey` stays the same while the request does, so a retry after a lost response is recognised as a
   * repeat; any change to the week, mode, selection or servings makes a new request with a new key.
   */
  onSubmit: (request: ImportMealPlanRequest, idempotencyKey: string) => Promise<unknown>;
  onClose: () => void;
  /** Why the last import failed (the screen's error), shown in the dialog after a failed submit. */
  error?: string | null;
  /** Defaults to the 040 preview endpoint. */
  loadPreview?: (weekStart: string) => Promise<MealPlanImportPreview>;
}

type Preview =
  | { kind: 'loading' }
  | { kind: 'empty' }
  | { kind: 'error' }
  | { kind: 'ready'; data: MealPlanImportPreview };

type Dish = MealPlanImportPreview['dishes'][number];

const SERVINGS = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 1 });
const SERVING_STEP = 0.5;

interface IngredientRow {
  ingredientId: number;
  name: string;
  amount: string;
  isStaple: boolean;
}

/** The week's ingredients, each dish scaled to its servings and identical ingredients summed per unit. */
function ingredientRows(dishes: Dish[], servingsOf: (dish: Dish) => number): IngredientRow[] {
  const byId = new Map<number, { name: string; amounts: Map<string, number | null> }>();
  for (const dish of dishes) {
    const multiplier = dish.baseServings > 0 ? servingsOf(dish) / dish.baseServings : 1;
    for (const ingredient of dish.ingredients) {
      const row = byId.get(ingredient.ingredientId) ?? { name: ingredient.name, amounts: new Map() };
      byId.set(ingredient.ingredientId, row);
      const unit = ingredient.unit ?? '';
      const previous = row.amounts.get(unit);
      row.amounts.set(
        unit,
        ingredient.quantity == null ? (previous ?? null) : (previous ?? 0) + ingredient.quantity * multiplier,
      );
    }
  }
  return [...byId.entries()].map(([ingredientId, row]) => ({
    ingredientId,
    name: row.name,
    amount: [...row.amounts.entries()]
      .map(([unit, quantity]) => {
        const scaled = scaleQuantity(quantity, unit || null, 1);
        return formatQuantity(scaled.quantity, scaled.unit);
      })
      .filter(Boolean)
      .join(' + '),
    isStaple: isStaple(row.name),
  }));
}

/**
 * "Nhập từ thực đơn tuần" (US2 FR-004, Q10, contracts/integration.md 3.2): pick the week, review its ingredients
 * (deselect any, staples in one tap, change a dish's servings), choose what to do with the list, then import.
 */
export function ImportMealPlanDialog({
  initialWeek,
  listHasItems,
  skippedUnavailable = 0,
  onSubmit,
  onClose,
  error,
  loadPreview = shoppingListApi.previewMealPlan,
}: Props) {
  const [weekStart, setWeekStart] = useState(initialWeek);
  const [mode, setMode] = useState<ImportMealPlanRequest['mode']>('MERGE');
  // The preview remembers which week and attempt it answers: while another loads, the dialog shows the skeleton.
  const [reloadToken, setReloadToken] = useState(0);
  const [loaded, setLoaded] = useState<{ request: string; preview: Preview } | null>(null);
  const previewRequest = `${weekStart}#${reloadToken}`;
  const preview: Preview = useMemo(
    () => (loaded?.request === previewRequest ? loaded.preview : { kind: 'loading' }),
    [loaded, previewRequest],
  );
  const [excluded, setExcluded] = useState<ReadonlySet<number>>(new Set());
  const [servings, setServings] = useState<ReadonlyMap<number, number>>(new Map());
  const [busy, setBusy] = useState(false);
  const [failed, setFailed] = useState(false);
  const inFlight = useRef(false);
  const lastRequest = useRef<{ body: string; key: string } | null>(null);

  useEffect(() => {
    // a preview of a week the user already left is ignored
    let current = true;
    const request = `${weekStart}#${reloadToken}`;
    loadPreview(weekStart).then(
      (data) =>
        current &&
        setLoaded({ request, preview: data.dishes.length > 0 ? { kind: 'ready', data } : { kind: 'empty' } }),
      (cause: unknown) => {
        if (!current) return;
        const status = (cause as { status?: number } | null)?.status;
        setLoaded({ request, preview: { kind: status === 422 ? 'empty' : 'error' } });
      },
    );
    return () => {
      current = false;
    };
  }, [weekStart, loadPreview, reloadToken]);

  const dishes = useMemo(() => (preview.kind === 'ready' ? preview.data.dishes : []), [preview]);
  const servingsOf = (dish: Dish) => servings.get(dish.mealPlanItemId) ?? dish.servings;
  const rows = useMemo(
    () => ingredientRows(dishes, (dish) => servings.get(dish.mealPlanItemId) ?? dish.servings),
    [dishes, servings],
  );
  const selectedCount = rows.filter((row) => !excluded.has(row.ingredientId)).length;
  const skipped = preview.kind === 'ready' ? preview.data.skippedUnavailable : skippedUnavailable;

  function changeWeek(delta: number) {
    setFailed(false);
    setExcluded(new Set());
    setServings(new Map());
    setWeekStart((w) => addWeeks(w, delta));
  }

  function toggle(ingredientId: number) {
    setExcluded((current) => {
      const next = new Set(current);
      if (!next.delete(ingredientId)) next.add(ingredientId);
      return next;
    });
  }

  function deselectStaples() {
    setExcluded((current) => new Set([...current, ...rows.filter((r) => r.isStaple).map((r) => r.ingredientId)]));
  }

  function changeServings(dish: Dish, delta: number) {
    setServings((current) =>
      new Map(current).set(dish.mealPlanItemId, Math.max(SERVING_STEP, servingsOf(dish) + delta)),
    );
  }

  async function submit() {
    if (inFlight.current || preview.kind !== 'ready') return;
    const request: ImportMealPlanRequest = {
      weekStart,
      mode: listHasItems ? mode : 'MERGE',
      excludedIngredientIds: rows.map((r) => r.ingredientId).filter((id) => excluded.has(id)),
      servingOverrides: dishes
        .filter((dish) => servingsOf(dish) !== dish.servings)
        .map((dish) => ({ mealPlanItemId: dish.mealPlanItemId, targetServings: servingsOf(dish) })),
    };
    const body = JSON.stringify(request);
    if (lastRequest.current?.body !== body) lastRequest.current = { body, key: crypto.randomUUID() };
    inFlight.current = true;
    setBusy(true);
    setFailed(false);
    try {
      await onSubmit(request, lastRequest.current.key);
      onClose();
    } catch {
      setFailed(true); // keep the dialog open; the reason is shown below, a retry reuses the key
    } finally {
      inFlight.current = false;
      setBusy(false);
    }
  }

  return (
    <Overlay title="Nhập từ thực đơn tuần" onClose={onClose}>
      <div className="sx-stack" style={{ gap: 16 }}>
        <div className="sx-between" style={{ alignItems: 'center' }}>
          <button type="button" className="wk-icon-btn" aria-label="Tuần trước" onClick={() => changeWeek(-1)}>
            <Icon name="chevronLeft" />
          </button>
          <strong aria-live="polite">{weekLabel(weekStart)}</strong>
          <button type="button" className="wk-icon-btn" aria-label="Tuần sau" onClick={() => changeWeek(1)}>
            <Icon name="chevronRight" />
          </button>
        </div>
        <p className="wk-muted wk-small">
          Nguyên liệu của mọi món trong tuần được nhân theo số phần ăn và cộng dồn những món trùng nhau.
        </p>

        {preview.kind === 'loading' && (
          <div className="sx-stack" style={{ gap: 8 }} aria-busy="true" data-testid="import-preview-loading">
            <div className="wk-skel" style={{ height: 20 }} />
            <div className="wk-skel" style={{ height: 20, width: '70%' }} />
          </div>
        )}
        {preview.kind === 'empty' && (
          <div className="wk-banner" role="status">
            <Icon name="info" />
            <div>Thực đơn tuần này chưa có món nào để đi chợ.</div>
          </div>
        )}
        {preview.kind === 'error' && (
          <div className="wk-banner wk-banner--danger" role="alert">
            <Icon name="info" />
            <div>
              Không tải được nguyên liệu của tuần.{' '}
              <button type="button" className="wk-link" onClick={() => setReloadToken((t) => t + 1)}>
                Thử lại
              </button>
            </div>
          </div>
        )}

        {preview.kind === 'ready' && (
          <>
            <section className="sx-stack" style={{ gap: 8 }} aria-labelledby="import-dishes-heading">
              <h3 id="import-dishes-heading" className="wk-small">
                <strong>{`${dishes.length} món trong tuần`}</strong>
              </h3>
              <ul style={{ listStyle: 'none', margin: 0, padding: 0, display: 'grid', gap: 4 }}>
                {dishes.map((dish) => (
                  <li key={dish.mealPlanItemId} className="sx-between" style={{ alignItems: 'center', gap: 8 }}>
                    <span>{dish.recipeTitle}</span>
                    <span className="wk-serving">
                      <button
                        type="button"
                        aria-label={`Bớt khẩu phần ${dish.recipeTitle}`}
                        onClick={() => changeServings(dish, -SERVING_STEP)}
                      >
                        <Icon name="minus" />
                      </button>
                      <output aria-live="polite">{`${SERVINGS.format(servingsOf(dish))} người`}</output>
                      <button
                        type="button"
                        aria-label={`Thêm khẩu phần ${dish.recipeTitle}`}
                        onClick={() => changeServings(dish, SERVING_STEP)}
                      >
                        <Icon name="plus" />
                      </button>
                    </span>
                  </li>
                ))}
              </ul>
            </section>

            <section className="sx-stack" style={{ gap: 8 }} aria-labelledby="import-ingredients-heading">
              <div className="sx-between" style={{ flexWrap: 'wrap', alignItems: 'center' }}>
                <h3 id="import-ingredients-heading" className="wk-small">
                  <strong>{`Nguyên liệu (${selectedCount}/${rows.length})`}</strong>
                </h3>
                <button className="wk-btn wk-btn--secondary wk-btn--sm" type="button" onClick={deselectStaples}>
                  <Icon name="check" />
                  Bỏ chọn gia vị cơ bản
                </button>
              </div>
              <table className="sx-table">
                <thead>
                  <tr>
                    <th>Nguyên liệu</th>
                    <th>Số lượng</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((row) => (
                    <tr key={row.ingredientId}>
                      <td>
                        <label className="wk-check" style={{ minHeight: 44 }}>
                          <input
                            type="checkbox"
                            checked={!excluded.has(row.ingredientId)}
                            onChange={() => toggle(row.ingredientId)}
                          />
                          {row.name}
                          {row.isStaple && <span className="wk-badge wk-badge--draft">gia vị cơ bản</span>}
                        </label>
                      </td>
                      <td className="wk-muted">{row.amount}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </section>
          </>
        )}

        {failed && (
          <div className="wk-banner wk-banner--danger" role="alert">
            <Icon name="info" />
            <div>{error ?? 'Không nhập được. Vui lòng thử lại.'}</div>
          </div>
        )}
        {skipped > 0 && (
          <div className="wk-banner" role="status">
            <Icon name="info" />
            <div>{`${skipped} món không còn khả dụng sẽ được bỏ qua.`}</div>
          </div>
        )}
        {listHasItems && preview.kind === 'ready' && (
          <fieldset className="sx-stack" style={{ gap: 8, border: 0, padding: 0, margin: 0 }}>
            <legend className="wk-small" style={{ marginBottom: 8 }}>
              <strong>Danh sách hiện tại đã có món</strong>
            </legend>
            <label className="sx-row" style={{ gap: 8, minHeight: 44, cursor: 'pointer' }}>
              <input type="radio" name="import-mode" checked={mode === 'MERGE'} onChange={() => setMode('MERGE')} />
              Gộp thêm vào danh sách hiện tại
            </label>
            <label className="sx-row" style={{ gap: 8, minHeight: 44, cursor: 'pointer' }}>
              <input
                type="radio"
                name="import-mode"
                checked={mode === 'ARCHIVE_AND_NEW'}
                onChange={() => setMode('ARCHIVE_AND_NEW')}
              />
              Lưu danh sách cũ vào lịch sử và bắt đầu danh sách mới
            </label>
          </fieldset>
        )}
      </div>
      <div className="wk-dialog__actions">
        <button className="wk-btn wk-btn--secondary" type="button" onClick={onClose}>
          Hủy
        </button>
        <button
          className={`wk-btn wk-btn--primary${busy ? ' is-loading' : ''}`}
          type="button"
          disabled={busy || preview.kind !== 'ready' || selectedCount === 0}
          aria-busy={busy || undefined}
          onClick={() => void submit()}
        >
          Nhập nguyên liệu
        </button>
      </div>
    </Overlay>
  );
}
