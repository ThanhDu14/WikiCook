import { useId, useState, type FormEvent } from 'react';
import { collectionsApi } from '../api/collectionsApi';
import { messageFor } from '../lib/problem';
import { strings } from '../strings.vi';
import type { CollectionSummary } from '../types';
import { Modal } from './Modal';

/** BM04: create or rename. A refused name stays in the box with its message (US3-2). */
export function CollectionNameDialog({
  collection,
  onClose,
  onDone,
}: {
  collection?: CollectionSummary;
  onClose: () => void;
  onDone: (saved: CollectionSummary) => void;
}) {
  const id = useId();
  const [name, setName] = useState(collection?.name ?? '');
  const [error, setError] = useState<string | null>(null);
  const [sending, setSending] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (sending) return;
    setSending(true);
    setError(null);
    try {
      const saved = collection ? await collectionsApi.rename(collection.id, name) : await collectionsApi.create(name);
      onDone(saved);
    } catch (e) {
      setError(messageFor(e));
    } finally {
      setSending(false);
    }
  }

  return (
    <Modal titleId={`${id}-t`} title={collection ? strings.form.renameTitle : strings.form.createTitle} onClose={onClose}>
      <form onSubmit={submit} className="grid gap-ds-3">
        <div className={`wk-field ${error ? 'is-error' : ''}`}>
          <label className="wk-label" htmlFor={`${id}-n`}>
            {strings.form.nameLabel}
          </label>
          <input
            id={`${id}-n`}
            className="wk-input"
            value={name}
            maxLength={60}
            aria-invalid={error ? true : undefined}
            aria-describedby={error ? `${id}-e` : undefined}
            onChange={(e) => setName(e.target.value)}
          />
          <span className="wk-small wk-muted" aria-hidden="true">
            {strings.form.counter(name.trim().length)}
          </span>
          {error && (
            <p id={`${id}-e`} role="alert" className="wk-error">
              {error}
            </p>
          )}
        </div>
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={onClose}>
            {strings.form.cancel}
          </button>
          <button type="submit" className="wk-btn wk-btn--primary" disabled={sending || name.trim() === ''}>
            {strings.form.submit}
          </button>
        </div>
      </form>
    </Modal>
  );
}

/** BM04: the confirmation names the collection and how many recipes it holds, and says they stay saved (FR-016). */
export function DeleteCollectionDialog({
  collection,
  onClose,
  onDone,
}: {
  collection: CollectionSummary;
  onClose: () => void;
  onDone: () => void;
}) {
  const id = useId();
  const [error, setError] = useState<string | null>(null);
  const [sending, setSending] = useState(false);

  async function confirm() {
    if (sending) return;
    setSending(true);
    setError(null);
    try {
      await collectionsApi.remove(collection.id);
      onDone();
    } catch (e) {
      setError(messageFor(e));
    } finally {
      setSending(false);
    }
  }

  return (
    <Modal titleId={id} title={strings.remove.title(collection.name)} role="alertdialog" onClose={onClose}>
      <p>{strings.remove.body(collection.recipeCount)}</p>
      {error && (
        <p role="alert" className="wk-error">
          {error}
        </p>
      )}
      <div className="wk-dialog__actions">
        <button type="button" className="wk-btn wk-btn--secondary" onClick={onClose}>
          {strings.form.cancel}
        </button>
        <button type="button" className="wk-btn wk-btn--danger" disabled={sending} onClick={() => void confirm()}>
          {strings.remove.confirm}
        </button>
      </div>
    </Modal>
  );
}

/** A confirmation with one question (used by "Bỏ tất cả món không còn khả dụng"). */
export function ConfirmDialog({
  title,
  body,
  confirmLabel,
  error,
  busy,
  onConfirm,
  onClose,
}: {
  title: string;
  body: string;
  confirmLabel: string;
  error?: string | null;
  busy?: boolean;
  onConfirm: () => void;
  onClose: () => void;
}) {
  const id = useId();
  return (
    <Modal titleId={id} title={title} role="alertdialog" onClose={onClose}>
      <p>{body}</p>
      {error && (
        <p role="alert" className="wk-error">
          {error}
        </p>
      )}
      <div className="wk-dialog__actions">
        <button type="button" className="wk-btn wk-btn--secondary" onClick={onClose}>
          {strings.form.cancel}
        </button>
        <button type="button" className="wk-btn wk-btn--danger" disabled={busy} onClick={onConfirm}>
          {confirmLabel}
        </button>
      </div>
    </Modal>
  );
}
