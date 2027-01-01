/**
 * Where to go after sign-in (`/login?redirect=…`, spec 010 FR-011). Only a path inside WikiCook is accepted; anything
 * else (another site, a protocol-relative URL, `javascript:`, control characters, the sign-in page itself) goes home,
 * so a crafted link cannot send a freshly signed-in user elsewhere.
 */

const AUTH_PAGES = new Set(['/login', '/register']);
// eslint-disable-next-line no-control-regex
const CONTROL_CHARACTERS = /[\u0000-\u001f\u007f]/;

function parseInternalUrl(value: string | null | undefined): URL | null {
  if (!value || value.length > 2048 || CONTROL_CHARACTERS.test(value)) {
    return null;
  }
  if (!value.startsWith('/') || value.startsWith('//') || value.includes('\\')) {
    return null;
  }
  try {
    const url = new URL(value, 'http://wikicook.invalid');
    return url.origin === 'http://wikicook.invalid' ? url : null;
  } catch {
    return null;
  }
}

export function safeRedirect(value: string | null | undefined, fallback = '/'): string {
  const url = parseInternalUrl(value);
  if (!value || !url || AUTH_PAGES.has(url.pathname)) {
    return fallback;
  }
  return value;
}

export function isAdminAreaPath(path: string): boolean {
  const url = parseInternalUrl(path);
  return url !== null && (url.pathname === '/admin' || url.pathname.startsWith('/admin/'));
}

/** Post-sign-in destination (010 FR-011, 100 FR-021): ADMINISTRATOR only lands inside `/admin/*`. */
export function postSignInPath(role: string | null | undefined, redirect: string | null | undefined): string {
  if (role === 'ADMINISTRATOR') {
    const target = safeRedirect(redirect, '/admin');
    return isAdminAreaPath(target) ? target : '/admin';
  }
  return safeRedirect(redirect);
}

/** `/login?redirect=…` for a page the visitor tried to open: the same `encodeURIComponent(path + search)` as 030. */
export function loginPathFor(path: string, search = ''): string {
  return `/login?redirect=${encodeURIComponent(path + search)}`;
}
