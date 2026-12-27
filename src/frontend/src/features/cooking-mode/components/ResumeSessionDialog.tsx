import React, { useEffect, useRef } from 'react';
import { COOKING_VI } from '../i18n/vi';
import { CookDialog } from './CookDialog';

export interface ResumeSessionDialogProps {
  isOpen: boolean;
  stepNumber: number;
  onResume: () => void;
  onStartOver: () => void;
}

export function ResumeSessionDialog({
  isOpen,
  stepNumber,
  onResume,
  onStartOver,
}: ResumeSessionDialogProps): React.ReactElement | null {
  const resumeBtnRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (!isOpen) return;
    resumeBtnRef.current?.focus();
  }, [isOpen]);

  if (!isOpen) return null;

  return (
    <CookDialog title={COOKING_VI.resumeModalTitle(stepNumber)}>
      <p>{COOKING_VI.resumeModalMessage(stepNumber)}</p>
      <div className="wk-dialog__actions">
        <button type="button" onClick={onStartOver} className="wk-btn wk-btn--secondary">
          {COOKING_VI.startOverButton}
        </button>
        <button ref={resumeBtnRef} type="button" onClick={onResume} className="wk-btn wk-btn--primary">
          {COOKING_VI.resumeButton}
        </button>
      </div>
    </CookDialog>
  );
}
