import { openDB } from 'idb';
import type { DraftInput, Issue, RecipeStatus } from './model';

export type RecoveryDraft = {
  key: string;
  id: number | null;
  status: RecipeStatus;
  document: DraftInput;
  dirty: boolean;
  coverImageUrl?: string | null;
  coverPending?: string;
  savedAt?: string;
  editedAt?: string;
  issues: Issue[];
  lastMessage?: string | null;
};

function prefix(owner: string) {
  return `wikicook:recipe-draft:${encodeURIComponent(owner)}:`;
}

export function recoverDrafts(owner: string): RecoveryDraft[] {
  try {
    const root = prefix(owner);
    const drafts: RecoveryDraft[] = [];
    for (let index = 0; index < localStorage.length; index += 1) {
      const key = localStorage.key(index);
      if (!key?.startsWith(root)) continue;
      try {
        const value = JSON.parse(localStorage.getItem(key) ?? 'null') as RecoveryDraft | null;
        if (value?.document && typeof value.key === 'string') drafts.push(value);
      } catch {
        // A damaged record should not hide the other drafts for this account.
      }
    }
    return drafts;
  } catch {
    return [];
  }
}

export function checkpoint(owner: string, draft: RecoveryDraft) {
  localStorage.setItem(prefix(owner) + draft.key, JSON.stringify(draft));
}

async function fileStore() {
  return openDB('wikicook-recipe-cover', 1, { upgrade: database => { database.createObjectStore('covers'); } });
}

export const pendingCovers = {
  async put(key: string, file: File) {
    const database = await fileStore();
    try { await database.put('covers', file, key); } finally { database.close(); }
  },
  async get(key: string): Promise<File | undefined> {
    const database = await fileStore();
    try { return await database.get('covers', key); } finally { database.close(); }
  },
  async delete(key: string) {
    const database = await fileStore();
    try { await database.delete('covers', key); } finally { database.close(); }
  },
};

/** Remove both private text checkpoints and orphaned/pending cover blobs for an account. */
export async function removeDraft(owner: string, key: string, id?: number | null) {
  const matches = recoverDrafts(owner).filter(draft => draft.key === key || (id != null && draft.id === id));
  for (const draft of matches) {
    localStorage.removeItem(prefix(owner) + draft.key);
    if (draft.coverPending) await pendingCovers.delete(draft.coverPending);
  }
}

export async function clearDrafts(owner: string) {
  const keys: string[] = [];
  for (let i = 0; i < localStorage.length; i++) {
    const key = localStorage.key(i);
    if (key?.startsWith(prefix(owner))) keys.push(key);
  }
  keys.forEach(key => localStorage.removeItem(key));
  const database = await fileStore();
  try {
    for (const key of await database.getAllKeys('covers')) {
      if (typeof key === 'string' && key.startsWith(owner + '/')) await database.delete('covers', key);
    }
  } finally { database.close(); }
}
