import { createPortal } from 'react-dom';
import { strings } from '../strings.vi';

/** The short notice at the bottom (`wk-snackbar`) with an optional action such as Undo. */
export function Toast({
  text,
  actionLabel,
  onAction,
  error,
  onClose,
}: {
  text: string;
  actionLabel?: string;
  onAction?: () => void;
  error?: boolean;
  onClose: () => void;
}) {
  return createPortal(
    <div role="status" aria-live="polite" className="fixed inset-x-0 bottom-ds-5 z-[70] flex justify-center px-ds-4">
      <div className="wk-snackbar" data-error={error ? 'true' : undefined}>
        <span>{text}</span>
        {actionLabel && onAction && (
          <button type="button" onClick={onAction}>
            {actionLabel}
          </button>
        )}
        <button type="button" onClick={onClose}>
          {strings.save.close}
        </button>
      </div>
    </div>,
    document.body,
  );
}
