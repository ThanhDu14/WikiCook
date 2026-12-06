import { Link } from 'react-router-dom';
import { AuthShell } from '@/features/auth/components/AuthShell';
import { strings } from '../strings.vi';

/** W-PF08 Tạm biệt (spec 011 US4-3): shown after the account is gone, without a session. The only way on is the home page. */
export function GoodbyePage() {
  return (
    <AuthShell>
      <div className="sx-stack" style={{ gap: 8 }}>
        <h1>{strings.goodbye.title}</h1>
        <p className="wk-muted">{strings.goodbye.body}</p>
      </div>
      <Link className="wk-btn wk-btn--primary" to="/">
        {strings.goodbye.toHome}
      </Link>
    </AuthShell>
  );
}
