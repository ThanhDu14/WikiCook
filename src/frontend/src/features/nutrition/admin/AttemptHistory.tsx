import { useEffect, useState } from 'react';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';
import { nutritionApi } from '../api/nutritionApi';
import { vi } from '../strings.vi';
import type { Attempt } from '../types';
import { formatDateTime } from './format';

interface Props {
  recipeId: number;
  title: string;
  onClose: () => void;
}

/** The attempts of one recipe over 30 days, newest first (NFR-009). */
export function AttemptHistory({ recipeId, title, onClose }: Props) {
  const [attempts, setAttempts] = useState<Attempt[] | null>(null);
  const [error, setError] = useState(false);
  const panel = useDialogKeyboard(onClose);

  useEffect(() => {
    let active = true;
    nutritionApi
      .listAttempts(recipeId)
      .then((rows) => active && setAttempts(rows))
      .catch(() => active && setError(true));
    return () => {
      active = false;
    };
  }, [recipeId]);

  return (
    <div className="wx-overlay" role="presentation">
      <div
        ref={panel}
        className="wk-dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="nutrition-history-title"
        tabIndex={-1}
      >
        <h2 id="nutrition-history-title">{vi.admin.page.historyTitle(title)}</h2>
        {error ? (
          <p role="alert">{vi.admin.page.loadError}</p>
        ) : attempts === null ? (
          <p role="status" className="wk-muted">
            {vi.admin.page.loading}
          </p>
        ) : attempts.length === 0 ? (
          <p className="wk-muted">{vi.admin.page.historyEmpty}</p>
        ) : (
          <ul className="sx-stack" style={{ listStyle: 'none', padding: 0 }}>
            {attempts.map((a, i) => (
              <li key={`${a.createdAt}-${i}`}>
                <div>
                  <strong>{vi.admin.outcome[a.outcome]}</strong> · <span>{vi.admin.trigger[a.trigger]}</span>
                </div>
                <div className="wk-small wk-muted">
                  {formatDateTime(a.createdAt)} · <span>{a.actorName ?? vi.admin.page.system}</span>
                  {a.reason ? (
                    <>
                      {' · '}
                      <span>{vi.admin.reason[a.reason]}</span>
                    </>
                  ) : null}
                </div>
              </li>
            ))}
          </ul>
        )}
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={onClose}>
            {vi.admin.page.close}
          </button>
        </div>
      </div>
    </div>
  );
}
