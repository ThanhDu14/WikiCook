import { api } from '@/shared/api/client';

/** `POST /me/password` (spec 011 FR-027): the current password, the new one and its confirmation. 204 on success. */
export const changePassword = (body: { currentPassword: string; newPassword: string; confirmPassword: string }) =>
  api.post<void>('/me/password', body);

/** `POST /me/password/initial` (FR-029): the first password of an account that signs in with Google; needs a recent Google re-authentication. */
export const setInitialPassword = (body: { newPassword: string; confirmPassword: string }) => api.post<void>('/me/password/initial', body);

/** `POST /auth/reauthenticate` (spec 010 FR-022a): proves the password again for five minutes. 401 wrong password, 429 too many wrong ones. */
export const reauthenticate = (password: string) => api.post<void>('/auth/reauthenticate', { password });

/** `POST /me/deletion` (FR-031): deletes the caller's account at once; the word is `DELETE`. */
export const deleteMyAccount = (confirmation: string) => api.post<void>('/me/deletion', { confirmation });

/** `POST /account-closure` (FR-037b): a banned user, with the single-use `closureToken` of spec 010 instead of a session. */
export const closeAccount = (closureToken: string, confirmation: string) => api.post<void>('/account-closure', { closureToken, confirmation });
