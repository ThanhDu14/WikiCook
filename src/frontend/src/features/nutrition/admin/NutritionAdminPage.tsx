import { useEffect, useState } from 'react';
import { ApiError } from '@/shared/api/client';
import { Banner } from '@/shared/ui/Banner';
import { nutritionApi } from '../api/nutritionApi';
import { CalorieValue } from '../components/CalorieValue';
import { vi } from '../strings.vi';
import type { AdminStatus, EstimatePage, EstimateRow } from '../types';
import { AttemptHistory } from './AttemptHistory';
import { formatDateTime } from './format';
import { HideDialog } from './HideDialog';

const PAGE_SIZE = 20;
const DEBOUNCE_MS = 300;
/** How often the list is read again while a recipe is still queued or running (F2 of the 090 acceptance run). */
const POLL_MS = 2500;
const STATUSES = Object.keys(vi.admin.status) as AdminStatus[];

type Failure = 'forbidden' | 'load' | null;

function actionMessage(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.problem.code === 'ALREADY_QUEUED') return vi.admin.page.alreadyQueued;
    if (error.problem.code === 'RECIPE_NOT_PUBLISHED') return vi.admin.page.notPublished;
  }
  return vi.admin.page.actionError;
}

/**
 * `/admin/nutrition` (US7, FR-023 – FR-026): published recipes with their estimate, "Tính lại" (the only way to ask
 * the AI again), hide with a reason and unhide. Administrators only; the backend says 403 to anyone else.
 */
