import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { collectionsApi } from '../api/collectionsApi';
import { CollectionNameDialog, DeleteCollectionDialog } from '../components/CollectionDialogs';
import { EmptyState, ErrorNotice, Loading, OfflineNotice } from '../components/PageStates';
import { useRemote } from '../hooks/useRemote';
import { strings } from '../strings.vi';
import type { CollectionSummary } from '../types';

function Previews({ urls }: { urls: string[] }) {
  if (urls.length === 0) return <div className="wk-photo wk-photo--warm" aria-hidden="true" style={{ aspectRatio: '4/3' }} />;
  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2, aspectRatio: '4/3', overflow: 'hidden' }}>
      {urls.slice(0, 4).map((url, i) => (
        <img key={`${url}-${i}`} src={url} alt="" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
      ))}
    </div>
  );
}

/** BM01 "Bộ sưu tập của tôi" (US4-1, US4-2, US3): Đã lưu first, then the collections by most recently updated. */
export function CollectionsPage() {
  const navigate = useNavigate();
  const { result, reload } = useRemote(() => collectionsApi.list(), []);
  const [creating, setCreating] = useState(false);
  const [renaming, setRenaming] = useState<CollectionSummary | null>(null);
  const [deleting, setDeleting] = useState<CollectionSummary | null>(null);

  const data = result.state === 'data' ? result.data : null;
  const nothingSaved = data !== null && data.items.length === 1 && data.items[0].recipeCount === 0;

  return (
    <div className="sx-stack" style={{ gap: 16 }}>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
        <h1 className="wk-h1">{strings.list.title}</h1>
        {data && !nothingSaved && (
          <button type="button" className="wk-btn wk-btn--primary" onClick={() => setCreating(true)}>
            {strings.list.create}
          </button>
        )}
      </div>

      {result.state === 'loading' && <Loading />}
      {result.state === 'offline' && <OfflineNotice onRetry={reload} />}
      {(result.state === 'error' || result.state === 'notFound') && <ErrorNotice onRetry={reload} />}

      {data && (
        <>
          {!nothingSaved && (
            <ul
              className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-ds-4"
              style={{ listStyle: 'none', padding: 0, margin: 0 }}
              data-testid="collection-list"
            >
              {data.items.map((c) => (
                <li key={c.id} className="wk-card" data-testid={c.isDefault ? 'default-collection' : 'collection'}>
                  <Link to={`/saved/${c.id}`} aria-label={c.name} style={{ color: 'inherit', textDecoration: 'none' }}>
                    <Previews urls={c.previewImageUrls} />
                    <div className="wk-card__body">
                      <h2 className="wk-card__title">{c.name}</h2>
                      <div className="wk-meta">
                        <span>{strings.list.recipes(c.recipeCount)}</span>
                        {c.unavailableCount > 0 && <span>{strings.list.unavailable(c.unavailableCount)}</span>}
                      </div>
                    </div>
                  </Link>
                  {!c.isDefault && (
                    <div style={{ display: 'flex', gap: 8, padding: '0 var(--space-4) var(--space-4)' }}>
                      <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={() => setRenaming(c)}>
                        {strings.list.rename}
                      </button>
                      <button type="button" className="wk-btn wk-btn--ghost wk-btn--sm" onClick={() => setDeleting(c)}>
                        {strings.list.remove}
                      </button>
                    </div>
                  )}
                </li>
              ))}
            </ul>
          )}
          {nothingSaved && (
            <EmptyState title={strings.list.emptyTitle} hint={strings.list.emptyHint}>
              <Link to="/" className="wk-btn wk-btn--primary">
                {strings.list.explore}
              </Link>
              <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setCreating(true)}>
                {strings.list.create}
              </button>
            </EmptyState>
          )}
        </>
      )}

      {creating && (
        <CollectionNameDialog
          onClose={() => setCreating(false)}
          onDone={(made) => {
            setCreating(false);
            navigate(`/saved/${made.id}`);
          }}
        />
      )}
      {renaming && (
        <CollectionNameDialog
          collection={renaming}
          onClose={() => setRenaming(null)}
          onDone={() => {
            setRenaming(null);
            reload();
          }}
        />
      )}
      {deleting && (
        <DeleteCollectionDialog
          collection={deleting}
          onClose={() => setDeleting(null)}
          onDone={() => {
            setDeleting(null);
            reload();
          }}
        />
      )}
    </div>
  );
}
