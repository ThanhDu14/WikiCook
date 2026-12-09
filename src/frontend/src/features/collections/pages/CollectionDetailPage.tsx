import { useCallback, useEffect, useId, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';
import { NotFoundPage } from '@/app/NotFoundPage';
import { RecipeCard } from '@/shared/ui/RecipeCard';
import type { RecipeCard as RecipeCardData } from '@/features/search/types';
import { collectionsApi } from '../api/collectionsApi';
import { ConfirmDialog } from '../components/CollectionDialogs';
import { Modal } from '../components/Modal';
import { EmptyState, ErrorNotice, Loading, OfflineNotice } from '../components/PageStates';
import { Toast } from '../components/Toast';
import { useRemote } from '../hooks/useRemote';
import { messageFor } from '../lib/problem';
import { setStatus } from '../lib/savedStore';
import { strings } from '../strings.vi';
import type { CollectionRecipeItem, SortKey } from '../types';

const UNDO_MS = 5000;

function toCard(item: CollectionRecipeItem): RecipeCardData {
  return {
    id: item.recipeId,
    title: item.title,
    coverImageUrl: item.coverImageUrl,
    totalTimeMinutes: item.totalTimeMinutes ?? 0,
    difficulty: item.difficulty ?? 'EASY',
    ratingAvg: item.ratingAvg,
    reviewCount: item.reviewCount ?? 0,
    conflicts: [],
  };
}

interface ToastState {
  text: string;
  actionLabel?: string;
  onAction?: () => void;
  error?: boolean;
}

/** BM02 / BM05: "Đã lưu" or one collection - cards, sort, 20 per page, remove, and the "no longer available" items (US4, US5). */
export function CollectionDetailPage() {
  const { id } = useParams();
  const collectionId = Number(id);
  const [params, setParams] = useSearchParams();
  const sort: SortKey = params.get('sort') === 'NAME' ? 'NAME' : 'ADDED';
  const page = Math.max(1, Number(params.get('page')) || 1);

  const valid = Number.isInteger(collectionId) && collectionId > 0;
  const { result, reload } = useRemote(
    () => (valid ? collectionsApi.recipes(collectionId, sort, page) : Promise.reject(new Error('bad id'))),
    [collectionId, sort, page],
  );
  const [toast, setToast] = useState<ToastState | null>(null);
  const [pendingRemove, setPendingRemove] = useState<{ item: CollectionRecipeItem; collections: number } | null>(null);
  const [info, setInfo] = useState<CollectionRecipeItem | null>(null);
  const [confirmAll, setConfirmAll] = useState(false);
  const [bulkBusy, setBulkBusy] = useState(false);
  const [bulkError, setBulkError] = useState<string | null>(null);

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), UNDO_MS);
    return () => clearTimeout(timer);
  }, [toast]);

  const data = result.state === 'data' ? result.data : null;
  const isDefault = data?.collection.isDefault ?? false;

  const perform = useCallback(
    async (item: CollectionRecipeItem) => {
      setPendingRemove(null);
      setInfo(null);
      try {
        if (isDefault) {
          const snapshot = await collectionsApi.unsave(item.recipeId);
          setStatus({ recipeId: item.recipeId, saved: false, collectionIds: [] });
          setToast({
            text: strings.save.unsavedToast,
            actionLabel: strings.save.undo,
            onAction: () => {
              setToast(null);
              collectionsApi
                .restore(snapshot)
                .then((s) => {
                  setStatus(s);
                  reload();
                })
                .catch((e: unknown) => setToast({ text: messageFor(e), error: true }));
            },
          });
        } else {
          await collectionsApi.removeRecipe(collectionId, item.recipeId);
          setToast({
            text: strings.detail.removed,
            actionLabel: strings.save.undo,
            onAction: () => {
              setToast(null);
              collectionsApi
                .addRecipe(collectionId, item.recipeId)
                .then(reload)
                .catch((e: unknown) => setToast({ text: messageFor(e), error: true }));
            },
          });
        }
        reload();
      } catch (e) {
        setToast({ text: messageFor(e), error: true });
      }
    },
    [isDefault, collectionId, reload],
  );

  /** From Đã lưu a recipe that is in collections asks first, as the save icon does (FR-006). */
  const requestRemove = useCallback(
    async (item: CollectionRecipeItem) => {
      if (!navigator.onLine) {
        setToast({ text: strings.state.offlineAction, error: true });
        return;
      }
      if (isDefault && item.available) {
        try {
          const [status] = await collectionsApi.status([item.recipeId]);
          if (status && status.collectionIds.length > 0) {
            setPendingRemove({ item, collections: status.collectionIds.length });
            return;
          }
        } catch (e) {
          setToast({ text: messageFor(e), error: true });
          return;
        }
      }
      await perform(item);
    },
    [isDefault, perform],
  );

  async function removeAll() {
    setBulkBusy(true);
    setBulkError(null);
    try {
      const { removed } = await collectionsApi.removeUnavailable(collectionId);
      setConfirmAll(false);
      setToast({ text: strings.unavailable.removedAll(removed) });
      reload();
    } catch (e) {
      setBulkError(messageFor(e));
    } finally {
      setBulkBusy(false);
    }
  }

  const setQuery = (next: { sort?: SortKey; page?: number }) => {
    const copy = new URLSearchParams(params);
    if (next.sort) copy.set('sort', next.sort);
    copy.set('page', String(next.page ?? 1));
    setParams(copy);
  };

  const sortId = useId();
  const infoId = useId();
  if (!valid) return <NotFoundPage />;

  return (
    <div className="sx-stack" style={{ gap: 16 }}>
      <nav className="wx-crumbs" aria-label={strings.detail.back}>
        <Link to="/saved">{strings.detail.back}</Link>
        <span aria-hidden="true">›</span>
        <span aria-current="page">{data?.collection.name ?? ''}</span>
      </nav>

      {result.state === 'loading' && <Loading />}
      {result.state === 'offline' && <OfflineNotice onRetry={reload} />}
      {result.state === 'error' && <ErrorNotice onRetry={reload} />}
      {result.state === 'notFound' && (
        <EmptyState title={strings.detail.notFound} hint="">
          <Link to="/saved" className="wk-btn wk-btn--primary">
            {strings.detail.backToList}
          </Link>
        </EmptyState>
      )}

      {data && (
        <>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
            <div>
              <h1 className="wk-h1">{data.collection.name}</h1>
              <p className="wk-muted">{strings.detail.total(data.totalItems)}</p>
            </div>
            <div className="wk-field" style={{ minWidth: 160 }}>
              <label className="wk-label" htmlFor={sortId}>
                {strings.detail.sortLabel}
              </label>
              <select id={sortId} className="wk-input" value={sort} onChange={(e) => setQuery({ sort: e.target.value as SortKey })}>
                <option value="ADDED">{strings.detail.sortAdded}</option>
                <option value="NAME">{strings.detail.sortName}</option>
              </select>
            </div>
          </div>

          {data.collection.unavailableCount > 0 && (
            <div className="wk-banner" role="status" data-testid="unavailable-bar" style={{ background: 'var(--color-saffron-tint)' }}>
              <div>{strings.unavailable.bar(data.collection.unavailableCount)}</div>
              <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={() => setConfirmAll(true)}>
                {strings.unavailable.removeAll}
              </button>
            </div>
          )}

          {data.items.length === 0 ? (
            <EmptyState title={strings.detail.emptyTitle} hint={strings.detail.emptyHint}>
              <Link to="/" className="wk-btn wk-btn--primary">
                {strings.list.explore}
              </Link>
            </EmptyState>
          ) : (
            <ul
              className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-ds-4"
              style={{ listStyle: 'none', padding: 0, margin: 0 }}
              data-testid="collection-items"
            >
              {data.items.map((item) => (
                <li key={item.recipeId}>
                  {item.available ? (
                    <div style={{ display: 'grid', gap: 8 }}>
                      <RecipeCard recipe={toCard(item)} />
                      <button type="button" className="wk-btn wk-btn--ghost wk-btn--sm" onClick={() => void requestRemove(item)}>
                        {isDefault ? strings.detail.unsave : strings.detail.removeFromCollection}
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      className="wk-card"
                      data-testid="unavailable-item"
                      onClick={() => setInfo(item)}
                      style={{ textAlign: 'left', width: '100%', cursor: 'pointer' }}
                    >
                      <div className="wk-card__body">
                        <h3 className="wk-card__title">{item.title}</h3>
                        <span className="wk-badge">{strings.unavailable.label}</span>
                      </div>
                    </button>
                  )}
                </li>
              ))}
            </ul>
          )}

          {data.totalPages > 1 && (
            <nav aria-label="Phân trang" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 12 }}>
              <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" disabled={page <= 1} onClick={() => setQuery({ page: page - 1 })}>
                {strings.detail.prev}
              </button>
              <span>{strings.detail.page(data.page, data.totalPages)}</span>
              <button
                type="button"
                className="wk-btn wk-btn--secondary wk-btn--sm"
                disabled={page >= data.totalPages}
                onClick={() => setQuery({ page: page + 1 })}
              >
                {strings.detail.next}
              </button>
            </nav>
          )}
        </>
      )}

      {info && (
        <Modal titleId={infoId} title={info.title} onClose={() => setInfo(null)}>
          <p>{strings.unavailable.message}</p>
          <div className="wk-dialog__actions">
            <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setInfo(null)}>
              {strings.save.close}
            </button>
            <button type="button" className="wk-btn wk-btn--danger" onClick={() => void requestRemove(info)}>
              {isDefault ? strings.detail.unsave : strings.detail.removeFromCollection}
            </button>
          </div>
        </Modal>
      )}
      {pendingRemove && (
        <ConfirmDialog
          title={strings.save.confirmTitle}
          body={strings.save.confirmBody(pendingRemove.collections)}
          confirmLabel={strings.save.confirmYes}
          onConfirm={() => void perform(pendingRemove.item)}
          onClose={() => setPendingRemove(null)}
        />
      )}
      {confirmAll && (
        <ConfirmDialog
          title={strings.unavailable.removeAll}
          body={isDefault ? strings.unavailable.removeAllConfirmSaved : strings.unavailable.removeAllConfirmCollection}
          confirmLabel={strings.unavailable.removeAll}
          busy={bulkBusy}
          error={bulkError}
          onConfirm={() => void removeAll()}
          onClose={() => setConfirmAll(false)}
        />
      )}
      {toast && <Toast {...toast} onClose={() => setToast(null)} />}
    </div>
  );
}
