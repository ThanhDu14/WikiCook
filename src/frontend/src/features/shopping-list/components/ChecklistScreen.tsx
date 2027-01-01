import { useCallback, useEffect, useRef, useState, type KeyboardEvent } from 'react';
import { flushSync } from 'react-dom';
import { Link, useLocation, useSearchParams } from 'react-router-dom';
import { Toast } from '@/features/collections/components/Toast';
import { useShoppingList } from '../hooks/useShoppingList';
import { useUndoDelete } from '../hooks/useUndoDelete';
import { listToPlainText } from '../services/exportText';
import { groupByDay } from '../services/byDay';
import type { ShoppingListItem } from '../services/types';
import { mondayOf, parseIsoDate, toIsoDate } from '../services/week';
import { AddCustomItemDialog } from './AddCustomItemDialog';
import { Icon } from './Icon';
import { ImportMealPlanDialog } from './ImportMealPlanDialog';
import { ItemProvenanceModal } from './ItemProvenanceModal';
import { ByAisleView, ByDishView } from './PlanView';
import { Overlay } from './Overlay';

const TITLE_MAX = 60;
function EditableTitle({ title, onSave }: { title: string; onSave: (title: string) => Promise<unknown> }) {
  const [draft, setDraft] = useState<string | null>(null);

  const commit = () => {
    const next = draft?.trim() ?? '';
    setDraft(null);
    if (next && next !== title) void onSave(next).catch(() => undefined);
  };

  const onKeyDown = (event: KeyboardEvent<HTMLInputElement>) => {
    if (event.key === 'Enter') commit();
    if (event.key === 'Escape') setDraft(null);
  };

  if (draft === null) {
    return (
      <h1>
        <button
          type="button"
          onClick={() => setDraft(title)}
          title="Bấm để đổi tên"
          className="sl-title"
        >
          {title}
          <Icon name="pen" />
        </button>
      </h1>
    );
  }
  return (
    <input
      className="wk-input sl-title-input"
      aria-label="Tên danh sách"
      maxLength={TITLE_MAX}
      value={draft}
      // eslint-disable-next-line jsx-a11y/no-autofocus -- the field replaces the title the user just clicked
      autoFocus
      onChange={(e) => setDraft(e.target.value)}
      onBlur={commit}
      onKeyDown={onKeyDown}
    />
  );
}

/** Copies text, falling back to a hidden textarea where the async clipboard is not allowed (plain http, old browsers). */
async function copyText(text: string): Promise<void> {
  if (navigator.clipboard?.writeText) {
    try {
      await navigator.clipboard.writeText(text);
      return;
    } catch {
      // fall through to the textarea
    }
  }
  const area = document.createElement('textarea');
  area.value = text;
  area.setAttribute('readonly', '');
  area.style.position = 'fixed';
  area.style.opacity = '0';
  document.body.appendChild(area);
  area.select();
  const ok = document.execCommand('copy');
  area.remove();
  if (!ok) throw new Error('copy failed');
}

interface ImportRequestState {
  week: string;
  skippedUnavailable: number;
}

