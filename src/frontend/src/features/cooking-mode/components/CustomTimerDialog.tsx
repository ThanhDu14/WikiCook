import React, { useState } from 'react';
import { COOKING_VI } from '../i18n/vi';
import { CookDialog } from './CookDialog';

export interface CustomTimerDialogProps {
  isOpen: boolean;
  initialValue?: { label: string; durationSeconds: number } | null;
  notice?: string | null;
  onClose: () => void;
  onStartTimer: (data: { label: string; durationSeconds: number }) => void;
}

export function CustomTimerDialog({
  isOpen,
  initialValue,
  notice,
  onClose,
  onStartTimer,
}: CustomTimerDialogProps): React.ReactElement | null {
  const duration = initialValue?.durationSeconds ?? 0;
  const [label, setLabel] = useState(initialValue?.label ?? '');
  const [hours, setHours] = useState(String(Math.floor(duration / 3600)));
  const [minutes, setMinutes] = useState(String(Math.floor(duration % 3600 / 60)));
  const [seconds, setSeconds] = useState(String(duration % 60));
  const [error, setError] = useState<string | null>(null);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const h = parseInt(hours, 10) || 0;
    const m = parseInt(minutes, 10) || 0;
    const s = parseInt(seconds, 10) || 0;

    const totalSeconds = h * 3600 + m * 60 + s;
    if (totalSeconds <= 0 || totalSeconds > 86400) {
      setError('Vui lòng nhập thời lượng từ 1 giây đến 24 giờ.');
      return;
    }

    setError(null);
    onStartTimer({
      label: label.trim() || 'Hẹn giờ tùy chỉnh',
      durationSeconds: totalSeconds,
    });
    onClose();
  };

  const parts = [
    { name: COOKING_VI.timerHours, value: hours, max: 23, set: setHours },
    { name: COOKING_VI.timerMinutes, value: minutes, max: 59, set: setMinutes },
    { name: COOKING_VI.timerSeconds, value: seconds, max: 59, set: setSeconds },
  ];

  return (
    <CookDialog title={COOKING_VI.customTimerTitle} onClose={onClose} sheet>
      {notice && <p>{notice}</p>}
      <form onSubmit={handleSubmit} className="ck-dialog__form">
        <div className="wk-field">
          <label htmlFor="custom-timer-label" className="wk-label">
            {COOKING_VI.timerLabel}
          </label>
          <input
            id="custom-timer-label"
            type="text"
            value={label}
            onChange={(e) => setLabel(e.target.value)}
            placeholder={COOKING_VI.timerLabelPlaceholder}
            className="wk-input"
          />
        </div>

        <div className="ck-duration">
          {parts.map((part) => (
            <label key={part.name} className="wk-field">
              <span className="wk-label">{part.name}</span>
              <input
                type="number"
                inputMode="numeric"
                min="0"
                max={part.max}
                value={part.value}
                aria-label={part.name}
                onFocus={(e) => e.target.select()}
                onChange={(e) => part.set(e.target.value)}
                className="wk-input"
              />
            </label>
          ))}
        </div>

        {error && (
          <p className="wk-error" role="alert">
            {error}
          </p>
        )}

        <div className="wk-dialog__actions">
          <button type="button" onClick={onClose} className="wk-btn wk-btn--secondary">
            {COOKING_VI.cancel}
          </button>
          <button type="submit" className="wk-btn wk-btn--primary">
            {COOKING_VI.startTimer}
          </button>
        </div>
      </form>
    </CookDialog>
  );
}
