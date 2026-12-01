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
    onCancel={event => { event.preventDefault(); onCancel?.(); }}>
    <h2 className="wk-h3" id={id}>{title}</h2>
    {children}
  </dialog>;
}

export function DraftVersion({ label, title, timestamp }: { label: string; title?: string | null; timestamp?: string }) {
  return <div className="re-notice">
    <h3>{label}</h3>
    <p><strong>{title?.trim() || 'Công thức chưa đặt tên'}</strong></p>
    {timestamp ? <time dateTime={timestamp}>{new Date(timestamp).toLocaleString('vi-VN')}</time> : <span>Chưa ghi nhận thời gian cập nhật</span>}
  </div>;
}
