import { useState, type FormEvent, type ReactNode } from 'react';
import { PasswordField } from '@/shared/ui/PasswordField';
import { TextField } from '@/shared/ui/TextField';
import { strings } from '../strings.vi';

const t = strings.deleteAccount;

export const CONFIRMATION_WORD = 'DELETE';

/**
 * The last step of "Xóa tài khoản" and "Đóng tài khoản" (spec 011 FR-031): the password (only when the account has one) and
 * the word {@code DELETE}. The button stays disabled until the word is exactly {@code DELETE}; {@code onSubmit} is not called
 * again while the previous call runs (Edge: Repeated clicks). The password field is emptied by the parent after a failure.
 */
export function ConfirmDeletionForm({
  withPassword,
  password,
  onPasswordChange,
  passwordError,
  submitLabel,
  submittingLabel,
  busy,
  onSubmit,
  children,
}: {
  withPassword: boolean;
  password?: string;
  onPasswordChange?: (value: string) => void;
  passwordError?: string | null;
  submitLabel: string;
  submittingLabel: string;
  busy: boolean;
  onSubmit: () => void;
  children?: ReactNode;
}) {
  const [word, setWord] = useState('');

  function submit(event: FormEvent) {
    event.preventDefault();
    if (word === CONFIRMATION_WORD && !busy) onSubmit();
  }

  return (
    <form onSubmit={submit} noValidate className="sx-stack wx-panel" style={{ gap: 16 }}>
      {children}
      {withPassword ? (
        <PasswordField
          label={t.password}
          name="password"
          autoComplete="current-password"
          value={password ?? ''}
          error={passwordError}
          onChange={(event) => onPasswordChange?.(event.target.value)}
        />
      ) : null}
      <TextField
        label={t.confirm}
        name="confirmation"
        autoComplete="off"
        autoCapitalize="characters"
        spellCheck={false}
        helper={t.confirmHelper}
        value={word}
        onChange={(event) => setWord(event.target.value)}
      />
      <div className="sx-row">
        <button
          type="submit"
          className={`wk-btn wk-btn--danger${busy ? ' is-loading' : ''}`}
          disabled={word !== CONFIRMATION_WORD || busy}
          aria-busy={busy || undefined}
        >
          {busy ? submittingLabel : submitLabel}
        </button>
      </div>
    </form>
  );
}
