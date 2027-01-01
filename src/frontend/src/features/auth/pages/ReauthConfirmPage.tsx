import { useContext, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import * as authApi from '../api/authApi';
import { AuthContext } from '../authContext';
import { AuthShell } from '../components/AuthShell';
import { problemCode } from '../lib/problem';
import { hasRole } from '../lib/roles';
import { strings } from '../strings.vi';

type Phase = 'ready' | 'confirming' | 'done' | 'invalid' | 'missing' | 'failed';

const t = strings.reauthConfirm;

/** Reading is pure, so a render that runs twice (StrictMode) sees the same fragment; the address is cleaned in an effect. */
function tokenFromFragment(): string | null {
  const hash = window.location.hash.replace(/^#/, '');
  return hash ? new URLSearchParams(hash).get('token') : null;
}

/**
 * The page of the e-mailed link that re-authenticates a Google-only account (spec 010 FR-022b, research R7; acceptance E-9, E-11).
 * Public, because the link may be opened in another browser than the one that asked. The token leaves the address bar at once,
 * and nothing is sent until the user presses "Xác nhận", so a mail scanner that only opens the page does not use the link up.
 */
export function ReauthConfirmPage() {
  const auth = useContext(AuthContext);
  const isAdministrator = hasRole(auth?.account ?? null, 'ADMINISTRATOR');
  const backTo = isAdministrator ? '/admin' : '/profile';
  const backLabel = isAdministrator ? t.toAdmin : t.toAccount;
  const [token] = useState(tokenFromFragment);
  const [phase, setPhase] = useState<Phase>(token ? 'ready' : 'missing');
  const inFlight = useRef(false);

  useEffect(() => {
    if (window.location.hash) window.history.replaceState(window.history.state, '', window.location.pathname + window.location.search);
  }, []);

  async function confirm() {
    if (!token || inFlight.current) return;
    inFlight.current = true;
    setPhase('confirming');
    try {
      await authApi.confirmReauthEmailLink(token);
      setPhase('done');
    } catch (error) {
      setPhase(problemCode(error) === 'TOKEN_INVALID' ? 'invalid' : 'failed');
    } finally {
      inFlight.current = false;
    }
  }

  return (
    <AuthShell>
      {phase === 'ready' || phase === 'confirming' || phase === 'failed' ? (
        <div className="sx-stack" style={{ gap: 16 }}>
          <h2 className="wk-h3">{t.title}</h2>
          <p className="wk-muted">{t.body}</p>
          {phase === 'failed' ? (
            <p role="alert" className="wk-error">
              {t.failed}
            </p>
          ) : null}
          <button type="button" className="wk-btn wk-btn--primary" onClick={confirm} disabled={phase === 'confirming'}>
            {phase === 'confirming' ? t.confirming : t.confirm}
          </button>
        </div>
      ) : null}
      {phase === 'done' ? (
        <div className="wk-state">
          <div className="wk-state__art" style={{ background: 'var(--color-success-tint)', color: 'var(--color-success)' }}>
            <Icon name="checkCircle" size={32} />
          </div>
          <h2 className="wk-h3">{t.doneTitle}</h2>
          <p className="wk-muted">{t.doneBody}</p>
          <Link className="wk-btn wk-btn--primary" to={backTo}>
            {backLabel}
          </Link>
        </div>
      ) : null}
      {phase === 'invalid' || phase === 'missing' ? (
        <div className="wk-state wk-state--error">
          <div className="wk-state__art">
            <Icon name="warning" size={32} />
          </div>
          <h2 className="wk-h3">{phase === 'invalid' ? t.invalidTitle : t.missingTitle}</h2>
          <p className="wk-muted">{phase === 'invalid' ? t.invalidBody : t.missingBody}</p>
          <Link className="wk-btn wk-btn--primary" to={backTo}>
            {backLabel}
          </Link>
        </div>
      ) : null}
    </AuthShell>
  );
}
