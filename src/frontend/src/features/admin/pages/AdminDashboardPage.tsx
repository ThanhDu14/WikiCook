import { useEffect, useState } from 'react';
import { hasRole } from '@/features/auth/lib/roles';
import { useAuth } from '@/features/auth/useAuth';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import {
  emitBadgesRefresh,
  formatRelativeAge,
  formatShortDate,
  getErrorMessage,
  isConflictError,
} from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { DashboardMetricsDto, PublishedRecipePageDto } from '../types';

const PUBLISHED_PAGE_SIZE = 10;
const ARCHIVE_REASON_MAX = 500;

interface ArchiveTarget {
  recipeId: number;
  title: string;
  version: number | null;
}

export function AdminDashboardPage() {
  const { account } = useAuth();
  const isAdministrator = hasRole(account, 'ADMINISTRATOR');

  const [data, setData] = useState<DashboardMetricsDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [reloadTick, setReloadTick] = useState(0);

  const [searchInput, setSearchInput] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [publishedPage, setPublishedPage] = useState(0);
  const [publishedData, setPublishedData] = useState<PublishedRecipePageDto | null>(null);
  const [publishedLoading, setPublishedLoading] = useState(false);
  const [publishedError, setPublishedError] = useState<string | null>(null);

  const [archiveTarget, setArchiveTarget] = useState<ArchiveTarget | null>(null);
  const [archiveReason, setArchiveReason] = useState('');
  const [archiveBusy, setArchiveBusy] = useState(false);
  const [archiveModalError, setArchiveModalError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [conflictMessage, setConflictMessage] = useState<string | null>(null);

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedQuery(searchInput);
    }, 200);
    return () => window.clearTimeout(timer);
  }, [searchInput]);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setLoading(true);
        setError(null);
        return adminApi.getDashboardMetrics();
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
  }, [reloadTick]);

  useEffect(() => {
    if (!isAdministrator) return undefined;
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setPublishedLoading(true);
        setPublishedError(null);
        return adminApi.listPublishedRecipes({
          q: debouncedQuery,
          page: publishedPage,
          size: PUBLISHED_PAGE_SIZE,
        });
      })
      .then((response) => {
        if (active && response !== undefined) setPublishedData(response);
      })
      .catch((err) => {
        if (active) setPublishedError(getErrorMessage(err, strings.common.loadError));
      })
      .finally(() => {
        if (active) setPublishedLoading(false);
      });
    return () => {
      active = false;
    };
  }, [isAdministrator, debouncedQuery, publishedPage, reloadTick]);

  const openArchiveModal = (target: { recipeId: number; title: string; version?: number }) => {
    const knownVersion =
      target.version ??
      publishedData?.items.find((item) => item.recipeId === target.recipeId)?.version ??
      null;
    setArchiveTarget({ recipeId: target.recipeId, title: target.title, version: knownVersion });
    setArchiveReason('');
    setArchiveModalError(null);
  };

  const closeArchiveModal = () => {
    if (archiveBusy) return;
    setArchiveTarget(null);
    setArchiveReason('');
    setArchiveModalError(null);
  };

  const confirmArchive = async () => {
    if (!archiveTarget) return;
    setArchiveBusy(true);
    setArchiveModalError(null);
    setSuccessMessage(null);
    setConflictMessage(null);
    try {
      const expectedVersion =
        archiveTarget.version ?? (await adminApi.getRecipeModerationDetail(archiveTarget.recipeId)).version;
      await adminApi.archivePublishedRecipe(archiveTarget.recipeId, {
        expectedVersion,
        reason: archiveReason.trim() || null,
      });
      const archivedTitle = archiveTarget.title;
      setArchiveTarget(null);
      setArchiveReason('');
      setSuccessMessage(strings.dashboard.archiveSuccess(archivedTitle));
      setReloadTick((t) => t + 1);
      emitBadgesRefresh();
    } catch (err) {
      if (isConflictError(err)) {
        setArchiveTarget(null);
        setArchiveReason('');
        setConflictMessage(getErrorMessage(err, strings.common.conflictFallback));
        setReloadTick((t) => t + 1);
        emitBadgesRefresh();
      } else {
        setArchiveModalError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setArchiveBusy(false);
    }
  };

  return (
    <section className="sx-stack">
      <div>
        <p className="wk-eyebrow">{strings.dashboard.eyebrow}</p>
        <h1>{strings.dashboard.title}</h1>
      </div>

      {successMessage ? (
        <Banner tone="success" title={successMessage} />
      ) : null}

      {conflictMessage ? (
        <Banner tone="warning" alert title={strings.common.conflictBannerTitle}>
          <p>{conflictMessage}</p>
        </Banner>
      ) : null}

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
      ) : data ? (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))', gap: '16px' }}>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.publishedRecipes}</span>
              <strong>{data.publishedRecipes.toLocaleString('vi-VN')}</strong>
              <span className="wk-caption wk-muted">{strings.dashboard.weeklyDelta(data.publishedRecipesThisWeek)}</span>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.pendingRecipes}</span>
              <strong>{data.pendingRecipes.toLocaleString('vi-VN')}</strong>
              <span className="wk-caption wk-muted">
                {data.oldestPendingSubmittedAt
                  ? strings.dashboard.oldestWaiting(formatRelativeAge(data.oldestPendingSubmittedAt))
                  : ''}
              </span>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.totalUsers}</span>
              <strong>{data.totalUsers.toLocaleString('vi-VN')}</strong>
              <span className="wk-caption wk-muted">{strings.dashboard.weeklyDelta(data.newUsersThisWeek)}</span>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.openReports}</span>
              <strong>{data.openReports.toLocaleString('vi-VN')}</strong>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.activeUsers7d}</span>
              <strong>{data.activeUsers7d.toLocaleString('vi-VN')}</strong>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.totalReviewsAndCooksnaps}</span>
              <strong>{data.totalReviewsAndCooksnaps.toLocaleString('vi-VN')}</strong>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.platformAverageRating}</span>
              <strong>{Number(data.platformAverageRating).toFixed(1)}</strong>
            </div>
            <div className="sx-stat">
              <span className="wk-small wk-muted">{strings.dashboard.stats.proposedIngredients}</span>
              <strong>{data.proposedIngredients.toLocaleString('vi-VN')}</strong>
            </div>
          </div>

          <section className="sx-stack">
            <h2 className="wk-h3">{strings.dashboard.popularHeading}</h2>
            {data.popularRecipes.length === 0 ? (
              <div className="wk-state">
                <p>{strings.dashboard.popularEmpty}</p>
              </div>
            ) : (
              <div className="admin-table-scroll" style={{ overflowX: 'auto' }}>
                <table className="sx-table" style={{ minWidth: isAdministrator ? '640px' : undefined }}>
                  <thead>
                    <tr>
                      <th>{strings.dashboard.popularColumns.recipe}</th>
                      <th>{strings.dashboard.popularColumns.reviews}</th>
                      <th>{strings.dashboard.popularColumns.rating}</th>
                      <th>{strings.dashboard.popularColumns.views}</th>
                      {isAdministrator ? <th>{strings.dashboard.popularColumns.actions}</th> : null}
                    </tr>
                  </thead>
                  <tbody>
                    {data.popularRecipes.map((row) => (
                      <tr key={row.recipeId}>
                        <td>
                          <strong>{row.title}</strong>
                        </td>
                        <td>{row.reviewCount.toLocaleString('vi-VN')}</td>
                        <td>{Number(row.ratingAvg).toFixed(1)}</td>
                        <td>{row.viewCount.toLocaleString('vi-VN')}</td>
                        {isAdministrator ? (
                          <td>
                            <button
                              type="button"
                              className="wk-btn wk-btn--danger wk-btn--sm"
                              onClick={() => openArchiveModal({ recipeId: row.recipeId, title: row.title })}
                            >
                              {strings.dashboard.archiveAction}
                            </button>
                          </td>
                        ) : null}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

          {isAdministrator ? (
            <section className="sx-stack">
              <div className="sx-between" style={{ flexWrap: 'wrap', gap: '12px' }}>
                <div>
                  <h2 className="wk-h3">{strings.dashboard.publishedHeading}</h2>
                  {publishedData ? (
                    <p className="wk-small wk-muted">{strings.dashboard.publishedSubtitle(publishedData.totalElements)}</p>
                  ) : null}
                </div>
                <input
                  type="search"
                  className="wk-input"
                  aria-label={strings.dashboard.publishedSearchLabel}
                  placeholder={strings.dashboard.publishedSearchPlaceholder}
                  value={searchInput}
                  onChange={(e) => {
                    setSearchInput(e.target.value);
                    setPublishedPage(0);
                  }}
                  style={{ maxWidth: '320px', width: '100%' }}
                />
              </div>

              {publishedError ? (
                <Banner tone="danger" alert title={strings.common.loadError}>
                  <p>{publishedError}</p>
                </Banner>
              ) : null}

              {publishedLoading && !publishedData ? (
                <p role="status" className="wk-muted">
                  {strings.common.loading}
                </p>
              ) : publishedData && publishedData.items.length === 0 ? (
                <div className="wk-state">
                  <p>{strings.dashboard.publishedEmpty}</p>
                </div>
              ) : publishedData ? (
                <>
                  <div className="admin-table-scroll" style={{ overflowX: 'auto' }}>
                    <table className="sx-table" style={{ minWidth: '720px' }}>
                      <thead>
                        <tr>
                          <th>{strings.dashboard.publishedColumns.recipe}</th>
                          <th>{strings.dashboard.publishedColumns.author}</th>
                          <th>{strings.dashboard.publishedColumns.rating}</th>
                          <th>{strings.dashboard.publishedColumns.views}</th>
                          <th>{strings.dashboard.publishedColumns.publishedAt}</th>
                          <th>{strings.dashboard.publishedColumns.actions}</th>
                        </tr>
                      </thead>
                      <tbody>
                        {publishedData.items.map((item) => (
                          <tr key={item.recipeId}>
                            <td>
                              <strong>{item.title}</strong>
                            </td>
                            <td>{item.authorDisplayName}</td>
                            <td>
                              {Number(item.ratingAvg).toFixed(1)} ({item.reviewCount.toLocaleString('vi-VN')})
                            </td>
                            <td>{item.viewCount.toLocaleString('vi-VN')}</td>
                            <td>{formatShortDate(item.publishedAt)}</td>
                            <td>
                              <button
                                type="button"
                                className="wk-btn wk-btn--danger wk-btn--sm"
                                onClick={() =>
                                  openArchiveModal({
                                    recipeId: item.recipeId,
                                    title: item.title,
                                    version: item.version,
                                  })
                                }
                              >
                                {strings.dashboard.archiveAction}
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  {publishedData.totalPages > 1 ? (
                    <nav className="sx-between" aria-label={strings.common.paginationLabel}>
                      <button
                        type="button"
                        className="wk-btn wk-btn--secondary wk-btn--sm"
                        disabled={publishedPage === 0}
                        onClick={() => setPublishedPage((p) => Math.max(0, p - 1))}
                      >
                        {strings.common.prevPage}
                      </button>
                      <span className="wk-small wk-muted">
                        {strings.common.pageSummary(publishedData.page, publishedData.totalPages)}
                      </span>
                      <button
                        type="button"
                        className="wk-btn wk-btn--secondary wk-btn--sm"
                        disabled={publishedPage + 1 >= publishedData.totalPages}
                        onClick={() => setPublishedPage((p) => p + 1)}
                      >
                        {strings.common.nextPage}
                      </button>
                    </nav>
                  ) : null}
                </>
              ) : null}
            </section>
          ) : null}
        </>
      ) : null}

      {archiveTarget ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="archive-recipe-dialog-title">
            <h2 className="wk-h3" id="archive-recipe-dialog-title">
              {strings.dashboard.archiveModal.title(archiveTarget.title)}
            </h2>
            <p className="wk-muted">{strings.dashboard.archiveModal.description}</p>

            {archiveModalError ? (
              <Banner tone="danger" alert title={strings.common.actionError}>
                <p>{archiveModalError}</p>
              </Banner>
            ) : null}

            <div className="wk-field">
              <label className="wk-label" htmlFor="archive-recipe-reason">
                {strings.dashboard.archiveModal.reasonLabel}
              </label>
              <textarea
                id="archive-recipe-reason"
                className="wk-textarea"
                maxLength={ARCHIVE_REASON_MAX}
                disabled={archiveBusy}
                placeholder={strings.dashboard.archiveModal.reasonPlaceholder}
                value={archiveReason}
                onChange={(e) => setArchiveReason(e.target.value)}
              />
              <p className="wk-helper">
                <span />
                <span>
                  {archiveReason.length}/{ARCHIVE_REASON_MAX}
                </span>
              </p>
            </div>

            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={archiveBusy}
                onClick={closeArchiveModal}
              >
                {strings.common.cancel}
              </button>
              <button
                type="button"
                className="wk-btn wk-btn--danger"
                disabled={archiveBusy}
                onClick={() => void confirmArchive()}
              >
                {strings.dashboard.archiveModal.confirm}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
