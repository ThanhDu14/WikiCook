import React from 'react';
import { COOKING_VI } from '../i18n/vi';
import { CookDialog } from './CookDialog';

export interface ExitSessionDialogProps {
  isOpen: boolean;
  runningCount: number;
  pausedCount: number;
  expiredCount: number;
  onKeepTimers: () => void;
  onDiscardAll: () => void;
  onCancel: () => void;
}

export function ExitSessionDialog({
  isOpen,
  runningCount,
  pausedCount,
  expiredCount,
  onKeepTimers,
  onDiscardAll,
  onCancel,
}: ExitSessionDialogProps): React.ReactElement | null {
  if (!isOpen) return null;

  return (
    <CookDialog title={COOKING_VI.exitDialogTitle} onClose={onCancel}>
      <p>{COOKING_VI.exitDialogMessage(runningCount, pausedCount, expiredCount)}</p>
      <div className="ck-dialog__stack">
        <button type="button" onClick={onKeepTimers} className="wk-btn wk-btn--primary">
          {COOKING_VI.keepTimersButton}
        </button>
        <button type="button" onClick={onDiscardAll} className="wk-btn wk-btn--secondary ck-danger">
          {COOKING_VI.discardAllButton}
        </button>
        <button type="button" onClick={onCancel} className="wk-btn wk-btn--ghost">
          {COOKING_VI.cancel}
        </button>
      </div>
    </CookDialog>
  );
}
