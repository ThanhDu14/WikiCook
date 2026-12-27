import React from 'react';
import { Icon } from '@/shared/ui/Icon';
import type { KitchenTimer, EpochMs } from '../domain/sessionModel';
import { calculateRemainingSeconds, formatTimerDisplay } from '../domain/timerEngine';
import { COOKING_VI } from '../i18n/vi';

export interface TimerDrawerProps {
  timers: KitchenTimer[];
  now?: EpochMs;
  onPauseTimer: (timerId: string) => void;
  onResumeTimer: (timerId: string) => void;
  onExtendTimer: (timerId: string, seconds: number) => void;
  onAcknowledgeTimer: (timerId: string) => void;
  onDeleteTimer: (timerId: string) => void;
}

export function TimerDrawer({
  timers,
  // The optional clock defaults to the current time on each runtime-driven render.
  // eslint-disable-next-line react-hooks/purity
  now = Date.now(),
  onPauseTimer,
  onResumeTimer,
  onExtendTimer,
  onAcknowledgeTimer,
  onDeleteTimer,
}: TimerDrawerProps): React.ReactElement | null {
  if (timers.length === 0) return null;

  return (
    <section className="ck-timers" aria-label={COOKING_VI.timerList(timers.length)}>
      {timers.map((timer) => {
        const isRunning = timer.status === 'RUNNING';
        const isPaused = timer.status === 'PAUSED';
        const isOverdue = timer.status === 'EXPIRED' && timer.acknowledgedAt === null;
        const isDone = timer.status === 'EXPIRED' && timer.acknowledgedAt !== null;
        const overdueSeconds =
          timer.status === 'EXPIRED' ? Math.max(0, Math.floor((now - timer.expiredAt) / 1000)) : 0;

        return (
          <div
            key={timer.timerId}
            className={`wk-timer ck-timer${isRunning ? ' wk-timer--running' : ''}${isOverdue ? ' wk-timer--overdue' : ''}`}
          >
            <div className="wk-timer__top">
              <span className="ck-timer__label">{timer.label}</span>
              {isPaused && <span className="wk-timer__state">{COOKING_VI.timerPaused}</span>}
              {isDone && (
                <span className="wk-timer__state">
                  <Icon name="check" />
                  {COOKING_VI.timerCompleted}
                </span>
              )}
            </div>
            <div className="ck-timer__row">
              {isOverdue ? (
                <strong className="ck-timer__overdue">
                  {COOKING_VI.overdueMinutes(Math.floor(overdueSeconds / 60))} ({formatTimerDisplay(overdueSeconds)})
                </strong>
              ) : (
                <span className="wk-timer__time">{formatTimerDisplay(calculateRemainingSeconds(timer, now))}</span>
              )}
              <div className="ck-timer__actions">
                {/* Extension chips only for RUNNING per A04 */}
                {isRunning && (
                  <>
                    <button type="button" onClick={() => onExtendTimer(timer.timerId, 60)} className="wk-chip">
                      {COOKING_VI.extend1Min}
                    </button>
                    <button type="button" onClick={() => onExtendTimer(timer.timerId, 300)} className="wk-chip">
                      {COOKING_VI.extend5Min}
                    </button>
                    <button
                      type="button"
                      onClick={() => onPauseTimer(timer.timerId)}
                      aria-label={COOKING_VI.pauseTimer}
                      className="wk-icon-btn wk-icon-btn--plain"
                    >
                      <Icon name="pause" size={24} />
                    </button>
                  </>
                )}
                {isPaused && (
                  <button
                    type="button"
                    onClick={() => onResumeTimer(timer.timerId)}
                    aria-label={COOKING_VI.resumeTimer}
                    className="wk-icon-btn wk-icon-btn--plain"
                  >
                    <Icon name="play" size={24} />
                  </button>
                )}
                {isOverdue && (
                  <button type="button" onClick={() => onAcknowledgeTimer(timer.timerId)} className="wk-chip">
                    <Icon name="check" />
                    <span>{COOKING_VI.timerCompleted}</span>
                  </button>
                )}
                <button
                  type="button"
                  onClick={() => onDeleteTimer(timer.timerId)}
                  aria-label={COOKING_VI.deleteTimer}
                  className="wk-icon-btn wk-icon-btn--plain"
                >
                  <Icon name="trash" size={24} />
                </button>
              </div>
            </div>
          </div>
        );
      })}
    </section>
  );
}
