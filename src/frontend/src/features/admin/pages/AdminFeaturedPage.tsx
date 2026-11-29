import { useCallback, useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { formatShortDate, getErrorMessage } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { CandidateRecipeDto, FeaturedRecipeAdminItemDto } from '../types';

export function AdminFeaturedPage() {
  const [items, setItems] = useState<FeaturedRecipeAdminItemDto[]>([]);
  const [orderDirty, setOrderDirty] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [candidates, setCandidates] = useState<CandidateRecipeDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const loadFeatured = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await adminApi.listFeaturedRecipes();
      setItems(response);
      setOrderDirty(false);
    } catch (err) {
      setError(getErrorMessage(err, strings.common.loadError));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadFeatured();
  }, [loadFeatured]);

  useEffect(() => {
    const q = searchQuery.trim();
    if (!q) {
      setCandidates([]);
      return;
    }
    const timer = window.setTimeout(() => {
      adminApi
        .searchFeaturedCandidates(q, 10)
        .then(setCandidates)
        .catch(() => {});
    }, 250);
    return () => window.clearTimeout(timer);
  }, [searchQuery]);

  const nextAvailableSlot = (): number => {
    const used = new Set(items.map((it) => it.position));
    for (let pos = 1; pos <= 10; pos += 1) {
      if (!used.has(pos)) return pos;
    }
    return 10;
  };

  const handlePin = async (recipeId: number) => {
    setBusy(true);
    setActionError(null);
    try {
      const updated = await adminApi.pinFeaturedRecipe({
        recipeId,
        position: nextAvailableSlot(),
      });
      setItems(updated);
      setOrderDirty(false);
      setCandidates((prev) => prev.filter((c) => c.recipeId !== recipeId));
    } catch (err) {
      setActionError(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  const handleUnpin = async (recipeId: number) => {
    setBusy(true);
    setActionError(null);
    try {
      await adminApi.unpinFeaturedRecipe(recipeId);
      await loadFeatured();
    } catch (err) {
      setActionError(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  const moveItem = (index: number, delta: -1 | 1) => {
    const target = index + delta;
    if (target < 0 || target >= items.length) return;
    setItems((prev) => {
      const copy = [...prev];
      const [moved] = copy.splice(index, 1);
      copy.splice(target, 0, moved);
      return copy.map((entry, idx) => ({ ...entry, position: idx + 1 }));
    });
    setOrderDirty(true);
  };

  const handleSaveOrder = async () => {
    if (items.length === 0) return;
    setBusy(true);
    setActionError(null);
    try {
      const updated = await adminApi.reorderFeaturedRecipes({
        orderedRecipeIds: items.map((it) => it.recipeId),
      });
      setItems(updated);
      setOrderDirty(false);
    } catch (err) {
      setActionError(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <div>
          <h1>{strings.featured.title}</h1>
          <p className="wk-muted">{strings.featured.counter(items.length)}</p>
        </div>
        <div className="sx-row" style={{ flexWrap: 'wrap' }}>
          <div className="wk-search" style={{ width: 320 }}>
            <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
              <circle cx="11" cy="11" r="8" />
              <path d="m21 21-4.3-4.3" />
            </svg>
            <input
              className="wk-input"
              placeholder={strings.featured.searchPlaceholder}
              aria-label={strings.featured.searchAria}
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
          {orderDirty ? (
            <button
              type="button"
              className="wk-btn wk-btn--primary"
              disabled={busy}
              onClick={() => void handleSaveOrder()}
            >
              {strings.featured.saveOrder}
            </button>
          ) : null}
        </div>
      </div>

      {items.length >= 10 ? <Banner tone="warning" title={strings.featured.limitBanner} /> : null}
      {actionError ? <Banner tone="danger" alert title={actionError} /> : null}
      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
        </Banner>
      ) : null}

      {candidates.length > 0 ? (
        <section className="sx-card sx-stack">
          <h2 className="wk-h3">{strings.featured.candidatesHeading}</h2>
          <div className="sx-list">
            {candidates.map((cand) => (
              <div key={cand.recipeId} className="sx-between">
                <div>
                  <strong>{cand.title}</strong>
                  <p className="wk-caption wk-muted">
                    {cand.authorDisplayName} · ★ {cand.ratingAvg} ({cand.reviewCount})
                  </p>
                </div>
                <button
                  type="button"
                  className="wk-btn wk-btn--primary wk-btn--sm"
                  disabled={busy}
                  onClick={() => void handlePin(cand.recipeId)}
                >
                  {strings.featured.pinButton}
                </button>
              </div>
            ))}
          </div>
        </section>
      ) : null}

      {loading ? (
        <p role="status" className="wk-muted">
          {strings.common.loading}
        </p>
      ) : items.length === 0 ? (
        <div className="wk-state">
          <p>{strings.featured.empty}</p>
        </div>
      ) : (
        <div style={{ overflowX: 'auto' }}>
          <table className="sx-table">
            <thead>
              <tr>
                <th>{strings.featured.columns.position}</th>
                <th>{strings.featured.columns.recipe}</th>
                <th>{strings.featured.columns.author}</th>
                <th>{strings.featured.columns.rating}</th>
                <th>{strings.featured.columns.publishedAt}</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {items.map((item, idx) => (
                <tr key={item.recipeId}>
                  <td>{item.position}</td>
                  <td>
                    <strong>{item.title}</strong>
                  </td>
                  <td>{item.authorDisplayName}</td>
                  <td>
                    ★ {item.ratingAvg} ({item.reviewCount})
                  </td>
                  <td>{formatShortDate(item.publishedAt)}</td>
                  <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                    <div className="sx-row" style={{ justifyContent: 'flex-end' }}>
                      <button
                        type="button"
                        className="wk-btn wk-btn--ghost wk-btn--sm"
                        disabled={busy || idx === 0}
                        onClick={() => moveItem(idx, -1)}
                      >
                        {strings.featured.moveUp}
                      </button>
                      <button
                        type="button"
                        className="wk-btn wk-btn--ghost wk-btn--sm"
                        disabled={busy || idx === items.length - 1}
                        onClick={() => moveItem(idx, 1)}
                      >
                        {strings.featured.moveDown}
                      </button>
                      <button
                        type="button"
                        className="wk-btn wk-btn--ghost wk-btn--sm"
                        disabled={busy}
                        onClick={() => void handleUnpin(item.recipeId)}
                      >
                        {strings.featured.unpinButton}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
