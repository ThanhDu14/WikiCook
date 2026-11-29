import { useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { formatRelativeAge, getErrorMessage } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { DashboardMetricsDto } from '../types';

export function AdminDashboardPage() {
  const [data, setData] = useState<DashboardMetricsDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [reloadTick, setReloadTick] = useState(0);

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

  return (
    <section className="sx-stack">
      <div>
        <p className="wk-eyebrow">{strings.dashboard.eyebrow}</p>
        <h1>{strings.dashboard.title}</h1>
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
              <div style={{ overflowX: 'auto' }}>
                <table className="sx-table">
                  <thead>
                    <tr>
                      <th>{strings.dashboard.popularColumns.recipe}</th>
                      <th>{strings.dashboard.popularColumns.reviews}</th>
                      <th>{strings.dashboard.popularColumns.rating}</th>
                      <th>{strings.dashboard.popularColumns.views}</th>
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
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      ) : null}
    </section>
  );
}
