import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import { collectionsApi } from '../api/collectionsApi';
import { CollectionNameDialog, DeleteCollectionDialog } from '../components/CollectionDialogs';
import { EmptyState, ErrorNotice, Loading, OfflineNotice } from '../components/PageStates';
import { useRemote } from '../hooks/useRemote';
import { strings } from '../strings.vi';
import type { CollectionSummary } from '../types';

/** The first photos of a collection as one 4:3 picture; a photo that fails leaves its place to the background. */
function Previews({ urls }: { urls: string[] }) {
  const [failed, setFailed] = useState<readonly string[]>([]);
  const shown = urls.filter((url) => !failed.includes(url)).slice(0, 4);
  return (
    <div className="bm-previews" data-count={shown.length}>
      {shown.length === 0 && <Icon name="bowl" />}
      {shown.map((url) => (
        <img key={url} src={url} alt="" loading="lazy" onError={() => setFailed((all) => [...all, url])} />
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
    <div className="bm-page">
      <div className="bm-head">
        <h1 className="wk-h1">{strings.list.title}</h1>
        {data && !nothingSaved && (
          <button type="button" className="wk-btn wk-btn--primary bm-create" aria-label={strings.list.create} onClick={() => setCreating(true)}>
            <Icon name="plus" />
            <span>{strings.list.create}</span>
          </button>
        )}
      </div>

      {result.state === 'loading' && <Loading className="bm-list" />}
      {result.state === 'offline' && <OfflineNotice onRetry={reload} />}
      {(result.state === 'error' || result.state === 'notFound') && <ErrorNotice onRetry={reload} />}

      {data && (
        <>
          {!nothingSaved && (
            <ul className="bm-list" data-testid="collection-list">
              {data.items.map((c) => (
                <li key={c.id} className="bm-collection" data-testid={c.isDefault ? 'default-collection' : 'collection'}>
                  <Link to={`/saved/${c.id}`} aria-label={c.name}>
                    <Previews urls={c.previewImageUrls} />
                    <h2>{c.name}</h2>
                  </Link>
                  <div className="bm-collection__foot">
                    <div className="wk-small wk-muted">
                      <p>{strings.list.recipes(c.recipeCount)}</p>
                      {c.unavailableCount > 0 && <p>{strings.list.unavailable(c.unavailableCount)}</p>}
                    </div>
                    {!c.isDefault && (
                      <div className="bm-collection__actions">
                        <button
                          type="button"
                          className="wk-icon-btn wk-icon-btn--plain"
                          aria-label={strings.list.rename}
                          title={strings.list.rename}
                          onClick={() => setRenaming(c)}
                        >
                          <Icon name="pen" />
                        </button>
                        <button
                          type="button"
                          className="wk-icon-btn wk-icon-btn--plain"
                          aria-label={strings.list.remove}
                          title={strings.list.remove}
                          onClick={() => setDeleting(c)}
                        >
                          <Icon name="trash" />
                        </button>
                      </div>
                    )}
                  </div>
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
