import { useState } from 'react';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';
import { vi } from '../strings.vi';

const MAX_REASON = 300;

interface Props {
  title: string;
  busy: boolean;
  onConfirm: (reason: string) => void;
  onCancel: () => void;
}

/** Asks for the hide reason, 1–300 characters (FR-025). */
export function HideDialog({ title, busy, onConfirm, onCancel }: Props) {
  const [reason, setReason] = useState('');
  const panel = useDialogKeyboard(onCancel);
  const trimmed = reason.trim();
  const valid = trimmed.length > 0 && reason.length <= MAX_REASON;

  return (
    <div className="wx-overlay" role="presentation">
      <div
        ref={panel}
        className="wk-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="nutrition-hide-title"
        tabIndex={-1}
      >
        <h2 id="nutrition-hide-title">{vi.admin.page.hideTitle}</h2>
        <p className="wk-muted">
          <strong>{title}</strong> · {vi.admin.page.hideHint}
        </p>
        <div className="wk-field">
          <label className="wk-label" htmlFor="nutrition-hide-reason">
            {vi.admin.page.hideReason}
          </label>
          <textarea
            id="nutrition-hide-reason"
            className="wk-input"
            rows={3}
            value={reason}
            onChange={(e) => setReason(e.target.value)}
          />
          <span className="wk-small wk-muted">{`${reason.length}/${MAX_REASON}`}</span>
        </div>
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={onCancel}>
            {vi.admin.page.cancel}
          </button>
          <button
            type="button"
            className="wk-btn wk-btn--primary"
            disabled={!valid || busy}
            onClick={() => onConfirm(trimmed)}
          >
            {vi.admin.page.confirmHide}
          </button>
        </div>
      </div>
    </div>
  );
}
