import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { AccountLayout } from '../components/AccountLayout';
import { ChangePasswordForm } from '../components/ChangePasswordForm';
import { EmailReauthStep } from '../components/EmailReauthStep';
import { ProfileSkeleton } from '../components/ProfileSkeleton';
import { SetPasswordForm } from '../components/SetPasswordForm';
import { useMyProfile } from '../hooks/useMyProfile';
import { reauthOutcome } from '../lib/googleReauth';
import { strings } from '../strings.vi';

const t = strings.security;

/**
 * W-PF06 Mật khẩu và bảo mật (spec 011 US3, FR-027 – FR-030). An account with a password sees "Đổi mật khẩu"; an account that
 * signs in only with Google sees "Đặt mật khẩu" and asks for a confirmation link sent to the e-mail of the account (spec 010 FR-022b;
 * the server decides whether the link was opened: 403 {@code REAUTH_REQUIRED} brings the step back). {@code ?reauth=cancelled} is an old
 * Google link and says why the user is back without a confirmation. Which of the two shows comes from the server
 * ({@code account.hasPassword}), and the page asks again after a change, so a stale tab corrects itself.
 */
export function SecurityPage() {
  const { state, reload } = useMyProfile();
  const [search] = useSearchParams();
  const cancelled = reauthOutcome(search) === 'cancelled';
  const [expired, setExpired] = useState(false);
  const [notice, setNotice] = useState<string | null>(null);

  return (
    <AccountLayout>
      <div className="wx-head">
        <h1>{t.title}</h1>
      </div>
      {notice ? <Banner tone="success" title={notice} /> : null}
      {state.status === 'loading' ? <ProfileSkeleton /> : null}
      {state.status === 'error' ? (
        <div className="wk-state wk-state--error" role="alert">
          <p>{t.loadError}</p>
          <button type="button" className="wk-btn wk-btn--primary" onClick={reload}>
            {strings.retry}
          </button>
        </div>
      ) : null}
      {state.status === 'ready' && state.data.account.hasPassword ? <ChangePasswordForm onNotSet={reload} /> : null}
      {state.status === 'ready' && !state.data.account.hasPassword ? (
        <section className="sx-stack wx-panel" style={{ gap: 16 }} aria-label={t.googleTitle}>
          <h2>{t.setTitle}</h2>
          <p className="wk-muted">{t.googleBody}</p>
          <EmailReauthStep
            note={t.reauthNote}
            label={t.reauth}
            problem={expired ? t.reauthExpired : cancelled ? t.reauthCancelled : null}
          />
          <SetPasswordForm
            onDone={() => {
              setNotice(t.setDone);
              setExpired(false);
              reload();
            }}
            onReauthNeeded={() => setExpired(true)}
          />
        </section>
      ) : null}
    </AccountLayout>
  );
}
