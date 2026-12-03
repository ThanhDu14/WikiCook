import { useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { ApiError } from '@/shared/api/client';
import { isNetworkError, problemCode, retryMinutes } from '@/features/auth/lib/problem';
import { deleteMyAccount, reauthenticate } from '../api/accountApi';
import { AccountLayout } from '../components/AccountLayout';
import { ConfirmDeletionForm, CONFIRMATION_WORD } from '../components/ConfirmDeletionForm';
import { DeletionSummary } from '../components/DeletionSummary';
import { EmailReauthStep } from '../components/EmailReauthStep';
import { ProfileSkeleton } from '../components/ProfileSkeleton';
import { useMyProfile } from '../hooks/useMyProfile';
import { reauthOutcome } from '../lib/googleReauth';
import { leaveTo } from '../lib/leave';
import { announceAccountGone } from '../lib/signedOut';
import { strings } from '../strings.vi';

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
 * a confirmation link sent to the e-mail of the account (spec 010 FR-022b; the server checks it, 403 {@code REAUTH_REQUIRED} brings the step
 * back; {@code ?reauth=cancelled} is an old Google link). Nothing is deleted until the word {@code DELETE} is typed; every refusal says
 * that nothing was deleted. After the deletion the token is dropped, the other tabs are told, and the user lands on /goodbye.
 */
export function DeleteAccountPage() {
  const { state, reload } = useMyProfile();
  const [search] = useSearchParams();
  const cancelled = reauthOutcome(search) === 'cancelled';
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

  const needsLink = state.status === 'ready' && !hasPassword;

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
          {needsLink ? (
            <section className="wx-panel">
              <EmailReauthStep
                note={t.googleNote}
                label={t.reauth}
                problem={expired ? t.reauthExpired : cancelled ? t.reauthCancelled : null}
              />
            </section>
          ) : null}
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
        </>
      ) : null}
    </AccountLayout>
  );
}
