import { useEffect, useRef, type ReactNode } from 'react';
import { createPortal } from 'react-dom';

function isNarrow() {
  return typeof window.matchMedia === 'function' && window.matchMedia('(max-width: 599px)').matches;
}

/**
 * Dialog on a wide screen, bottom sheet under 600 px (NFR-004). Escape closes it, the first control gets the focus and
 * the focus goes back to what had it (NFR-006).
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
  const ref = useRef<HTMLDivElement>(null);
  const closeRef = useRef(onClose);
  useEffect(() => {
    closeRef.current = onClose;
  });

  useEffect(() => {
    const previous = document.activeElement as HTMLElement | null;
    const first = ref.current?.querySelector<HTMLElement>('input, button, [tabindex]');
    first?.focus();
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') closeRef.current();
    };
    document.addEventListener('keydown', onKey);
    return () => {
      document.removeEventListener('keydown', onKey);
      previous?.focus?.();
    };
  }, []);

  const sheet = isNarrow();
  return createPortal(
    <div
      className="wk-scrim"
      role="presentation"
      style={{ position: 'fixed', zIndex: 60, alignItems: sheet ? 'flex-end' : undefined }}
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose();
      }}
    >
      <div
        ref={ref}
        className={sheet ? 'wk-sheet' : 'wk-dialog'}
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
