import { useEffect, useRef, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { requestReauthEmailLink } from '@/features/auth/api/authApi';
import { problemCode, retryMinutes } from '@/features/auth/lib/problem';
import { strings } from '../strings.vi';

const t = strings.emailReauth;
/** Seconds the button waits after a send, before the user may ask again. */
const WAIT_SECONDS = 60;

/**
 * "Gửi link xác nhận" for an account that has no password (spec 011 US3-6, US4-1, FR-029, FR-031; spec 010 FR-022b): the server mails
 * a one-time link to the e-mail of the account. The answer is the same neutral message whatever the address, and the link may be
 * opened in another browser, so the page cannot tell when it was opened: the user comes back and submits, and the server says
 * {@code REAUTH_REQUIRED} if not ({@code problem} then explains).
 */
export function EmailReauthStep({
  note,
  label,
  problem,
}: {
  note: string;
  label: string;
  /** Why the user is here again: not confirmed, or the five minutes have run out. */
  problem?: string | null;
}) {
  const [sent, setSent] = useState(false);
  const [wait, setWait] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const inFlight = useRef(false);

  useEffect(() => {
    if (wait <= 0) return;
    const timer = window.setTimeout(() => setWait((seconds) => seconds - 1), 1000);
    return () => window.clearTimeout(timer);
  }, [wait]);

  async function send() {
    if (inFlight.current) return;
    inFlight.current = true;
    setBusy(true);
    setError(null);
    try {
      await requestReauthEmailLink();
      setSent(true);
      setWait(WAIT_SECONDS);
    } catch (failure) {
      const code = problemCode(failure);
      if (code === 'EMAIL_RATE_LIMITED') setError(t.limited(retryMinutes(failure)));
      else if (code === 'REAUTH_PASSWORD_REQUIRED') setError(t.passwordAccount);
      else setError(t.failed);
    } finally {
      inFlight.current = false;
      setBusy(false);
    }
  }

  return (
    <div className="sx-stack" style={{ gap: 12 }}>
      {problem ? <Banner tone="warning" icon="warning" alert title={problem} /> : null}
      {error ? <Banner tone="danger" alert title={error} /> : null}
      <p className="wk-muted">{note}</p>
      {sent ? (
        <p role="status" className="wk-muted">
          {t.sent}
        </p>
      ) : null}
      <div className="sx-row">
        <button type="button" className="wk-btn wk-btn--secondary" onClick={send} disabled={busy || wait > 0}>
          {wait > 0 ? t.resendIn(wait) : label}
        </button>
      </div>
    </div>
  );
}
