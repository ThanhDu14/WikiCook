/**
 * Where "Xác thực lại với Google" goes (spec 010 R7, 011 FR-029, FR-031): the backend sends the user to Google with
 * `prompt=login`, and on success back to `page?reauth=done`; on a cancel, an error or another Google account back to
 * `page?reauth=cancelled`, still signed in. A plain link, because the flow is a redirect.
 */
export const googleReauthHref = (page: string) =>
  `/api/v1/auth/oauth2/google?intent=reauth&redirect=${encodeURIComponent(`${page}?reauth=done`)}`;

export type ReauthOutcome = 'done' | 'cancelled' | null;

/** The `reauth` query parameter the backend adds when it sends the user back. */
export function reauthOutcome(search: URLSearchParams): ReauthOutcome {
  const value = search.get('reauth');
  return value === 'done' || value === 'cancelled' ? value : null;
}