/** `/shopping-list`: the list grouped by dish (design 2026-11-24), SL-02 when empty, US1 + US2 + US5 (copy, print). */
export function ChecklistScreen() {
  const { list: saved, loading, error, pendingChecked, setChecked, reload, rename, addItem, deleteItem, archive, importMealPlan } = useShoppingList();
  const { hidden, removed, remove, undo, flush, flushQuietly } = useUndoDelete(deleteItem);
  const list = saved && {
    ...saved,
    aisleGroups: saved.aisleGroups.map((g) => ({ ...g, items: g.items.filter((i) => !hidden.includes(i.clientUuid)) })),
  };
  const [searchParams, setSearchParams] = useSearchParams();
  const location = useLocation();
  // "Đi chợ" of the planner (030) lands here with ?weekStart=: the import of that week opens straight away
  const [importing, setImporting] = useState<ImportRequestState | null>(() => {
    const week = searchParams.get('weekStart');
    if (!week) return null;
    const skipped = (location.state as { skippedUnavailable?: number } | null)?.skippedUnavailable ?? 0;
    return { week: toIsoDate(mondayOf(parseIsoDate(week) ?? new Date())), skippedUnavailable: skipped };
  });
  const [notice, setNotice] = useState<string | null>(null);
  // "Theo món" groups by day and dish; "Đi chợ" lists every item once by aisle
  const [view, setView] = useState<'dish' | 'aisle'>('dish');
  // printing (the "In" item or Ctrl+P) shows every section, not only the current page
  const [printAll, setPrintAll] = useState(false);
  useEffect(() => {
    const before = () => flushSync(() => setPrintAll(true));
    const after = () => setPrintAll(false);
    window.addEventListener('beforeprint', before);
    window.addEventListener('afterprint', after);
    return () => {
      window.removeEventListener('beforeprint', before);
      window.removeEventListener('afterprint', after);
    };
  }, []);

  // drop ?weekStart= once read, so a reload does not reopen the dialog
  useEffect(() => {
    if (!searchParams.has('weekStart')) return;
    const next = new URLSearchParams(searchParams);
    next.delete('weekStart');
    setSearchParams(next, { replace: true });
  }, [searchParams, setSearchParams]);
  const [adding, setAdding] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const menuTriggerRef = useRef<HTMLButtonElement>(null);
  const menuContainerRef = useRef<HTMLDivElement>(null);
  const menuFirstItemRef = useRef<HTMLButtonElement>(null);
  const [confirmArchive, setConfirmArchive] = useState(false);

  useEffect(() => {
    if (!menuOpen) return;
    menuFirstItemRef.current?.focus();
    const onMouseDown = (event: MouseEvent) => {
      if (!menuContainerRef.current?.contains(event.target as Node)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onMouseDown);
    return () => document.removeEventListener('mousedown', onMouseDown);
  }, [menuOpen]);
  const [archiving, setArchiving] = useState(false);
  const [opened, setOpened] = useState<{ item: ShoppingListItem; aisleName: string } | null>(null);

  const isItemChecked = (item: ShoppingListItem) => item.isChecked;
  const onToggle = (clientUuid: string) => {
    const item = list?.aisleGroups.flatMap(group => group.items).find(row => row.clientUuid === clientUuid);
    if (item) void setChecked(clientUuid, !item.isChecked).catch(() => undefined);
  };

  const closeAdd = useCallback(() => setAdding(false), []);
  const closeArchive = useCallback(() => setConfirmArchive(false), []);
  const closeItem = useCallback(() => setOpened(null), []);
  const closeImport = useCallback(() => setImporting(null), []);
  const openImport = useCallback(
    () => setImporting({ week: toIsoDate(mondayOf(new Date())), skippedUnavailable: 0 }),
    [],
  );

  if (loading) {
    return (
      <div className="sl-page" aria-busy="true">
        <div className="wk-skel sl-skel__title" />
        <div className="wk-skel sl-skel__bar" />
        <div className="sl-group__dishes">
          {[0, 1, 2].map((i) => (
            <div key={i} className="wk-skel sl-skel__dish" />
          ))}
        </div>
      </div>
    );
  }

  if (!list) {
    return (
      <div className="wk-state wk-state--error">
        <div className="wk-state__art">
          <Icon name="info" className="wk-icon--32" />
        </div>
        <h2 className="wk-h3">Không tải được danh sách</h2>
        <p>{error}</p>
        <button className="wk-btn wk-btn--secondary" type="button" onClick={() => void reload()}>
          Thử lại
        </button>
      </div>
    );
  }

  const allItems = list.aisleGroups.flatMap((g) => g.items);
  const total = allItems.length;
  const checked = allItems.filter(isItemChecked).length;
  const percent = total === 0 ? 0 : Math.round((checked / total) * 100);
  const left = total - checked;
  const groups = groupByDay(list);
  const aisleOf = (item: ShoppingListItem) =>
    list.aisleGroups.find((g) => g.items.some((i) => i.clientUuid === item.clientUuid))?.aisleName ?? '';

  async function doCopy() {
    if (!list) return;
    const text = listToPlainText(list, (_uuid, checked) => checked);
    try {
      await copyText(text);
      setNotice('Đã sao chép danh sách. Dán vào Zalo, tin nhắn hoặc ghi chú.');
    } catch {
      setNotice('Không sao chép được. Hãy thử lại.');
    }
  }

  async function doArchive() {
    setArchiving(true);
    try {
      await flush();
      await archive();
      setConfirmArchive(false);
    } catch {
      // error banner explains; keep the dialog open
    } finally {
      setArchiving(false);
    }
  }

  const actions = (
    <>
      <button className="wk-btn wk-btn--primary" type="button" onClick={() => setAdding(true)}>
        <Icon name="plus" />
        Thêm món
      </button>
      <button
        className="wk-btn wk-btn--secondary"
        type="button"
        aria-label="Nhập từ thực đơn tuần"
        disabled={pendingChecked.size > 0}
        onClick={openImport}
      >
        <Icon name="calendar" />
        Từ thực đơn
      </button>
    </>
  );

  return (
    <div className="sl-page">
      <div className="sl-head">
        <div className="sl-head__title">
          <p className="wk-eyebrow">Danh sách đi chợ</p>
          <EditableTitle key={list.title} title={list.title} onSave={rename} />
        </div>
        {total > 0 && <div className="sl-actions wx-print-hide">{actions}</div>}
        <div
          ref={menuContainerRef}
          className="sl-menu wx-print-hide"
        >
          <button
            ref={menuTriggerRef}
            className="wk-icon-btn"
            type="button"
            aria-label="Tùy chọn"
            aria-haspopup="menu"
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((open) => !open)}
          >
            <Icon name="more" />
          </button>
          {menuOpen && (
            <div
              role="menu"
              tabIndex={-1}
              className="wx-panel sl-menu__list"
              onKeyDown={(e) => {
                if (e.key === 'Escape') {
                  setMenuOpen(false);
                  menuTriggerRef.current?.focus();
                }
              }}
            >
              <button
                ref={menuFirstItemRef}
                role="menuitem"
                type="button"
                disabled={total === 0}
                onClick={() => {
                  setMenuOpen(false);
                  void doCopy();
                }}
              >
                <Icon name="copy" />
                Sao chép
              </button>
              <button
                role="menuitem"
                type="button"
                disabled={total === 0}
                onClick={() => {
                  setMenuOpen(false);
                  window.print();
                }}
              >
                <Icon name="print" />
                In
              </button>
              <button
                role="menuitem"
                type="button"
                onClick={() => {
                  setMenuOpen(false);
                  setConfirmArchive(true);
                }}
              >
                <Icon name="archive" />
                Lưu trữ danh sách
              </button>
              <Link
                role="menuitem"
                to="/shopping-list/history"
              >
                <Icon name="history" />
                Xem lịch sử
              </Link>
            </div>
          )}
        </div>
      </div>

      {total > 0 && (
        <div className="sl-bar wx-print-hide">
          <div className="wk-segmented sl-viewbar" role="group" aria-label="Cách xem">
            <button type="button" aria-pressed={view === 'dish'} onClick={() => setView('dish')}>
              Theo món
            </button>
            <button type="button" aria-pressed={view === 'aisle'} onClick={() => setView('aisle')}>
              Theo quầy
            </button>
          </div>
          <div className="sl-progress">
            {left > 0 ? (
              <p className="sl-progress__left">
                Còn <strong>{left}</strong> món
              </p>
            ) : (
              <p className="sl-progress__left is-done">
                <Icon name="check" />
                Mua đủ rồi
              </p>
            )}
            <span className="wk-small wk-muted">{`Đã mua ${checked}/${total} món`}</span>
            <div
              className="wk-cook__progress sl-progress__bar"
              role="progressbar"
              aria-label="Tiến độ mua"
              aria-valuenow={percent}
              aria-valuemin={0}
              aria-valuemax={100}
            >
              <span style={{ width: `${percent}%` }} />
            </div>
          </div>
        </div>
      )}
      {pendingChecked.size > 0 && (
        <p className="sr-only" role="status">
          Đang lưu trạng thái đã mua…
        </p>
      )}
      {error && !importing && (
        <div className="wk-banner wk-banner--danger sl-error wx-print-hide" role="alert">
          <Icon name="info" />
          <div>{error}</div>
        </div>
      )}
      {notice && (
        <div className="wk-banner wk-banner--success wx-print-hide" role="status">
          <Icon name="check" />
          <div>{notice}</div>
        </div>
      )}

      {total === 0 ? (
        <div className="wk-state">
          <div className="wk-state__art">
            <Icon name="bag" className="wk-icon--32" />
          </div>
          <h2 className="wk-h3">Danh sách đang trống</h2>
          <div className="sl-actions">{actions}</div>
        </div>
      ) : view === 'dish' ? (
        <ByDishView
          groups={groups}
          showAll={printAll}
          onOpen={(item) => setOpened({ item, aisleName: aisleOf(item) })}
          isItemChecked={isItemChecked}
          onToggle={onToggle}
          pendingChecked={pendingChecked}
        />
      ) : (
        <ByAisleView
          list={list}
          onOpen={(item) => setOpened({ item, aisleName: aisleOf(item) })}
          isItemChecked={isItemChecked}
          onToggle={onToggle}
          pendingChecked={pendingChecked}
        />
      )}

      {adding && (
        <AddCustomItemDialog
          onSubmit={async (input) => {
            await flush();
            return addItem(input);
          }}
          onClose={closeAdd}
        />
      )}

      {importing && (
        <ImportMealPlanDialog
          initialWeek={importing.week}
          skippedUnavailable={importing.skippedUnavailable}
          listHasItems={total > 0}
          error={error}
          onSubmit={async (request, idempotencyKey) => {
            setNotice(null);
            await flush();
            await importMealPlan(request, idempotencyKey);
          }}
          onClose={closeImport}
        />
      )}

      {confirmArchive && (
        <Overlay title={`Lưu trữ “${list.title}”?`} onClose={closeArchive}>
          <p className="wk-muted">
            Danh sách sẽ được chuyển vào Lịch sử mua sắm và bạn bắt đầu với một danh sách trống mới.
          </p>
          <div className="wk-dialog__actions">
            <button className="wk-btn wk-btn--secondary" type="button" onClick={closeArchive}>
              Hủy
            </button>
            <button
              className={`wk-btn wk-btn--primary${archiving ? ' is-loading' : ''}`}
              type="button"
              disabled={archiving || pendingChecked.size > 0}
              aria-busy={archiving || undefined}
              onClick={() => void doArchive()}
            >
              Lưu trữ
            </button>
          </div>
        </Overlay>
      )}

      {opened && (
        <ItemProvenanceModal
          item={opened.item}
          aisleName={opened.aisleName}
          onDelete={async () => remove(opened.item)}
          onClose={closeItem}
        />
      )}

      {removed && (
        <Toast text={`Đã xóa “${removed.displayName}”`} actionLabel="Hoàn tác" onAction={undo} onClose={flushQuietly} />
      )}
    </div>
  );
}
