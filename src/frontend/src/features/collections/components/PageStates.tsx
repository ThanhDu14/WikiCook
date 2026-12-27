import type { ReactNode } from 'react';
import { Icon, type IconName } from '@/shared/ui/Icon';
import { strings } from '../strings.vi';

/** Cards still loading, in the shape of the page they stand for. */
export function Loading({ className }: { className: string }) {
  return (
    <div>
      <p role="status" className="sr-only">
        {strings.state.loading}
      </p>
      <div className={className} aria-hidden="true">
        {[0, 1, 2, 3].map((i) => (
          <div key={i} className="sx-stack">
            <div className="wk-skel bm-skel" />
            <div className="wk-skel wx-skel-line wx-skel-line--short" />
          </div>
        ))}
      </div>
    </div>
  );
}

function Art({ icon }: { icon: IconName }) {
  return (
    <div className="wk-state__art">
      <Icon name={icon} size={32} />
    </div>
  );
}

/** No connection (FR-025): the same title as the planner's, with "Thử lại". */
export function OfflineNotice({ onRetry }: { onRetry: () => void }) {
  return (
    <div className="wk-state wk-state--error" role="alert">
      <Art icon="wifiOff" />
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
    <div className="wk-state wk-state--error" role="alert">
      <Art icon="info" />
      <h2 className="wk-h3">{strings.state.errorTitle}</h2>
      <p>{strings.state.errorHint}</p>
      <button type="button" className="wk-btn wk-btn--primary" onClick={onRetry}>
        {strings.state.retry}
      </button>
    </div>
  );
}

export function EmptyState({ title, hint, children }: { title: string; hint?: string; children?: ReactNode }) {
  return (
    <section className="wk-state">
      <Art icon="bookmark" />
      <h2 className="wk-h3">{title}</h2>
      {hint && <p>{hint}</p>}
      <div className="bm-state__actions">{children}</div>
    </section>
  );
}
