import { useEffect, useState } from 'react';
import { strings } from '../strings.vi';
import type { RejectionReasonCategory } from '../types';

const REJECTION_CATEGORIES: RejectionReasonCategory[] = [
  'LOW_QUALITY',
  'INAPPROPRIATE',
  'COPYRIGHT',
  'DUPLICATE',
  'OTHER',
];

export type DialogMode = 'REJECT' | 'BULK_REJECT' | 'REVISION';

export interface RejectOrRevisionPayload {
  reasonCategory: RejectionReasonCategory;
  notes: string;
}

interface RejectOrRevisionDialogProps {
  mode: DialogMode;
  bulkCount?: number;
  busy?: boolean;
  onCancel: () => void;
  onSubmit: (payload: RejectOrRevisionPayload) => void;
}

export function RejectOrRevisionDialog({
  mode,
  bulkCount = 0,
  busy = false,
  onCancel,
  onSubmit,
}: RejectOrRevisionDialogProps) {
  const [reasonCategory, setReasonCategory] = useState<RejectionReasonCategory>('LOW_QUALITY');
  const [notes, setNotes] = useState('');
  const [validationError, setValidationError] = useState<string | null>(null);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape' && !busy) {
        onCancel();
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [busy, onCancel]);

  const isRevision = mode === 'REVISION';
  const maxLen = isRevision ? 1000 : 950;
  const title =
    mode === 'BULK_REJECT'
      ? strings.moderation.dialog.bulkRejectTitle(bulkCount)
      : isRevision
        ? strings.moderation.dialog.revisionTitle
        : strings.moderation.dialog.rejectTitle;

  const hint =
    mode === 'BULK_REJECT'
      ? strings.moderation.dialog.bulkRejectHint
      : isRevision
        ? strings.moderation.dialog.revisionHint
        : strings.moderation.dialog.rejectHint;

  const handleConfirm = () => {
    const trimmed = notes.trim();
    if (isRevision && trimmed.length < 10) {
      setValidationError(strings.moderation.dialog.revisionMinError);
      return;
    }
    setValidationError(null);
    onSubmit({ reasonCategory, notes: trimmed });
  };

  return (
    <div className="wx-overlay" role="presentation">
      <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="mod-dialog-title">
        <h2 className="wk-h3" id="mod-dialog-title">
          {title}
        </h2>
        <p className="wk-muted">{hint}</p>

        {!isRevision ? (
          <div className="wk-field">
            <label className="wk-label" htmlFor="reject-reason-select">
              {strings.moderation.dialog.reasonLabel}
            </label>
            <select
              id="reject-reason-select"
              className="wk-select"
              value={reasonCategory}
              disabled={busy}
              onChange={(e) => setReasonCategory(e.target.value as RejectionReasonCategory)}
            >
              {REJECTION_CATEGORIES.map((code) => (
                <option key={code} value={code}>
                  {strings.moderation.rejectionCategories[code]}
                </option>
              ))}
            </select>
          </div>
        ) : null}

        <div className={validationError ? 'wk-field is-error' : 'wk-field'}>
          <label className="wk-label" htmlFor="mod-dialog-notes">
            {isRevision ? strings.moderation.dialog.revisionNotesLabel : strings.moderation.dialog.notesLabel}
          </label>
          <textarea
            id="mod-dialog-notes"
            className="wk-textarea"
            maxLength={maxLen}
            disabled={busy}
            placeholder={
              isRevision ? strings.moderation.dialog.revisionPlaceholder : strings.moderation.dialog.notesPlaceholder
            }
            value={notes}
            onChange={(e) => {
              setNotes(e.target.value);
              if (validationError && e.target.value.trim().length >= 10) {
                setValidationError(null);
              }
            }}
          />
          {validationError ? <p className="wk-error">{validationError}</p> : null}
          <p className="wk-helper">
            <span />
            <span>
              {notes.length}/{maxLen}
            </span>
          </p>
        </div>

        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" disabled={busy} onClick={onCancel}>
            {strings.common.cancel}
          </button>
          <button
            type="button"
            className={isRevision ? 'wk-btn wk-btn--primary' : 'wk-btn wk-btn--danger'}
            disabled={busy}
            onClick={handleConfirm}
          >
            {isRevision ? strings.moderation.dialog.confirmRevision : strings.moderation.dialog.confirmReject}
          </button>
        </div>
      </div>
    </div>
  );
}
