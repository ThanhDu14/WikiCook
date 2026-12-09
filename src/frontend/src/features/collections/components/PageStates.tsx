import type { ReactNode } from 'react';
import { strings } from '../strings.vi';

export function Loading() {
  return (
    <p role="status" className="wk-muted" style={{ padding: 'var(--space-6) 0', textAlign: 'center' }}>
      {strings.state.loading}
    </p>
  );
}

/** No connection (FR-025): the same title as the planner's, with "Thử lại". */
export function OfflineNotice({ onRetry }: { onRetry: () => void }) {
  return (
    <div className="wk-state" role="alert" style={{ marginBlock: 24 }}>
      <h2 className="wk-h3">{strings.state.offlineTitle}</h2>
      <p>{strings.state.offlineHint}</p>
      <button type="button" className="wk-btn wk-btn--primary" onClick={onRetry}>
        {strings.state.retry}
      </button>
    </div>
  );
}

export function ErrorNotice({ onRetry }: { onRetry: () => void }) {
  return (
    <div className="wk-state wk-state--error" role="alert" style={{ marginBlock: 24 }}>
      <h2 className="wk-h3">{strings.state.errorTitle}</h2>
      <p>{strings.state.errorHint}</p>
      <button type="button" className="wk-btn wk-btn--primary" onClick={onRetry}>
        {strings.state.retry}
      </button>
    </div>
  );
}

export function EmptyState({ title, hint, children }: { title: string; hint: string; children?: ReactNode }) {
  return (
    <section className="wk-state" style={{ marginBlock: 24 }}>
      <h2 className="wk-h3">{title}</h2>
      <p>{hint}</p>
      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', justifyContent: 'center' }}>{children}</div>
    </section>
  );
}
