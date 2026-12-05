import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { emitBadgesRefresh, formatRelativeAge, getErrorMessage, isConflictError } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { ReportDetailDto, ReportResolutionType } from '../types';

const SUSPENSION_PRESETS = [1, 7, 30] as const;

export function ReportDetailPage() {
  const { id } = useParams();
  const reportId = Number(id);
  const navigate = useNavigate();

  const [detail, setDetail] = useState<ReportDetailDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [conflictBanner, setConflictBanner] = useState<string | null>(null);
  const [validationError, setValidationError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [action, setAction] = useState<ReportResolutionType>('HIDE_CONTENT');
  const [suspensionDays, setSuspensionDays] = useState<number>(7);
  const [reason, setReason] = useState('');

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        if (!Number.isFinite(reportId) || reportId <= 0) {
          throw new Error(strings.common.loadError);
        }
        setLoading(true);
        setError(null);
        return adminApi.getReportDetail(reportId);
      })
      .then((response) => {
        if (active && response !== undefined) {
          setDetail(response);
          if (response.targetType === 'USER') {
            setAction('SUSPEND_USER');
          }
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
  }, [reportId]);

  const refreshDetail = async () => {
    try {
      const response = await adminApi.getReportDetail(reportId);
      setDetail(response);
    } catch {
      // Keep conflict banner visible.
    }
  };

  const handleResolve = async () => {
    if (!detail) return;
    const trimmedReason = reason.trim();
    if ((action === 'WARN_USER' || action === 'SUSPEND_USER') && !trimmedReason) {
      setValidationError(strings.reports.detail.reasonRequiredForDiscipline);
      return;
    }
    setValidationError(null);
    setBusy(true);
    setError(null);
    setConflictBanner(null);

    try {
      await adminApi.resolveReport(detail.reportId, {
        action,
        reason: trimmedReason || undefined,
        suspensionDays: action === 'SUSPEND_USER' ? suspensionDays : undefined,
      });
      emitBadgesRefresh();
      navigate('/admin/reports');
    } catch (err) {
      if (isConflictError(err)) {
        setConflictBanner(getErrorMessage(err, strings.common.conflictFallback));
        emitBadgesRefresh();
        await refreshDetail();
      } else {
        setError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  if (loading) {
    return (
      <p role="status" className="wk-muted">
        {strings.common.loading}
      </p>
    );
  }

  if (error && !detail) {
    return (
      <section className="sx-stack">
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
        </Banner>
        <Link className="wk-btn wk-btn--secondary" to="/admin/reports" style={{ width: 'fit-content' }}>
          {strings.reports.detail.back}
        </Link>
      </section>
    );
  }

  if (!detail) return null;

  const availableActions: ReportResolutionType[] =
    detail.targetType === 'USER'
      ? ['WARN_USER', 'SUSPEND_USER', 'DISMISS']
      : ['HIDE_CONTENT', 'DELETE_CONTENT', 'WARN_USER', 'SUSPEND_USER', 'DISMISS'];

  const isQuarantinedReviewOrCooksnap =
    detail.autoQuarantined && (detail.targetType === 'REVIEW' || detail.targetType === 'COOKSNAP');

  return (
    <section className="sx-stack">
      <div className="sx-row">
        <Link to="/admin/reports" className="wk-icon-btn wk-icon-btn--plain" aria-label={strings.reports.detail.back}>
          <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="m15 18-6-6 6-6" />
          </svg>
        </Link>
        <div>
          <h1>{strings.reports.detail.titlePrefix(detail.reportId, strings.reports.filters[detail.targetType])}</h1>
          <div className="sx-row" style={{ marginTop: 4 }}>
            <span className="wk-badge wk-badge--draft">{detail.targetContext.currentVisibility}</span>
            {detail.autoQuarantined ? (
              <span className="wk-badge wk-badge--rejected">{strings.reports.autoQuarantinedBadge}</span>
            ) : null}
            {detail.openReportCount > 1 ? (
              <span className="wk-badge wk-badge--pending">
                {strings.reports.batchCountBadge(detail.openReportCount)}
              </span>
            ) : null}
          </div>
        </div>
      </div>

      {conflictBanner ? (
        <Banner tone="warning" alert title={strings.common.conflictBannerTitle}>
          <p>{conflictBanner}</p>
          <Link className="wk-link" to="/admin/reports">
            {strings.reports.detail.back}
          </Link>
        </Banner>
      ) : null}

      {error ? (
        <Banner tone="danger" alert title={strings.common.actionError}>
          <p>{error}</p>
        </Banner>
      ) : null}

      <div style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1.4fr) minmax(0, 1fr)', gap: '24px' }}>
        <section className="sx-stack">
          <div className="sx-card sx-stack">
            <p className="wk-eyebrow">{strings.reports.detail.reportedContentHeading(detail.targetContext.recipeTitle)}</p>
            <div className="sx-between">
              <strong>{detail.targetContext.authorDisplayName}</strong>
              <span className="wk-caption wk-muted">{formatRelativeAge(detail.createdAt)}</span>
            </div>
            {detail.targetContext.rating ? (
              <p className="wk-small">★ {detail.targetContext.rating} / 5</p>
            ) : null}
            {detail.targetContext.contentText ? <p>{detail.targetContext.contentText}</p> : null}
            {detail.targetContext.mediaUrl ? (
              <img
                src={detail.targetContext.mediaUrl}
                alt={strings.reports.detail.reportedContentHeading(detail.targetContext.recipeTitle)}
                style={{ width: '100%', maxHeight: 260, objectFit: 'cover', borderRadius: 12 }}
              />
            ) : null}
          </div>

          <div className="sx-card sx-stack">
            <p className="wk-eyebrow">{strings.reports.detail.reporterHeading(detail.reporterDisplayName)}</p>
            <p>
              <strong>{strings.reports.reasons[detail.reason] ?? detail.reason}</strong>
              {detail.reporterDetails ? ` — “${detail.reporterDetails}”` : ''}
            </p>
          </div>
        </section>

        <section className="sx-stack">
          <div className="sx-card sx-stack">
            <p className="wk-eyebrow">
              {strings.reports.detail.historyHeading(detail.targetContext.authorDisplayName)}
            </p>
            <p className="wk-small">
              {strings.reports.detail.historySummary(
                detail.subjectHistory.warningCount,
                detail.subjectHistory.suspensionCount,
                detail.subjectHistory.openReportCount,
              )}
            </p>
          </div>

          <div className="sx-card sx-stack">
            <p className="wk-label">{strings.reports.detail.resolutionLabel}</p>
            {availableActions.map((option) => (
              <label key={option} className="wk-check">
                <input
                  type="radio"
                  name="report-resolution"
                  checked={action === option}
                  disabled={busy}
                  onChange={() => {
                    setAction(option);
                    setValidationError(null);
                  }}
                />
                <span>{strings.reports.detail.actions[option]}</span>
              </label>
            ))}

            {isQuarantinedReviewOrCooksnap && action === 'DISMISS' ? (
              <Banner tone="info" title={strings.reports.detail.dismissRestoreNote} />
            ) : null}

            {action === 'SUSPEND_USER' ? (
              <div className="wk-field">
                <span className="wk-label">{strings.reports.detail.suspensionDaysLabel}</span>
                <div className="wk-segmented" role="group" aria-label={strings.reports.detail.suspensionDaysLabel}>
                  {SUSPENSION_PRESETS.map((days) => (
                    <button
                      key={days}
                      type="button"
                      aria-pressed={suspensionDays === days}
                      disabled={busy}
                      onClick={() => setSuspensionDays(days)}
                    >
                      {strings.reports.detail.dayOption(days)}
                    </button>
                  ))}
                </div>
              </div>
            ) : null}

            <div className={validationError ? 'wk-field is-error' : 'wk-field'}>
              <label className="wk-label" htmlFor="report-resolve-reason">
                {strings.reports.detail.reasonInputLabel}
              </label>
              <textarea
                id="report-resolve-reason"
                className="wk-textarea"
                maxLength={500}
                disabled={busy}
                placeholder={strings.reports.detail.reasonPlaceholder}
                value={reason}
                onChange={(e) => {
                  setReason(e.target.value);
                  if (validationError && e.target.value.trim().length > 0) {
                    setValidationError(null);
                  }
                }}
              />
              {validationError ? <p className="wk-error">{validationError}</p> : null}
            </div>

            <button
              type="button"
              className="wk-btn wk-btn--primary wk-btn--block"
              disabled={busy}
              onClick={handleResolve}
            >
              {strings.reports.detail.submitButton}
            </button>
          </div>
        </section>
      </div>
    </section>
  );
}
