import { useEffect, type ReactNode } from 'react';
import { createPortal } from 'react-dom';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';

function isNarrow() {
  return typeof window.matchMedia === 'function' && window.matchMedia('(max-width: 599px)').matches;
}

/**
 * Dialog on a wide screen, bottom sheet under 600 px (NFR-004). Escape closes it, the first control gets the focus and
 * the focus stays inside and goes back to what had it (NFR-006).
 */
export function Modal({
  titleId,
  title,
  onClose,
  children,
  role = 'dialog',
}: {
  titleId: string;
  title: string;
  onClose: () => void;
  children: ReactNode;
  role?: 'dialog' | 'alertdialog';
}) {
  const ref = useDialogKeyboard(onClose);

  // after the hook above has noted what had the focus
  useEffect(() => {
    ref.current?.querySelector<HTMLElement>('input, button')?.focus();
  }, [ref]);

  const sheet = isNarrow();
  return createPortal(
    <div
      className={`wk-scrim bm-scrim${sheet ? ' wk-scrim--sheet' : ''}`}
      role="presentation"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose();
      }}
    >
      <div
        ref={ref}
        className={`bm-dialog ${sheet ? 'wk-sheet' : 'wk-dialog'}`}
        tabIndex={-1}
        role={role}
        aria-modal="true"
        aria-labelledby={titleId}
        data-testid={sheet ? 'bottom-sheet' : 'dialog'}
      >
        {sheet && <div className="wk-sheet__handle" aria-hidden="true" />}
        <h2 className="wk-h3" id={titleId}>
          {title}
        </h2>
        {children}
      </div>
    </div>,
    document.body,
  );
}
