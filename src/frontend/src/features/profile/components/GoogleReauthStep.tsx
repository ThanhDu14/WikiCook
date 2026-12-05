import { Banner } from '@/shared/ui/Banner';
import { GoogleLogo } from '@/shared/ui/Icon';
import { googleReauthHref } from '../lib/googleReauth';

/**
 * "Xác thực lại với Google" for an account that has no password (spec 011 US3-6, US4-1, FR-029, FR-031): a plain link, because
 * the flow is a redirect through Google (spec 010 R7). {@code page} is where the user comes back to.
 */
export function GoogleReauthStep({
  page,
  note,
  label,
  problem,
}: {
  page: string;
  note: string;
  label: string;
  /** Why the user is here again: the re-authentication was cancelled or has run out. */
  problem?: string | null;
}) {
  return (
    <div className="sx-stack" style={{ gap: 12 }}>
      {problem ? <Banner tone="warning" icon="warning" alert title={problem} /> : null}
      <p className="wk-muted">{note}</p>
      <div className="sx-row">
        <a className="wk-btn wk-btn--secondary" href={googleReauthHref(page)}>
          <GoogleLogo />
          {label}
        </a>
      </div>
    </div>
  );
}
