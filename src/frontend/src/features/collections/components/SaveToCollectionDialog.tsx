import { useEffect, useId, useState, type FormEvent } from 'react';
import { collectionsApi } from '../api/collectionsApi';
import { messageFor } from '../lib/problem';
import { strings } from '../strings.vi';
import type { CollectionSummary, SavedStatus } from '../types';
import { Modal } from './Modal';

/**
 * BM03 "Lưu vào bộ sưu tập" (US2): the user's collections with a checkbox each, a full collection cannot be ticked, a new
 * collection can be made inline and is ticked. "Xong" sends the whole choice in one request (FR-013); on a failure the
 * dialog stays open with the choices kept (US2-9).
 */
export function SaveToCollectionDialog({
  recipeId,
  onClose,
  onApplied,
}: {
  recipeId: number;
  onClose: () => void;
  onApplied: (status: SavedStatus, count: number) => void;
}) {
  const titleId = useId();
  const [items, setItems] = useState<CollectionSummary[] | null>(null);
  const [ticked, setTicked] = useState<Set<number>>(new Set());
  const [loadError, setLoadError] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [sending, setSending] = useState(false);
  const [newName, setNewName] = useState('');
  const [creating, setCreating] = useState(false);
  const [nameError, setNameError] = useState<string | null>(null);

  const [attempt, setAttempt] = useState(0);

  const retryLoad = () => {
    setItems(null);
    setLoadError(null);
    setAttempt((n) => n + 1);
  };

  useEffect(() => {
    let live = true;
    collectionsApi
      .list(recipeId)
      .then((list) => {
        if (!live) return;
        const own = list.items.filter((c) => !c.isDefault);
        setItems(own);
        setTicked(new Set(own.filter((c) => c.containsRecipe).map((c) => c.id)));
      })
      .catch((e: unknown) => live && setLoadError(messageFor(e)));
    return () => {
      live = false;
    };
  }, [recipeId, attempt]);

  const toggle = (id: number) =>
    setTicked((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });

  async function create(event: FormEvent) {
    event.preventDefault();
    if (creating) return;
    setCreating(true);
    setNameError(null);
    try {
      const made = await collectionsApi.create(newName);
      setItems((prev) => [{ ...made, containsRecipe: false }, ...(prev ?? [])]);
      setTicked((prev) => new Set(prev).add(made.id));
      setNewName('');
    } catch (e) {
      setNameError(messageFor(e));
    } finally {
      setCreating(false);
    }
  }

  async function confirm() {
    if (sending) return;
    setSending(true);
    setError(null);
    try {
      const status = await collectionsApi.setCollections(recipeId, [...ticked]);
      onApplied(status, status.collectionIds.length);
    } catch (e) {
      setError(messageFor(e));
    } finally {
      setSending(false);
    }
  }

  return (
    <Modal titleId={titleId} title={strings.dialog.title} onClose={onClose}>
      {loadError ? (
        <div role="alert" className="grid gap-ds-3">
          <p>{strings.dialog.loadFailed} {loadError}</p>
          <button type="button" className="wk-btn wk-btn--secondary" onClick={retryLoad}>
            {strings.dialog.retry}
          </button>
        </div>
      ) : items === null ? (
        <p role="status">{strings.dialog.loading}</p>
      ) : (
        <>
          {items.length === 0 ? (
            <p>{strings.dialog.empty}</p>
          ) : (
            <ul className="grid gap-ds-1" style={{ maxHeight: '40vh', overflowY: 'auto', listStyle: 'none', padding: 0, margin: 0 }}>
              {items.map((c) => {
                const blocked = c.full && !ticked.has(c.id) && !c.containsRecipe;
                return (
                  <li key={c.id}>
                    <label className="wk-check" title={c.name}>
                      <input type="checkbox" checked={ticked.has(c.id)} disabled={blocked} onChange={() => toggle(c.id)} />
                      <span style={{ flex: 1, minWidth: 0, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                        {c.name}
                      </span>
                      {blocked && <span className="wk-muted">{strings.dialog.full}</span>}
                    </label>
                  </li>
                );
              })}
            </ul>
          )}
          <form onSubmit={create} className="grid gap-ds-2">
            <label className="wk-label" htmlFor={`${titleId}-new`}>
              {strings.dialog.createNew}
            </label>
            <div style={{ display: 'flex', gap: 8 }}>
              <input
                id={`${titleId}-new`}
                className="wk-input"
                value={newName}
                maxLength={60}
                placeholder={strings.dialog.newName}
                aria-invalid={nameError ? true : undefined}
                onChange={(e) => setNewName(e.target.value)}
              />
              <button type="submit" className="wk-btn wk-btn--secondary" disabled={creating || newName.trim() === ''}>
                {strings.dialog.create}
              </button>
            </div>
            {nameError && (
              <p role="alert" className="wk-error">
                {nameError}
              </p>
            )}
          </form>
          {error && (
            <p role="alert" className="wk-error">
              {error}
            </p>
          )}
          <div className="wk-dialog__actions">
            <button type="button" className="wk-btn wk-btn--secondary" onClick={onClose}>
              {strings.save.cancel}
            </button>
            <button type="button" className="wk-btn wk-btn--primary" disabled={sending} onClick={() => void confirm()}>
              {error ? strings.dialog.retry : strings.dialog.confirm}
            </button>
          </div>
        </>
      )}
    </Modal>
  );
}