export function NutritionAdminPage() {
  const [status, setStatus] = useState<AdminStatus | ''>('');
  const [search, setSearch] = useState('');
  const [q, setQ] = useState('');
  const [page, setPage] = useState(0);
  const [reload, setReload] = useState(0);
  const [data, setData] = useState<EstimatePage | null>(null);
  const [failure, setFailure] = useState<Failure>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState<number | null>(null);
  const [hiding, setHiding] = useState<EstimateRow | null>(null);
  const [history, setHistory] = useState<EstimateRow | null>(null);

  useEffect(() => {
    const timer = setTimeout(() => {
      setPage(0);
      setQ(search.trim());
    }, DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [search]);

  useEffect(() => {
    let active = true;
    nutritionApi
      .listEstimates({ status: status || undefined, q: q || undefined, page, size: PAGE_SIZE })
      .then((result) => {
        if (!active) return;
        setData(result);
        setFailure(null);
      })
      .catch((error) => {
        if (!active) return;
        setFailure(error instanceof ApiError && error.status === 403 ? 'forbidden' : 'load');
      });
    return () => {
      active = false;
    };
  }, [status, q, page, reload]);

  const anyQueued = data?.items.some((row) => row.queued) ?? false;
  useEffect(() => {
    if (!anyQueued) return undefined;
    const timer = setTimeout(() => setReload((n) => n + 1), POLL_MS);
    return () => clearTimeout(timer);
  }, [anyQueued, data]);

  const run = async (row: EstimateRow, action: () => Promise<void>) => {
    setBusy(row.recipeId);
    setNotice(null);
    try {
      await action();
      setReload((n) => n + 1);
      return true;
    } catch (error) {
      setNotice(actionMessage(error));
      return false;
    } finally {
      setBusy(null);
    }
  };

  const pages = data ? Math.max(1, Math.ceil(data.totalElements / PAGE_SIZE)) : 1;

  if (failure === 'forbidden') {
    return (
      <section className="sx-stack">
        <h1>{vi.admin.title}</h1>
        <Banner tone="danger" title={vi.admin.page.forbidden} />
      </section>
    );
  }

  return (
    <section className="sx-stack">
      <div>
        <h1>{vi.admin.title}</h1>
        <p className="wk-muted">{vi.admin.page.subtitle}</p>
      </div>

      <div className="sx-row" style={{ flexWrap: 'wrap', alignItems: 'flex-end', gap: 'var(--space-3)' }}>
        <div className="wk-field" style={{ minWidth: 180 }}>
          <label className="wk-label" htmlFor="nutrition-status">
            {vi.admin.page.statusFilter}
          </label>
          <select
            id="nutrition-status"
            className="wk-select"
            value={status}
            onChange={(e) => {
              setPage(0);
              setStatus(e.target.value as AdminStatus | '');
            }}
          >
            <option value="">{vi.admin.page.allStatuses}</option>
            {STATUSES.map((s) => (
              <option key={s} value={s}>
                {vi.admin.status[s]}
              </option>
            ))}
          </select>
        </div>
        <div className="wk-field" style={{ minWidth: 240 }}>
          <label className="wk-label" htmlFor="nutrition-search">
            {vi.admin.page.search}
          </label>
          <input
            id="nutrition-search"
            type="search"
            className="wk-input"
            maxLength={100}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      {notice ? <Banner tone="warning" title={notice} /> : null}

      {failure === 'load' ? (
        <p role="alert">{vi.admin.page.loadError}</p>
      ) : data === null ? (
        <p role="status" className="wk-muted">
          {vi.admin.page.loading}
        </p>
      ) : data.items.length === 0 ? (
        <p className="wk-muted">{vi.admin.page.empty}</p>
      ) : (
        <>
          <div className="admin-table-scroll">
            <table className="sx-table">
              <thead>
                <tr>
                  <th>{vi.admin.page.columns.title}</th>
                  <th>{vi.admin.page.columns.status}</th>
                  <th>{vi.admin.page.columns.kcal}</th>
                  <th>{vi.admin.page.columns.lastAttempt}</th>
                  <th>{vi.admin.page.columns.actions}</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((row) => (
                  <tr key={row.recipeId}>
                    <td>{row.title}</td>
                    <td>
                      <span>{vi.admin.status[row.status]}</span>
                      {row.queued ? <div className="wk-small wk-muted">{vi.admin.page.queued}</div> : null}
                      {row.hiddenReason ? <div className="wk-small wk-muted">{row.hiddenReason}</div> : null}
                    </td>
                    <td>{row.kcal != null ? <CalorieValue kcal={row.kcal} compact /> : '—'}</td>
                    <td>
                      {row.lastAttemptAt ? (
                        <>
                          <div className="wk-small">{formatDateTime(row.lastAttemptAt)}</div>
                          {row.queued ? null : row.lastReason ? (
                            <div className="wk-small wk-muted">{vi.admin.reason[row.lastReason]}</div>
                          ) : row.lastOutcome ? (
                            <div className="wk-small wk-muted">{vi.admin.outcome[row.lastOutcome]}</div>
                          ) : null}
                        </>
                      ) : (
                        '—'
                      )}
                    </td>
                    <td>
                      <div className="sx-row" style={{ gap: 'var(--space-2)', flexWrap: 'wrap' }}>
                        <button
                          type="button"
                          className="wk-btn wk-btn--secondary wk-btn--sm"
                          disabled={busy === row.recipeId || row.queued}
                          onClick={() => run(row, () => nutritionApi.recalculate(row.recipeId))}
                        >
                          {vi.admin.page.recalculate}
                        </button>
                        {row.status === 'HIDDEN' ? (
                          <button
                            type="button"
                            className="wk-btn wk-btn--ghost wk-btn--sm"
                            disabled={busy === row.recipeId}
                            onClick={() => run(row, () => nutritionApi.unhide(row.recipeId))}
                          >
                            {vi.admin.page.unhide}
                          </button>
                        ) : row.status !== 'NO_DATA' ? (
                          <button
                            type="button"
                            className="wk-btn wk-btn--ghost wk-btn--sm"
                            onClick={() => setHiding(row)}
                          >
                            {vi.admin.page.hide}
                          </button>
                        ) : null}
                        <button type="button" className="wk-btn wk-btn--ghost wk-btn--sm" onClick={() => setHistory(row)}>
                          {vi.admin.page.history}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {pages > 1 ? (
            <nav className="wk-pagination" aria-label={vi.admin.page.pagination}>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                {vi.admin.page.prev}
              </button>
              <span aria-current="page">{vi.admin.page.pageOf(page + 1, pages)}</span>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={page + 1 >= pages}
                onClick={() => setPage((p) => p + 1)}
              >
                {vi.admin.page.next}
              </button>
            </nav>
          ) : null}
        </>
      )}

      {hiding ? (
        <HideDialog
          title={hiding.title}
          busy={busy === hiding.recipeId}
          onCancel={() => setHiding(null)}
          onConfirm={async (reason) => {
            if (await run(hiding, () => nutritionApi.hide(hiding.recipeId, { reason }))) setHiding(null);
          }}
        />
      ) : null}
      {history ? (
        <AttemptHistory recipeId={history.recipeId} title={history.title} onClose={() => setHistory(null)} />
      ) : null}
    </section>
  );
}
