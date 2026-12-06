import { useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { ApiError } from '@/shared/api/client';
import { isNetworkError, problemCode, retryMinutes } from '@/features/auth/lib/problem';
import { deleteMyAccount, reauthenticate } from '../api/accountApi';
import { AccountLayout } from '../components/AccountLayout';
import { ConfirmDeletionForm, CONFIRMATION_WORD } from '../components/ConfirmDeletionForm';
import { DeletionSummary } from '../components/DeletionSummary';
import { GoogleReauthStep } from '../components/GoogleReauthStep';
import { ProfileSkeleton } from '../components/ProfileSkeleton';
import { useMyProfile } from '../hooks/useMyProfile';
import { reauthOutcome } from '../lib/googleReauth';
import { leaveTo } from '../lib/leave';
import { announceAccountGone } from '../lib/signedOut';
import { strings } from '../strings.vi';

const PAGE = '/profile/delete';
const t = strings.deleteAccount;

const formatDate = (iso: unknown) => {
  const date = typeof iso === 'string' ? new Date(iso) : null;
  return date && !Number.isNaN(date.getTime())
    ? date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', timeZone: 'Asia/Ho_Chi_Minh' })
    : null;
};

/**
 * W-PF07 Xóa tài khoản (spec 011 US4-1 – US4-3, US4-8, US4-10, US4-13, FR-031). The two lists, then the proof: the password
 * (proved with {@code POST /auth/reauthenticate} right before the deletion) or, for an account that signs in only with Google,
 * a Google re-authentication ({@code ?reauth=done}). Nothing is deleted until the word {@code DELETE} is typed; every refusal says
 * that nothing was deleted. After the deletion the token is dropped, the other tabs are told, and the user lands on /goodbye.
 */
export function DeleteAccountPage() {
  const { state, reload } = useMyProfile();
  const [search] = useSearchParams();
  const outcome = reauthOutcome(search);
  const [password, setPassword] = useState('');
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [problem, setProblem] = useState<string | null>(null);
  const [expired, setExpired] = useState(false);
  const [busy, setBusy] = useState(false);
  const inFlight = useRef(false);

  const hasPassword = state.status === 'ready' && state.data.account.hasPassword;

  async function submit() {
    if (inFlight.current) return;
    setPasswordError(null);
    setProblem(null);
    if (hasPassword && password === '') {
      setPasswordError(t.wrongPassword);
      return;
    }
    inFlight.current = true;
    setBusy(true);
    try {
      if (hasPassword) await reauthenticate(password);
      await deleteMyAccount(CONFIRMATION_WORD);
      announceAccountGone();
      leaveTo('/goodbye');
    } catch (error) {
      setPassword('');
      const code = problemCode(error);
      if (code === 'INVALID_CREDENTIALS') {
        setPasswordError(t.wrongPassword);
      } else if (code === 'PASSWORD_CHECK_LIMITED') {
        setProblem(t.limited(retryMinutes(error)));
      } else if (code === 'LAST_ADMINISTRATOR') {
        setProblem(t.lastAdministrator);
      } else if (code === 'ACCOUNT_SUSPENDED') {
        const until = error instanceof ApiError ? formatDate(error.problem.endsAt) : null;
        setProblem(until ? t.suspended(until) : t.suspendedNoDate);
      } else if (code === 'REAUTH_REQUIRED') {
        if (hasPassword) setProblem(t.failed);
        else setExpired(true);
      } else if (code === 'CONFIRMATION_MISMATCH') {
        setProblem(t.mismatch);
      } else if (isNetworkError(error)) {
        setProblem(t.network);
      } else {
        setProblem(t.failed);
      }
    } finally {
      inFlight.current = false;
      setBusy(false);
    }
  }

  const needsGoogle = state.status === 'ready' && !hasPassword && (outcome !== 'done' || expired);

  return (
    <AccountLayout>
      <div className="wx-head">
        <div className="sx-stack" style={{ gap: 4 }}>
          <h1>{t.title}</h1>
          <p className="wk-muted">{t.intro}</p>
        </div>
      </div>
      {state.status === 'loading' ? <ProfileSkeleton /> : null}
      {state.status === 'error' ? (
        <div className="wk-state wk-state--error" role="alert">
          <p>{strings.me.loadError}</p>
          <button type="button" className="wk-btn wk-btn--primary" onClick={reload}>
            {strings.retry}
          </button>
        </div>
      ) : null}
      {state.status === 'ready' ? (
        <>
          <DeletionSummary />
          {needsGoogle ? (
            <section className="wx-panel">
              <GoogleReauthStep
                page={PAGE}
                note={t.googleNote}
                label={t.reauth}
                problem={expired ? t.reauthExpired : outcome === 'cancelled' ? t.reauthCancelled : null}
              />
            </section>
          ) : (
            <ConfirmDeletionForm
              withPassword={hasPassword}
              password={password}
              onPasswordChange={setPassword}
              passwordError={passwordError}
              submitLabel={t.submit}
              submittingLabel={t.submitting}
              busy={busy}
              onSubmit={submit}
            >
              {problem ? <Banner tone="danger" alert title={problem} /> : null}
            </ConfirmDeletionForm>
          )}
        </>
      ) : null}
    </AccountLayout>
  );
}
