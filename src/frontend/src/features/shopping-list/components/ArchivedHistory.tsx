import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { groupByDay } from '../services/byDay';
import { shoppingListApi } from '../services/shoppingListApi';
import type { ShoppingList } from '../services/types';
import { mondayOf, parseIsoDate, toIsoDate, weekLabel } from '../services/week';
import { Icon } from './Icon';
import { Overlay } from './Overlay';
import { ByDishView } from './PlanView';

type Load = { state: 'loading' } | { state: 'error' } | { state: 'ready'; lists: ShoppingList[] };

const DATE = new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
const NO_PENDING: ReadonlySet<string> = new Set();
const noop = () => undefined;

function when(list: ShoppingList): string | null {
  const at = list.archivedAt ?? list.createdAt;
  return at ? DATE.format(new Date(at)) : null;
}

/** The week a list belongs to: the week of its planned dishes, else the week it was archived (or made). */
function weekOf(list: ShoppingList): { start: string; planned: boolean } {
  const planned = Object.values(list.mealSlots ?? {})
    .map((slot) => slot.date)
    .sort()[0];
  if (planned) return { start: toIsoDate(mondayOf(parseIsoDate(planned) ?? new Date())), planned: true };
  const at = list.archivedAt ?? list.createdAt;
  return { start: toIsoDate(mondayOf(at ? new Date(at) : new Date())), planned: false };
}

/** "Thực đơn tuần 15/12 – 21/12" for a list made from the weekly plan, else its own title. */
function titleOf(list: ShoppingList): string {
  const week = weekOf(list);
  return week.planned ? `Thực đơn tuần ${weekLabel(week.start).replace(/\/\d{4}$/, '')}` : list.title;
}

/** The dishes of a list (from the plan or added on their own), without the items typed in. */
function dishesOf(list: ShoppingList) {
  return groupByDay(list)
    .filter((g) => g.kind !== 'custom')
    .flatMap((g) => g.dishes);
}

/** One archived trip: date, dishes with their photos, how much was bought, and the two actions. */
function TripCard({ list, onView, onRestore }: { list: ShoppingList; onView: () => void; onRestore: () => void }) {
  const dishes = dishesOf(list);
  const percent = list.totalItems === 0 ? 0 : Math.round((list.checkedItems / list.totalItems) * 100);
  const date = when(list);
  return (
    <article className="sl-trip">
      <button type="button" className="sl-trip__covers" onClick={onView} aria-label={`Xem ${titleOf(list)}`}>
        {dishes.slice(0, 4).map((dish, i) =>
          dish.coverUrl ? (
            <img key={dish.key} src={dish.coverUrl} alt="" loading="lazy" />
          ) : (
            <span key={`${dish.key}-${i}`} className="sl-trip__ph">
              <Icon name="bag" />
            </span>
          ),
        )}
        {dishes.length === 0 && (
          <span className="sl-trip__ph">
            <Icon name="bag" className="wk-icon--32" />
          </span>
        )}
      </button>
      <div className="sl-trip__body">
        <div>
          <h3 className="sl-trip__title">{titleOf(list)}</h3>
          {date && <p className="wk-small wk-muted">{`Lưu trữ ngày ${date}`}</p>}
        </div>
        {dishes.length > 0 && (
          <p className="sl-trip__dishes">
            {dishes
              .slice(0, 3)
              .map((d) => d.title)
              .join(' · ')}
            {dishes.length > 3 && ` và ${dishes.length - 3} món khác`}
          </p>
        )}
        <div className="sl-trip__stats">
          <span>
            <strong>{dishes.length}</strong> món ăn
          </span>
          <span>
            <strong>{list.totalItems}</strong> nguyên liệu
          </span>
          <span>
            đã mua <strong>{percent}%</strong>
          </span>
        </div>
        <div className="sl-trip__bar" aria-hidden="true">
          <span style={{ width: `${percent}%` }} />
        </div>
        <div className="sl-trip__actions">
          <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={onView}>
            Xem chi tiết
          </button>
          <button type="button" className="wk-btn wk-btn--primary wk-btn--sm" onClick={onRestore}>
            Dùng lại danh sách này
          </button>
        </div>
      </div>
    </article>
  );
}

