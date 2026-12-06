import { useRef, useState, type FormEvent } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { PasswordField } from '@/shared/ui/PasswordField';
import { fieldMessages, isNetworkError, problemCode, retryMinutes } from '@/features/auth/lib/problem';
import { changePassword } from '../api/accountApi';
import { strings } from '../strings.vi';

const t = strings.security;

type Errors = { current?: string; next?: string; confirm?: string };

/**
 * W-PF06 "Đổi mật khẩu" (spec 011 US3-1 – US3-4, FR-027, FR-030). Every failure empties the three fields (OQ-011-04: a
 * password that did not work is not kept on screen) and says what to do. A wrong current password is a 422, not a 401, so the
 * client does not repeat the request on its own and count two wrong tries (research R10).
 */
export function ChangePasswordForm({ onNotSet }: { onNotSet: () => void }) {
  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [confirm, setConfirm] = useState('');
  const [errors, setErrors] = useState<Errors>({});
  const [banner, setBanner] = useState<{ tone: 'success' | 'danger'; text: string } | null>(null);
  const [saving, setSaving] = useState(false);
  const inFlight = useRef(false);

  const clear = () => {
    setCurrent('');
    setNext('');
    setConfirm('');
  };

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (inFlight.current) return;
    inFlight.current = true;
    setSaving(true);
    setErrors({});
    setBanner(null);
    try {
      await changePassword({ currentPassword: current, newPassword: next, confirmPassword: confirm });
      clear();
      setBanner({ tone: 'success', text: t.changed });
    } catch (error) {
      clear();
      const code = problemCode(error);
      if (code === 'INVALID_CURRENT_PASSWORD') {
        setErrors({ current: t.wrongCurrent });
      } else if (code === 'PASSWORD_SAME_AS_CURRENT') {
        setErrors({ next: t.sameAsCurrent });
      } else if (code === 'VALIDATION_ERROR') {
        const fields = fieldMessages(error);
        setErrors({ next: fields.newPassword, confirm: fields.confirmPassword, current: fields.currentPassword });
      } else if (code === 'PASSWORD_CHECK_LIMITED') {
        setBanner({ tone: 'danger', text: t.limited(retryMinutes(error)) });
      } else if (code === 'PASSWORD_NOT_SET') {
        onNotSet(); // another tab set the password meanwhile: the page switches to "Đặt mật khẩu"
      } else if (isNetworkError(error)) {
        setBanner({ tone: 'danger', text: t.network });
      } else {
        setBanner({ tone: 'danger', text: strings.errors.generic });
      }
    } finally {
      inFlight.current = false;
      setSaving(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="sx-stack wx-panel" style={{ gap: 16 }}>
      <h2>{t.changeTitle}</h2>
      {banner ? <Banner tone={banner.tone} alert={banner.tone === 'danger'} title={banner.text} /> : null}
      <PasswordField
        label={t.currentPassword}
        name="currentPassword"
        autoComplete="current-password"
        value={current}
        error={errors.current}
        onChange={(event) => setCurrent(event.target.value)}
      />
      <PasswordField
        label={t.newPassword}
        name="newPassword"
        autoComplete="new-password"
        helper={strings.security.rulesHint}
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
          {saving ? t.changing : t.change}
        </button>
      </div>
    </form>
  );
}
