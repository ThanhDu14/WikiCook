import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { emitBadgesRefresh, formatRelativeAge, getErrorMessage, isConflictError } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { ModerationQueueItemDto, ModerationQueuePageDto, RejectionReasonCategory } from '../types';

const PAGE_SIZE = 20;
const MAX_BULK_ITEMS = 20;
const REJECTION_CATEGORIES: RejectionReasonCategory[] = [
  'LOW_QUALITY',
  'INAPPROPRIATE',
  'COPYRIGHT',
  'DUPLICATE',
  'OTHER',
];

export function ModerationQueuePage() {
  const [page, setPage] = useState(0);
  const [data, setData] = useState<ModerationQueuePageDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [conflictBanner, setConflictBanner] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [selectedIds, setSelectedIds] = useState<Set<number>>(new Set());
  const [busy, setBusy] = useState(false);

  const [bulkMode, setBulkMode] = useState<'APPROVE' | 'REJECT' | null>(null);
  const [reasonCategory, setReasonCategory] = useState<RejectionReasonCategory>('LOW_QUALITY');
  const [notes, setNotes] = useState('');

  const loadQueue = useCallback(async (targetPage: number) => {
    setLoading(true);
    setError(null);
    try {
      const response = await adminApi.listModerationQueue(targetPage, PAGE_SIZE);
      setData(response);
      setSelectedIds(new Set());
    } catch (err) {
      setError(getErrorMessage(err, strings.common.loadError));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadQueue(page);
  }, [page, loadQueue]);

  const toggleItem = (item: ModerationQueueItemDto) => {
    if (item.ownSubmission) return;
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (next.has(item.id)) {
        next.delete(item.id);
      } else if (next.size < MAX_BULK_ITEMS) {
        next.add(item.id);
      }
      return next;
    });
  };

  const selectedItems = (data?.items ?? []).filter((item) => selectedIds.has(item.id));

  const executeBulk = async () => {
    if (!bulkMode || selectedItems.length === 0) return;
    setBusy(true);
    setError(null);
    setConflictBanner(null);
    setSuccessMessage(null);
    try {
      const result = await adminApi.bulkModerateRecipes({
        items: selectedItems.map((item) => ({ recipeId: item.id, expectedVersion: item.version })),
        action: bulkMode,
        reasonCategory: bulkMode === 'REJECT' ? reasonCategory : undefined,
        notes: bulkMode === 'REJECT' && notes.trim() ? notes.trim() : undefined,
      });
      setBulkMode(null);
      setNotes('');
      setSuccessMessage(strings.moderation.bulkSuccess(result.processedCount));
      emitBadgesRefresh();
      await loadQueue(page);
    } catch (err) {
      setBulkMode(null);
      if (isConflictError(err)) {
        setConflictBanner(getErrorMessage(err, strings.common.conflictFallback));
        emitBadgesRefresh();
        await loadQueue(page);
      } else {
        setError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <div>
          <h1>{strings.moderation.title}</h1>
          <p className="wk-muted">{strings.moderation.subtitle(data?.totalElements ?? 0)}</p>
        </div>
        <div className="sx-row" style={{ flexWrap: 'wrap' }}>
          <span className="wk-small">{strings.moderation.selectedCount(selectedIds.size)}</span>
          <button
            type="button"
            className="wk-btn wk-btn--secondary"
            disabled={selectedIds.size === 0 || busy}
            onClick={() => setBulkMode('REJECT')}
          >
            {strings.moderation.bulkReject}
          </button>
          <button
            type="button"
            className="wk-btn wk-btn--primary"
            disabled={selectedIds.size === 0 || busy}
            onClick={() => setBulkMode('APPROVE')}
          >
            {strings.moderation.bulkApprove}
          </button>
        </div>
      </div>

      {conflictBanner ? (
        <Banner tone="warning" alert title={strings.common.conflictBannerTitle}>
          <p>{conflictBanner}</p>
        </Banner>
      ) : null}

      {successMessage ? <Banner tone="success" title={successMessage} /> : null}

      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
          <button type="button" className="wk-link" onClick={() => void loadQueue(page)}>
            {strings.common.retry}
          </button>
        </Banner>
      ) : null}

      {loading ? (
        <p role="status" className="wk-muted">
          {strings.common.loading}
        </p>
      ) : data && data.items.length === 0 ? (
        <div className="wk-state">
          <h2 className="wk-h3">{strings.moderation.emptyTitle}</h2>
          <p>{strings.moderation.empty}</p>
        </div>
      ) : data ? (
        <>
          <div style={{ overflowX: 'auto' }}>
            <table className="sx-table">
              <thead>
                <tr>
                  <th style={{ width: 44 }} aria-label="Chọn" />
                  <th>{strings.moderation.columns.recipe}</th>
                  <th>{strings.moderation.columns.author}</th>
                  <th>{strings.moderation.columns.cuisine}</th>
                  <th>{strings.moderation.columns.waiting}</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.items.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <input
                        type="checkbox"
                        aria-label={strings.moderation.selectAria(item.title)}
                        checked={selectedIds.has(item.id)}
                        disabled={item.ownSubmission || busy}
                        onChange={() => toggleItem(item)}
                      />
                    </td>
                    <td>
                      <div className="sx-row" style={{ flexWrap: 'wrap' }}>
                        {item.coverImageUrl ? (
                          <img
                            src={item.coverImageUrl}
                            alt={item.title}
                            style={{ width: 48, height: 36, objectFit: 'cover', borderRadius: 6 }}
                          />
                        ) : null}
                        <strong>{item.title}</strong>
                        {item.resubmitted ? (
                          <span className="wk-badge wk-badge--revision">{strings.moderation.badges.resubmitted}</span>
                        ) : null}
                        {item.ownSubmission ? (
                          <span className="wk-badge wk-badge--draft">{strings.moderation.badges.ownSubmission}</span>
                        ) : null}
                      </div>
                    </td>
                    <td>{item.authorDisplayName}</td>
                    <td>{item.cuisineName || item.categoryName || strings.common.notAvailable}</td>
                    <td>{formatRelativeAge(item.submittedAt)}</td>
                    <td style={{ textAlign: 'right' }}>
                      <Link className="wk-btn wk-btn--ghost wk-btn--sm" to={`/admin/moderation/${item.id}`}>
                        {strings.moderation.viewDetail}
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {data.totalPages > 1 ? (
            <nav className="wk-pagination" aria-label={strings.common.paginationLabel}>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                {strings.common.prevPage}
              </button>
              <span aria-current="page">{strings.common.pageSummary(page, data.totalPages)}</span>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={page + 1 >= data.totalPages}
                onClick={() => setPage((p) => p + 1)}
              >
                {strings.common.nextPage}
              </button>
            </nav>
          ) : null}
        </>
      ) : null}

      {bulkMode === 'APPROVE' ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="bulk-approve-title">
            <h2 className="wk-h3" id="bulk-approve-title">
              {strings.moderation.bulkApproveConfirmTitle(selectedItems.length)}
            </h2>
            <p className="wk-muted">{strings.moderation.bulkApproveConfirmBody}</p>
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setBulkMode(null)}
              >
                {strings.common.cancel}
              </button>
              <button type="button" className="wk-btn wk-btn--primary" disabled={busy} onClick={executeBulk}>
                {strings.common.confirm}
              </button>
            </div>
          </div>
        </div>
      ) : null}

      {bulkMode === 'REJECT' ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="bulk-reject-title">
            <h2 className="wk-h3" id="bulk-reject-title">
              {strings.moderation.dialog.bulkRejectTitle(selectedItems.length)}
            </h2>
            <p className="wk-muted">{strings.moderation.dialog.rejectHint}</p>
            <div className="wk-field">
              <label className="wk-label" htmlFor="bulk-reject-reason">
                {strings.moderation.dialog.reasonLabel}
              </label>
              <select
                id="bulk-reject-reason"
                className="wk-select"
                value={reasonCategory}
                onChange={(e) => setReasonCategory(e.target.value as RejectionReasonCategory)}
              >
                {REJECTION_CATEGORIES.map((code) => (
                  <option key={code} value={code}>
                    {strings.moderation.rejectionCategories[code]}
                  </option>
                ))}
              </select>
            </div>
            <div className="wk-field">
              <label className="wk-label" htmlFor="bulk-reject-notes">
                {strings.moderation.dialog.notesLabel}
              </label>
              <textarea
                id="bulk-reject-notes"
                className="wk-textarea"
                maxLength={950}
                placeholder={strings.moderation.dialog.notesPlaceholder}
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
              />
              <p className="wk-helper">
                <span />
                <span>{notes.length}/950</span>
              </p>
            </div>
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setBulkMode(null)}
              >
                {strings.common.cancel}
              </button>
              <button type="button" className="wk-btn wk-btn--danger" disabled={busy} onClick={executeBulk}>
                {strings.moderation.dialog.confirmReject}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
