import React, { useId } from 'react';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';

export interface CookDialogProps {
  title: string;
  /** Without it the dialog can only be left through its own buttons. */
  onClose?: () => void;
  /** Rises from the bottom edge on a phone. */
  sheet?: boolean;
  children: React.ReactNode;
}

/** Dialog of cooking mode. It stays inside the cooking view, so it keeps the theme and shows in fullscreen. */
export function CookDialog({ title, onClose, sheet = false, children }: CookDialogProps): React.ReactElement {
  const titleId = useId();
  const ref = useDialogKeyboard(() => onClose?.());
  return (
    <div
      ref={ref}
      role="dialog"
      aria-modal="true"
      aria-labelledby={titleId}
      tabIndex={-1}
      className={`wk-scrim ck-scrim${sheet ? ' ck-scrim--sheet' : ''}`}
    >
      {onClose && <div className="ck-scrim__close" aria-hidden="true" onClick={onClose} />}
      <div className="wk-dialog ck-dialog">
        <h2 id={titleId} className="wk-h3">
          {title}
        </h2>
        {children}
      </div>
    </div>
  );
}
