import { useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { formatShortDateTime, getErrorMessage } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { AuditLogDto, AuditLogPageDto } from '../types';

const PAGE_SIZE = 20;

function formatDetailsSummary(details: Record<string, unknown> | null): string {
  if (!details) return strings.common.notAvailable;
  const entries = Object.entries(details)
    .filter(([, v]) => v !== null && v !== undefined && v !== '')
    .slice(0, 3)
    .map(([k, v]) => `${k}: ${typeof v === 'object' ? JSON.stringify(v) : String(v)}`);
  return entries.length > 0 ? entries.join(' · ') : strings.common.notAvailable;
}

export function AdminAuditLogsPage() {
  const [actorIdInput, setActorIdInput] = useState('');
  const [actionInput, setActionInput] = useState('');
  const [targetTypeInput, setTargetTypeInput] = useState('');
  const [fromDateInput, setFromDateInput] = useState('');
  const [toDateInput, setToDateInput] = useState('');

  const [appliedFilters, setAppliedFilters] = useState({
    actorId: undefined as number | undefined,
    action: '',
    targetType: '',
    from: '',
    to: '',
  });
  const [page, setPage] = useState(0);
  const [reloadTick, setReloadTick] = useState(0);

  const [data, setData] = useState<AuditLogPageDto | null>(null);
  const [actorNames, setActorNames] = useState<Record<string, string>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedEntry, setSelectedEntry] = useState<AuditLogDto | null>(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(async () => {
        if (!active) return;
        setLoading(true);
        setError(null);
        const response = await adminApi.listAuditLogs({
          actorId: appliedFilters.actorId,
          action: appliedFilters.action || undefined,
          targetType: appliedFilters.targetType || undefined,
          from: appliedFilters.from ? `${appliedFilters.from}T00:00:00Z` : undefined,
          to: appliedFilters.to ? `${appliedFilters.to}T23:59:59Z` : undefined,
          page,
          size: PAGE_SIZE,
        });
        if (!active) return;
        setData(response);

        const distinctActorIds = Array.from(
          new Set(
            response.content
              .map((row) => row.actorId)
              .filter((id): id is number => id !== null && id > 0),
          ),
        );
        if (distinctActorIds.length > 0) {
          const names = await adminApi.lookupAuditActorNames(distinctActorIds);
          if (active) setActorNames(names);
        } else {
          setActorNames({});
        }
      })
      .catch((err) => {
        if (active) setError(getErrorMessage(err, strings.common.loadError));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [appliedFilters, page, reloadTick]);

  const resolveActorLabel = (actorId: number | null): string => {
    if (actorId === null) return strings.common.systemActor;
    return actorNames[String(actorId)] ?? strings.common.deletedUser;
  };

  const applyFilters = () => {
    const parsedActorId = Number.parseInt(actorIdInput.trim(), 10);
    setPage(0);
    setAppliedFilters({
      actorId: Number.isFinite(parsedActorId) && parsedActorId > 0 ? parsedActorId : undefined,
      action: actionInput,
      targetType: targetTypeInput,
      from: fromDateInput,
      to: toDateInput,
    });
  };

  const resetFilters = () => {
    setActorIdInput('');
    setActionInput('');
    setTargetTypeInput('');
    setFromDateInput('');
    setToDateInput('');
    setPage(0);
    setAppliedFilters({
      actorId: undefined,
      action: '',
      targetType: '',
      from: '',
      to: '',
    });
  };

  return (
    <section className="sx-stack">
      <div>
        <h1>{strings.audit.title}</h1>
        <p className="wk-muted">{strings.audit.subtitle}</p>
      </div>

      <div className="sx-row" style={{ flexWrap: 'wrap', alignItems: 'flex-end', gap: 'var(--space-3)' }}>
        <div className="wk-field" style={{ width: 150 }}>
          <label className="wk-label" htmlFor="audit-actor-id">
            {strings.audit.filters.actorId}
          </label>
          <input
            id="audit-actor-id"
            type="number"
            min={1}
            className="wk-input"
            value={actorIdInput}
            onChange={(e) => setActorIdInput(e.target.value)}
          />
        </div>

        <div className="wk-field" style={{ minWidth: 210 }}>
          <label className="wk-label" htmlFor="audit-action">
            {strings.audit.filters.action}
          </label>
          <select
            id="audit-action"
            className="wk-select"
            value={actionInput}
            onChange={(e) => setActionInput(e.target.value)}
          >
            <option value="">{strings.audit.filters.allActions}</option>
            {strings.audit.actionsList.map((act) => (
              <option key={act} value={act}>
                {act}
              </option>
            ))}
          </select>
        </div>

        <div className="wk-field" style={{ minWidth: 160 }}>
          <label className="wk-label" htmlFor="audit-target-type">
            {strings.audit.filters.targetType}
          </label>
          <select
            id="audit-target-type"
            className="wk-select"
            value={targetTypeInput}
            onChange={(e) => setTargetTypeInput(e.target.value)}
          >
            <option value="">{strings.audit.filters.allTargets}</option>
            {strings.audit.targetTypes.map((tt) => (
              <option key={tt} value={tt}>
                {tt}
              </option>
            ))}
          </select>
        </div>

        <div className="wk-field">
          <label className="wk-label" htmlFor="audit-from-date">
            {strings.audit.filters.from}
          </label>
          <input
            id="audit-from-date"
            type="date"
            className="wk-input"
            value={fromDateInput}
            onChange={(e) => setFromDateInput(e.target.value)}
          />
        </div>

        <div className="wk-field">
          <label className="wk-label" htmlFor="audit-to-date">
            {strings.audit.filters.to}
          </label>
          <input
            id="audit-to-date"
            type="date"
            className="wk-input"
            value={toDateInput}
            onChange={(e) => setToDateInput(e.target.value)}
          />
        </div>

        <div className="sx-row">
          <button type="button" className="wk-btn wk-btn--primary" onClick={applyFilters}>
            {strings.audit.filters.apply}
          </button>
          <button type="button" className="wk-btn wk-btn--secondary" onClick={resetFilters}>
            {strings.audit.filters.reset}
          </button>
        </div>
      </div>

      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
          <button type="button" className="wk-link" onClick={() => setReloadTick((t) => t + 1)}>
            {strings.common.retry}
          </button>
        </Banner>
      ) : null}

      {loading ? (
        <p role="status" className="wk-muted">
          {strings.common.loading}
        </p>
      ) : data && data.content.length === 0 ? (
        <div className="wk-state">
          <p>{strings.audit.empty}</p>
        </div>
      ) : data ? (
        <>
          <div className="admin-table-scroll" style={{ overflowX: 'auto' }}>
            <table className="sx-table" style={{ minWidth: 760 }}>
              <thead>
                <tr>
                  <th>{strings.audit.columns.at}</th>
                  <th>{strings.audit.columns.actor}</th>
                  <th>{strings.audit.columns.action}</th>
                  <th>{strings.audit.columns.target}</th>
                  <th>{strings.audit.columns.summary}</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.content.map((entry) => (
                  <tr key={entry.id}>
                    <td>{formatShortDateTime(entry.createdAt)}</td>
                    <td>{resolveActorLabel(entry.actorId)}</td>
                    <td>
                      <code>{entry.action}</code>
                    </td>
                    <td>
                      {entry.targetType
                        ? `${entry.targetType}${entry.targetId !== null ? ` #${entry.targetId}` : ''}`
                        : strings.common.notAvailable}
                    </td>
                    <td>{formatDetailsSummary(entry.details)}</td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="wk-btn wk-btn--ghost wk-btn--sm"
                        onClick={() => setSelectedEntry(entry)}
                      >
                        {strings.audit.viewDetail}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {page > 0 || data.hasNext ? (
            <nav className="wk-pagination" aria-label={strings.common.paginationLabel}>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                {strings.common.prevPage}
              </button>
              <span aria-current="page">{page + 1}</span>
              <button
                type="button"
                className="wk-btn wk-btn--ghost wk-btn--sm"
                disabled={!data.hasNext}
                onClick={() => setPage((p) => p + 1)}
              >
                {strings.common.nextPage}
              </button>
            </nav>
          ) : null}
        </>
      ) : null}

      {selectedEntry ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="audit-detail-title">
            <h2 className="wk-h3" id="audit-detail-title">
              {strings.audit.modal.title(selectedEntry.id)}
            </h2>
            <p className="wk-small">
              <code>{selectedEntry.action}</code> · {resolveActorLabel(selectedEntry.actorId)} ·{' '}
              {formatShortDateTime(selectedEntry.createdAt)}
            </p>
            <p className="wk-small wk-muted">
              {strings.audit.modal.ipLabel}: {selectedEntry.ipAddress ?? strings.common.notAvailable}
            </p>
            <div>
              <p className="wk-label">{strings.audit.modal.detailsLabel}</p>
              <pre
                style={{
                  marginTop: 6,
                  padding: 12,
                  borderRadius: 12,
                  background: 'var(--color-surface-alt)',
                  overflowX: 'auto',
                  fontSize: 13,
                }}
              >
                {JSON.stringify(selectedEntry.details ?? {}, null, 2)}
              </pre>
            </div>
            <div className="wk-dialog__actions">
              <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setSelectedEntry(null)}>
                {strings.common.close}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
