import React from 'react';
import { Icon } from '@/shared/ui/Icon';
import type { KitchenTimer, EpochMs } from '../domain/sessionModel';
import { calculateRemainingSeconds, formatTimerDisplay } from '../domain/timerEngine';
import { COOKING_VI } from '../i18n/vi';

export interface BackgroundTimerWidgetProps {
  visible: boolean;
  timers: KitchenTimer[];
  now?: EpochMs;
  onReturnToCooking: (sessionId: string) => void;
  onDismiss: () => void;
}

export function BackgroundTimerWidget({
  visible,
  timers,
  // The optional clock defaults to the current time on each runtime-driven render.
  // eslint-disable-next-line react-hooks/purity
  now = Date.now(),
  onReturnToCooking,
  onDismiss,
}: BackgroundTimerWidgetProps): React.ReactElement | null {
  if (!visible || !timers || timers.length === 0) return null;

  const runningTimers = timers.filter((t) => t.status === 'RUNNING');
  const expiredTimers = timers.filter((t) => t.status === 'EXPIRED');

  // Find nearest expiring running timer
  let nearestTimer: KitchenTimer | null = null;
  let minRemaining = Infinity;

  for (const t of runningTimers) {
    const rem = calculateRemainingSeconds(t, now);
    if (rem < minRemaining) {
      minRemaining = rem;
      nearestTimer = t;
    }
  }

  const unacknowledgedTimer = expiredTimers.find((timer) => timer.acknowledgedAt === null);
  const primaryTimer = unacknowledgedTimer || nearestTimer || expiredTimers[0] || timers[0];
  const isExpired = primaryTimer.status === 'EXPIRED';
  const remainingSec = calculateRemainingSeconds(primaryTimer, now);

  return (
    <aside aria-label={COOKING_VI.floatingWidgetTitle} className={`ck-float${isExpired ? ' is-overdue' : ''}`}>
      <Icon name={isExpired ? 'warning' : 'clock'} size={24} />
      <div className="ck-float__text">
        <h4 className="sr-only">
          <span>{COOKING_VI.floatingWidgetTitle}</span> <span>({timers.length})</span>
        </h4>
        <p>{primaryTimer.label}</p>
        <strong>{formatTimerDisplay(remainingSec)}</strong>
        {isExpired && <span>Đã hoàn thành!</span>}
      </div>
      <button
        type="button"
        onClick={() => onReturnToCooking(primaryTimer.sessionId)}
        className="wk-btn wk-btn--primary wk-btn--sm"
      >
        {COOKING_VI.returnToCooking}
      </button>
      <button type="button" onClick={onDismiss} aria-label="Ẩn tiện ích" className="wk-icon-btn wk-icon-btn--plain">
        <Icon name="close" />
      </button>
    </aside>
  );
}
