import { useRef, useState, type FormEvent } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { PasswordField } from '@/shared/ui/PasswordField';
import { fieldMessages, isNetworkError, problemCode } from '@/features/auth/lib/problem';
import { setInitialPassword } from '../api/accountApi';
import { strings } from '../strings.vi';

const t = strings.security;

/**
 * W-PF06 "Đặt mật khẩu" for an account that signs in with Google (spec 011 US3-5, FR-029). Opened only after the Google
 * re-authentication; if the five minutes run out before the user submits, the server says {@code REAUTH_REQUIRED} and
 * {@code onReauthNeeded} sends the page back to the Google step. As in the change form, a failure empties the fields.
 */
export function SetPasswordForm({ onDone, onReauthNeeded }: { onDone: () => void; onReauthNeeded: () => void }) {
  const [next, setNext] = useState('');
  const [confirm, setConfirm] = useState('');
  const [errors, setErrors] = useState<{ next?: string; confirm?: string }>({});
  const [banner, setBanner] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const inFlight = useRef(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (inFlight.current) return;
    inFlight.current = true;
    setSaving(true);
    setErrors({});
    setBanner(null);
    try {
      await setInitialPassword({ newPassword: next, confirmPassword: confirm });
      setNext('');
      setConfirm('');
      onDone();
    } catch (error) {
      setNext('');
      setConfirm('');
      const code = problemCode(error);
      if (code === 'REAUTH_REQUIRED') {
        onReauthNeeded();
      } else if (code === 'PASSWORD_ALREADY_SET') {
        onDone(); // another tab set it first: the page shows "Đổi mật khẩu"
      } else if (code === 'VALIDATION_ERROR') {
        const fields = fieldMessages(error);
        setErrors({ next: fields.newPassword, confirm: fields.confirmPassword });
      } else if (isNetworkError(error)) {
        setBanner(t.network);
      } else {
        setBanner(strings.errors.generic);
      }
    } finally {
      inFlight.current = false;
      setSaving(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="sx-stack" style={{ gap: 16 }}>
      {banner ? <Banner tone="danger" alert title={banner} /> : null}
      <PasswordField
        label={t.newPassword}
        name="newPassword"
        autoComplete="new-password"
        helper={t.rulesHint}
        value={next}
        error={errors.next}
        onChange={(event) => setNext(event.target.value)}
      />
      <PasswordField
        label={t.confirmPassword}
        name="confirmPassword"
        autoComplete="new-password"
        value={confirm}
        error={errors.confirm}
        onChange={(event) => setConfirm(event.target.value)}
      />
      <div className="sx-row">
        <button type="submit" className={`wk-btn wk-btn--primary${saving ? ' is-loading' : ''}`} disabled={saving} aria-busy={saving || undefined}>
          {saving ? t.setting : t.set}
        </button>
      </div>
    </form>
  );
}