/** SL-07 "Lịch sử mua sắm": archived trips as cards, a read-only view by day and dish, and restore (US1 4–5). */
export function ArchivedHistory({ onRestored }: { onRestored: (list: ShoppingList) => void }) {
  const [load, setLoad] = useState<Load>({ state: 'loading' });
  const [viewing, setViewing] = useState<ShoppingList | null>(null);
  const [restoring, setRestoring] = useState<ShoppingList | null>(null);
  const [busy, setBusy] = useState(false);
  const [restoreError, setRestoreError] = useState<string | null>(null);

  const fetchHistory = useCallback(
    () =>
      shoppingListApi.getHistory().then(
        (lists) => setLoad({ state: 'ready', lists }),
        () => setLoad({ state: 'error' }),
      ),
    [],
  );

  useEffect(() => {
    void fetchHistory();
  }, [fetchHistory]);

  const closeRestore = useCallback(() => {
    setRestoring(null);
    setRestoreError(null);
  }, []);
  const closeView = useCallback(() => setViewing(null), []);

  async function confirmRestore(list: ShoppingList) {
    setBusy(true);
    try {
      onRestored(await shoppingListApi.restore(list.id));
    } catch {
      setRestoreError('Không khôi phục được danh sách. Vui lòng thử lại.');
    } finally {
      setBusy(false);
    }
  }

  // newest trip first, gathered by week (newest week first)
  const lists =
    load.state === 'ready'
      ? [...load.lists].sort((a, b) => (b.archivedAt ?? '').localeCompare(a.archivedAt ?? ''))
      : [];
  const weeks: { start: string; lists: ShoppingList[] }[] = [];
  for (const list of lists) {
    const { start } = weekOf(list);
    const week = weeks.find((w) => w.start === start);
    if (week) week.lists.push(list);
    else weeks.push({ start, lists: [list] });
  }
  weeks.sort((a, b) => b.start.localeCompare(a.start));

  return (
    <div className="sx-stack" style={{ gap: 24, minWidth: 0 }}>
      <div className="sx-stack" style={{ gap: 8 }}>
        <Link to="/shopping-list" className="wk-link wk-small">
          ← Danh sách đi chợ hiện tại
        </Link>
        <div className="wx-head">
          <div>
            <h1>Lịch sử mua sắm</h1>
            {load.state === 'ready' && lists.length > 0 && (
              <p className="wk-muted">{`${lists.length} danh sách đã lưu trữ trong ${weeks.length} tuần.`}</p>
            )}
          </div>
        </div>
      </div>

      {load.state === 'loading' && (
        <div className="sl-trips">
          {[0, 1, 2].map((i) => (
            <div key={i} className="wk-skel" style={{ height: 180, borderRadius: 16 }} aria-label="Đang tải" />
          ))}
        </div>
      )}

      {load.state === 'error' && (
        <div className="wk-state wk-state--error">
          <div className="wk-state__art">
            <Icon name="info" className="wk-icon--32" />
          </div>
          <h2 className="wk-h3">Không tải được lịch sử</h2>
          <button
            className="wk-btn wk-btn--secondary"
            type="button"
            onClick={() => {
              setLoad({ state: 'loading' });
              void fetchHistory();
            }}
          >
            Thử lại
          </button>
        </div>
      )}

      {load.state === 'ready' && lists.length === 0 && (
        <div className="wk-state">
          <div className="wk-state__art">
            <Icon name="bag" className="wk-icon--32" />
          </div>
          <h2 className="wk-h3">Chưa có danh sách nào được lưu trữ</h2>
          <p>Khi bạn lưu trữ một danh sách đi chợ, nó sẽ xuất hiện ở đây để dùng lại.</p>
          <Link to="/shopping-list" className="wk-btn wk-btn--secondary">
            Về danh sách đi chợ
          </Link>
        </div>
      )}

      {weeks.map((week) => (
        <section key={week.start} className="sl-week" aria-label={`Tuần ${weekLabel(week.start)}`}>
          <header className="sl-week__head">
            <h2 className="wk-h3">{`Tuần ${weekLabel(week.start)}`}</h2>
            <span className="wk-small wk-muted">{`${week.lists.length} danh sách`}</span>
          </header>
          <div className="sl-trips">
            {week.lists.map((list) => (
              <TripCard key={list.id} list={list} onView={() => setViewing(list)} onRestore={() => setRestoring(list)} />
            ))}
          </div>
        </section>
      ))}

      {viewing && (
        <Overlay
          variant="drawer"
          title={titleOf(viewing)}
          subtitle={[when(viewing) && `Lưu trữ ngày ${when(viewing)}`, `${viewing.totalItems} nguyên liệu`].filter(Boolean).join(' · ')}
          onClose={closeView}
        >
          <ByDishView
            groups={groupByDay(viewing)}
            showAll={false}
            readOnly
            isItemChecked={(item) => item.isChecked}
            onToggle={noop}
            onOpen={noop}
            pendingChecked={NO_PENDING}
          />
          <button
            className="wk-btn wk-btn--primary wk-btn--block"
            type="button"
            style={{ marginTop: 16 }}
            onClick={() => {
              setRestoring(viewing);
              setViewing(null);
            }}
          >
            Dùng lại danh sách này
          </button>
        </Overlay>
      )}

      {restoring && (
        <Overlay title={`Dùng lại “${titleOf(restoring)}”?`} onClose={closeRestore}>
          <p className="wk-muted">
            {`Danh sách đi chợ hiện tại sẽ được lưu vào lịch sử. ${restoring.totalItems} nguyên liệu của danh sách này được đưa về chưa mua, giữ nguyên số lượng.`}
          </p>
          {restoreError && (
            <div className="wk-banner wk-banner--danger" role="alert">
              <Icon name="info" />
              <div>{restoreError}</div>
            </div>
          )}
          <div className="wk-dialog__actions">
            <button className="wk-btn wk-btn--secondary" type="button" onClick={closeRestore}>
              Hủy
            </button>
            <button
              className={`wk-btn wk-btn--primary${busy ? ' is-loading' : ''}`}
              type="button"
              disabled={busy}
              aria-busy={busy || undefined}
              onClick={() => void confirmRestore(restoring)}
            >
              Dùng lại
            </button>
          </div>
        </Overlay>
      )}
    </div>
  );
}
