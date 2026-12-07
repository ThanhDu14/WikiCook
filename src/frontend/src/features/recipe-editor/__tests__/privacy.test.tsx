import { render, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { AuthContext, type AuthContextValue } from '@/features/auth/authContext';
import { member } from '@/features/auth/__tests__/handlers';
import { emptyDraft } from '../model';
import { checkpoint, clearDrafts, pendingCovers, recoverDrafts } from '../recovery';
import { useDraftPrivacy } from '../useDraftPrivacy';

const blobs = vi.hoisted(() => new Map<string, File>());
vi.mock('idb', () => ({ openDB: async () => ({
  put: async (_store: string, value: File, key: string) => { blobs.set(key, value); },
  get: async (_store: string, key: string) => blobs.get(key),
  delete: async (_store: string, key: string) => { blobs.delete(key); },
  getAllKeys: async () => [...blobs.keys()], close: () => undefined,
}) }));
function Probe() { useDraftPrivacy(); return null; }
const owner = `${member.id}:${member.email}`;
const other = '2:someone@example.test';
const context: AuthContextValue = { account: member, status: 'authenticated', restriction: null,
  signIn: () => undefined, signOut: async () => true, updateAccount: () => undefined, addSignOutGuard: () => () => undefined };

describe('private recipe recovery cleanup', () => {
  it('clears owner text and all owner blobs on logout, including orphan blobs, without touching another account', async () => {
    localStorage.clear(); blobs.clear();
    const document = emptyDraft();
    checkpoint(owner, { key: 'mine', id: 1, status: 'DRAFT', document, dirty: true, issues: [] });
    checkpoint(other, { key: 'other', id: 2, status: 'DRAFT', document, dirty: true, issues: [] });
    await pendingCovers.put(owner + '/orphan', new File(['private'], 'cover.png'));
    await pendingCovers.put(other + '/cover', new File(['other'], 'other.png'));
    const view = render(<AuthContext.Provider value={context}><Probe /></AuthContext.Provider>);
    view.rerender(<AuthContext.Provider value={{ ...context, account: null, status: 'guest' }}><Probe /></AuthContext.Provider>);
    await waitFor(() => expect(blobs.has(owner + '/orphan')).toBe(false));
    expect(recoverDrafts(owner)).toEqual([]);
    expect(recoverDrafts(other)).toHaveLength(1);
    expect(blobs.has(other + '/cover')).toBe(true);
  });

  it('retains recovery data when a session expires and clears it on an account switch', async () => {
    localStorage.clear();
    checkpoint(owner, { key: 'mine', id: 1, status: 'DRAFT', document: emptyDraft(), dirty: true, issues: [] });
    const view = render(<AuthContext.Provider value={context}><Probe /></AuthContext.Provider>);
    view.rerender(<AuthContext.Provider value={{ ...context, status: 'expired' }}><Probe /></AuthContext.Provider>);
    expect(recoverDrafts(owner)).toHaveLength(1);
    view.rerender(<AuthContext.Provider value={{ ...context, account: { ...member, id: 2, email: 'other@example.test' } }}><Probe /></AuthContext.Provider>);
    await waitFor(() => expect(recoverDrafts(owner)).toEqual([]));
    await clearDrafts(other);
  });
});
