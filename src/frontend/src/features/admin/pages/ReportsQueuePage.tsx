import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { formatRelativeAge, getErrorMessage } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { ReportQueuePageDto, ReportReason, ReportTargetType } from '../types';

const PAGE_SIZE = 20;
const TARGET_CHIPS: Array<{ value: ReportTargetType | ''; label: string }> = [
  { value: '', label: strings.reports.filters.all },
  { value: 'RECIPE', label: strings.reports.filters.RECIPE },
  { value: 'REVIEW', label: strings.reports.filters.REVIEW },
  { value: 'COOKSNAP', label: strings.reports.filters.COOKSNAP },
  { value: 'USER', label: strings.reports.filters.USER },
];

const REASONS: ReportReason[] = ['SPAM', 'OFFENSIVE', 'COPYRIGHT', 'UNSAFE', 'OTHER'];

export function ReportsQueuePage() {
  const [targetType, setTargetType] = useState<ReportTargetType | ''>('');
  const [reason, setReason] = useState<ReportReason | ''>('');
  const [page, setPage] = useState(0);
  const [reloadTick, setReloadTick] = useState(0);
  const [data, setData] = useState<ReportQueuePageDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setLoading(true);
        setError(null);
        return adminApi.listOpenReports({
          targetType,
          reason,
          page,
          size: PAGE_SIZE,
        });
      })
      .then((response) => {
        if (active && response !== undefined) setData(response);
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
  }, [targetType, reason, page, reloadTick]);

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <div>
          <h1>{strings.reports.title}</h1>
          <p className="wk-muted">{strings.reports.subtitle(data?.totalElements ?? 0)}</p>
        </div>
        <div className="wk-field" style={{ minWidth: 200 }}>
          <label className="wk-label" htmlFor="report-reason-filter">
            {strings.reports.reasonLabel}
          </label>
          <select
            id="report-reason-filter"
            className="wk-select"
            value={reason}
            onChange={(e) => {
              setReason(e.target.value as ReportReason | '');
              setPage(0);
            }}
          >
            <option value="">{strings.reports.allReasons}</option>
            {REASONS.map((code) => (
              <option key={code} value={code}>
                {strings.reports.reasons[code]}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="wk-chips" role="group" aria-label={strings.reports.title}>
        {TARGET_CHIPS.map((chip) => {
          const active = targetType === chip.value;
          return (
            <button
              key={chip.value || 'ALL'}
              type="button"
              className={active ? 'wk-chip wk-chip--active' : 'wk-chip'}
              aria-pressed={active}
              onClick={() => {
                setTargetType(chip.value);
                setPage(0);
              }}
            >
              {chip.label}
            </button>
          );
        })}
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
      ) : data && data.items.length === 0 ? (
        <div className="wk-state">
          <h2 className="wk-h3">{strings.reports.emptyTitle}</h2>
          <p>{strings.reports.empty}</p>
        </div>
      ) : data ? (
        <>
          <div style={{ overflowX: 'auto' }}>
            <table className="sx-table">
              <thead>
                <tr>
                  <th>{strings.reports.columns.id}</th>
                  <th>{strings.reports.columns.type}</th>
                  <th>{strings.reports.columns.content}</th>
                  <th>{strings.reports.columns.reason}</th>
                  <th>{strings.reports.columns.reporter}</th>
                  <th>{strings.reports.columns.at}</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.items.map((item) => (
                  <tr key={item.reportId}>
                    <td>{item.reportId}</td>
                    <td>
                      <div className="sx-row" style={{ flexWrap: 'wrap' }}>
                        <span className="wk-badge wk-badge--draft">{strings.reports.filters[item.targetType]}</span>
                        {item.autoQuarantined ? (
                          <span className="wk-badge wk-badge--rejected">{strings.reports.autoQuarantinedBadge}</span>
                        ) : null}
                        {item.openReportCount > 1 ? (
                          <span className="wk-badge wk-badge--pending">
                            {strings.reports.batchCountBadge(item.openReportCount)}
                          </span>
                        ) : null}
                      </div>
                    </td>
                    <td>{item.targetSnippet}</td>
                    <td>{strings.reports.reasons[item.reason] ?? item.reason}</td>
                    <td>{item.reporterDisplayName}</td>
                    <td>{formatRelativeAge(item.createdAt)}</td>
                    <td style={{ textAlign: 'right' }}>
                      <Link className="wk-btn wk-btn--ghost wk-btn--sm" to={`/admin/reports/${item.reportId}`}>
                        {strings.reports.viewAction}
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
    </section>
  );
}
