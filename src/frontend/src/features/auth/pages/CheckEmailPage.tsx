import { useEffect, useState, type FormEvent } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { Icon } from '@/shared/ui/Icon';
import { TextField } from '@/shared/ui/TextField';
import * as authApi from '../api/authApi';
import { AuthShell } from '../components/AuthShell';
import { isNetworkError, problemCode, retryMinutes } from '../lib/problem';
import { strings } from '../strings.vi';
import type { RegisterResponse } from '../types';

type CheckEmailState = RegisterResponse & { redirect?: string | null };

function mmss(seconds: number) {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

function initialClock(state: CheckEmailState | null) {
  const now = Date.now();
  const until = state && !state.verificationEmailSent ? now + (state.retryAfterSeconds ?? 0) * 1000 : 0;
  return { now, until };
}

/** W-AU03 Kiểm tra hộp thư (US2-4): the 6-digit code of the e-mail is typed here; the resend button counts down to the time the server allows (FR-017, AF 1.9). */
export function CheckEmailPage() {
  const state = useLocation().state as CheckEmailState | null;
  // the countdown runs to a point in time, so a throttled background tab still shows the right seconds
  const [{ now, until }, setClock] = useState(() => initialClock(state));
  const [sending, setSending] = useState(false);
  const [message, setMessage] = useState<{ kind: 'ok' | 'error'; text: string } | null>(null);
  const [emailSent, setEmailSent] = useState(Boolean(state?.verificationEmailSent));
  const [code, setCode] = useState('');
  const [codeError, setCodeError] = useState<string | null>(null);
  const [verifying, setVerifying] = useState(false);
  const [verified, setVerified] = useState(false);
  const wait = Math.max(0, Math.ceil((until - now) / 1000));

  useEffect(() => {
    if (until <= Date.now()) return;
    const timer = setInterval(() => {
      const current = Date.now();
      setClock((prev) => ({ ...prev, now: current }));
      if (current >= until) clearInterval(timer);
    }, 1000);
    return () => clearInterval(timer);
  }, [until]);

  function startWait(seconds: number) {
    const current = Date.now();
    setClock({ now: current, until: current + seconds * 1000 });
  }

  if (!state?.email) return <Navigate to="/register" replace />;

  async function resend() {
    if (sending || wait > 0 || !state) return;
    setSending(true);
    setMessage(null);
    try {
      await authApi.resendVerification({ email: state.email });
      setMessage({ kind: 'ok', text: strings.checkEmail.resent });
      setEmailSent(true);
      setCode('');
      setCodeError(null);
      startWait(60);
    } catch (error) {
      if (problemCode(error) === 'EMAIL_RATE_LIMITED') {
        setMessage({ kind: 'error', text: strings.checkEmail.retryAfter(retryMinutes(error)) });
        const seconds = Number((error as { problem?: { retryAfterSeconds?: number } }).problem?.retryAfterSeconds);
        startWait(Number.isFinite(seconds) && seconds > 0 ? seconds : 60);
      } else {
        setMessage({ kind: 'error', text: isNetworkError(error) ? strings.errors.network : strings.errors.generic });
      }
    } finally {
      setSending(false);
    }
  }

  async function submitCode(event: FormEvent) {
    event.preventDefault();
    if (verifying || !state) return;
    if (code.length !== 6) {
      setCodeError(strings.checkEmail.codeIncomplete);
      return;
    }
    setVerifying(true);
    setCodeError(null);
    setMessage(null);
    try {
      await authApi.confirmVerificationCode({ email: state.email, code });
      setVerified(true);
    } catch (error) {
      if (problemCode(error) === 'OTP_INVALID') setCodeError(strings.checkEmail.codeInvalid);
      else setCodeError(isNetworkError(error) ? strings.errors.network : strings.errors.generic);
    } finally {
      setVerifying(false);
    }
  }

  const loginLink = state.redirect ? `/login?redirect=${encodeURIComponent(state.redirect)}` : '/login';

  const isGmail = /@(gmail|googlemail)\.com$/i.test(state.email);

  if (verified) {
    return (
      <AuthShell>
        <div className="wk-state" role="status">
          <div className="wk-state__art" style={{ background: 'var(--color-success-tint)', color: 'var(--color-success)' }}>
            <Icon name="checkCircle" size={32} />
          </div>
          <h2 className="wk-h3">{strings.verify.doneTitle}</h2>
          <p className="wk-muted">{strings.verify.doneBody}</p>
          {/* a full page load: someone already signed in gets a session that knows the e-mail is verified */}
          <a className="wk-btn wk-btn--primary" href={loginLink}>
            {strings.verify.toLogin}
          </a>
        </div>
      </AuthShell>
    );
  }

  return (
    <AuthShell>
      <div className="sx-stack" style={{ gap: 16 }}>
        <div className="wk-state__art" style={{ background: 'var(--color-primary-tint)', color: 'var(--color-primary)' }}>
          <Icon name="mail" size={32} />
        </div>
        <h1>{strings.checkEmail.title}</h1>
        <p className="wk-muted">
          {emailSent ? strings.checkEmail.sentBefore : strings.checkEmail.notSentBefore}{' '}
          <strong style={{ color: 'var(--color-ink)' }}>{state.email}</strong>
          {emailSent ? strings.checkEmail.sentAfter : strings.checkEmail.notSentAfter}
        </p>
      </div>

      {emailSent ? (
        <form onSubmit={submitCode} noValidate style={{ display: 'grid', gap: 'var(--space-4)' }}>
          <TextField
            label={strings.checkEmail.codeLabel}
            name="code"
            inputMode="numeric"
            autoComplete="one-time-code"
            value={code}
            onChange={(event) => {
              setCode(event.target.value.replace(/\D/g, '').slice(0, 6));
              if (codeError) setCodeError(null);
            }}
            error={codeError}
            helper={strings.checkEmail.codeHelper}
          />
          <button
            type="submit"
            className={`wk-btn wk-btn--primary wk-btn--block${verifying ? ' is-loading' : ''}`}
            disabled={verifying}
            aria-busy={verifying || undefined}
          >
            {verifying ? strings.checkEmail.submittingCode : strings.checkEmail.submitCode}
          </button>
        </form>
      ) : null}

      <Banner tone="warning" icon="info" title={strings.checkEmail.bannerTitle}>
        {strings.checkEmail.bannerBody}
      </Banner>

      {message ? (
        <p role={message.kind === 'error' ? 'alert' : 'status'} className={message.kind === 'error' ? 'wk-error' : 'wk-small'}>
          {message.text}
        </p>
      ) : null}

      <div className="sx-row">
        {isGmail ? (
          <a className="wk-btn wk-btn--secondary" href="https://mail.google.com" target="_blank" rel="noopener noreferrer">
            <Icon name="external" />
            {strings.checkEmail.openGmail}
          </a>
        ) : null}
        <button
          type="button"
          className={`wk-btn wk-btn--secondary${sending ? ' is-loading' : ''}`}
          onClick={resend}
          disabled={sending || wait > 0}
          aria-busy={sending || undefined}
        >
          {strings.checkEmail.resend}
        </button>
      </div>
      {wait > 0 ? <p className="wk-small wk-muted">{strings.checkEmail.resendIn(mmss(wait))}</p> : null}
    </AuthShell>
  );
}
