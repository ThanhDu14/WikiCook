import { editorText } from './strings.vi';
import { useEffect, useId, useRef, type ReactNode } from 'react';

export function WizardDialog({ title, children, onCancel }: {
  title: string; children: ReactNode; onCancel?: () => void;
}) {
  const id = useId();
  const dialog = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    const element = dialog.current;
    const trigger = document.activeElement;
    element?.showModal();
    return () => {
      element?.close();
      if (trigger instanceof HTMLElement && trigger.isConnected) trigger.focus();
    };
  }, []);

  return <dialog ref={dialog} className="wk-dialog re-dialog" aria-labelledby={id}
    onCancel={event => { event.preventDefault(); onCancel?.(); }}
    onKeyDown={event => {
      if (event.key !== 'Tab') return;
      const controls = [...event.currentTarget.querySelectorAll<HTMLElement>(
        'button:not(:disabled), a[href], input:not(:disabled), select:not(:disabled), textarea:not(:disabled), [tabindex="0"]',
      )];
      const first = controls[0];
      const last = controls.at(-1);
      if (!first || !last) return;
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first.focus();
      }
    }}>
    <h2 className="wk-h3" id={id}>{title}</h2>
    {children}
  </dialog>;
}

export function DraftVersion({ label, title, timestamp }: { label: string; title?: string | null; timestamp?: string }) {
  return <div className="wk-banner wk-banner--info">
    <h3>{label}</h3>
    <p><strong>{title?.trim() || editorText.untitled}</strong></p>
    {timestamp ? <time dateTime={timestamp}>{new Date(timestamp).toLocaleString('vi-VN')}</time> : <span>{editorText.unknownTime}</span>}
  </div>;
}
