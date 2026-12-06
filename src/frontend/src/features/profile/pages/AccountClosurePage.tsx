import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { AuthShell } from '@/features/auth/components/AuthShell';
import { Banner } from '@/shared/ui/Banner';
import { isNetworkError, problemCode } from '@/features/auth/lib/problem';
import { closeAccount } from '../api/accountApi';
import { ConfirmDeletionForm, CONFIRMATION_WORD } from '../components/ConfirmDeletionForm';
import { leaveTo } from '../lib/leave';
import { announceAccountGone } from '../lib/signedOut';
import { strings } from '../strings.vi';

const t = strings.closure;

/**
 * The token of the link {@code /account-closure#token=…} that spec 010 gave a banned user after the right password. Reading it is
 * pure, so a render that runs twice (React StrictMode in the dev server) sees the same fragment; removing it from the address is
 * a separate effect, so it does not stay in the history or a {@code Referer} (R6, R16).
 */
function tokenFromFragment(): string | null {
  const hash = window.location.hash.replace(/^#/, '');
  return hash ? new URLSearchParams(hash).get('token') : null;
}

/**
 * Closing a banned account (spec 011 US4-11, FR-037b, W-PF07 for a user without a session). There is no password and no Google here:
 * the single-use closure token opens exactly this action. Any failure says nothing was deleted; an expired or used token or a ban
 * that was lifted meanwhile sends the user to sign in again.
 */
export function AccountClosurePage() {
  const [token] = useState(tokenFromFragment);
  const [problem, setProblem] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const inFlight = useRef(false);

  useEffect(() => {
    if (window.location.hash) window.history.replaceState(window.history.state, '', window.location.pathname + window.location.search);
  }, []);

  async function submit() {
    if (!token || inFlight.current) return;
    inFlight.current = true;
    setBusy(true);
    setProblem(null);
    try {
      await closeAccount(token, CONFIRMATION_WORD);
      announceAccountGone();
      leaveTo('/goodbye');
    } catch (error) {
      const code = problemCode(error);
      if (code === 'TOKEN_INVALID') setProblem(t.tokenInvalid);
      else if (code === 'ACCOUNT_STATE_CHANGED') setProblem(t.stateChanged);
      else if (isNetworkError(error)) setProblem(strings.deleteAccount.network);
      else setProblem(strings.deleteAccount.failed);
    } finally {
      inFlight.current = false;
      setBusy(false);
    }
  }

  return (
    <AuthShell>
      <div className="sx-stack" style={{ gap: 8 }}>
        <h1>{t.title}</h1>
        <p className="wk-muted">{t.intro}</p>
      </div>
      {token ? (
        <ConfirmDeletionForm withPassword={false} submitLabel={t.submit} submittingLabel={t.submitting} busy={busy} onSubmit={submit}>
          {problem ? <Banner tone="danger" alert title={problem} /> : null}
        </ConfirmDeletionForm>
      ) : (
        <>
          <Banner tone="warning" icon="warning" alert title={t.noToken} />
          <Link className="wk-btn wk-btn--primary" to="/login">
            {t.toLogin}
          </Link>
        </>
      )}
    </AuthShell>
  );
}
