import { act, renderHook, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { recipeEditorApi } from '../api';
import { emptyDraft, type RecipeDraft } from '../model';
import { checkpoint, recoverDrafts } from '../recovery';
import { useRecipeDraft } from '../useRecipeDraft';

const owner = '1:member@example.test';
const key = 'recoverable-draft';
const serverDraft: RecipeDraft = {
  ...emptyDraft(), id: 42, status: 'DRAFT', updatedAt: '2026-12-03T12:00:00Z',
  coverImageUrl: null, issues: [],
};
async function flush() {
  await act(async () => { await Promise.resolve(); });
}

describe('recipe draft autosave and session recovery', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(true);
    vi.spyOn(recipeEditorApi, 'options').mockResolvedValue({ cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] });
    vi.spyOn(recipeEditorApi, 'get').mockResolvedValue(serverDraft);
    vi.spyOn(recipeEditorApi, 'save').mockImplementation(async (_id, input) => ({
      ...serverDraft, ...input, version: input.version + 1,
    }));
    checkpoint(owner, { key, id: 42, status: 'DRAFT', document: emptyDraft(), dirty: false, issues: [] });
  });
  afterEach(() => { vi.useRealTimers(); vi.restoreAllMocks(); });

  it('waits 30 seconds, saves the latest edit and stops autosaving a clean draft', async () => {
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(recipeEditorApi.get).toHaveBeenCalled());
    await flush();
    vi.useFakeTimers();
    act(() => result.current.edit(value => ({ ...value, general: { title: 'Canh lúc đầu' } })));
    await act(async () => { await vi.advanceTimersByTimeAsync(29_000); });
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    act(() => result.current.edit(value => ({ ...value, general: { title: 'Canh mới nhất' } })));
    await act(async () => { await vi.advanceTimersByTimeAsync(1_000); });
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(1);
    expect(recipeEditorApi.save).toHaveBeenCalledWith(42, expect.objectContaining({ general: { title: 'Canh mới nhất' } }));
    expect(result.current.draft?.dirty).toBe(false);
    await act(async () => { await vi.advanceTimersByTimeAsync(60_000); });
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(1);
  });

  it('keeps unsynced work while signed out and syncs after reauthentication', async () => {
    checkpoint(owner, { key, id: 42, status: 'DRAFT', dirty: true, issues: [],
      document: { ...emptyDraft(), general: { title: 'Canh chưa đồng bộ' }, lastWizardStep: 4 } });
    const { result, rerender } = renderHook(({ authenticated }) => useRecipeDraft(owner, 42, key, authenticated), {
      initialProps: { authenticated: false },
    });
    await act(async () => { await result.current.save(); });
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    expect(recoverDrafts(owner)[0].document.general.title).toBe('Canh chưa đồng bộ');
    rerender({ authenticated: true });
    await waitFor(() => expect(result.current.draft?.dirty).toBe(false));
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(1);
    expect(result.current.draft?.document.general.title).toBe('Canh chưa đồng bộ');
    expect(result.current.draft?.document.lastWizardStep).toBe(4);
  });

  it('preserves edits after a save fails and retries them after the session returns', async () => {
    vi.mocked(recipeEditorApi.save).mockRejectedValueOnce(new Error('Session expired'));
    const { result, rerender } = renderHook(({ authenticated }) => useRecipeDraft(owner, 42, key, authenticated), {
      initialProps: { authenticated: true },
    });
    await flush();
    act(() => result.current.edit(value => ({ ...value, general: { title: 'Canh sau khi hết phiên' } })));
    await act(async () => { await result.current.save(); });
    expect(result.current.error).toContain('đăng nhập lại');
    expect(recoverDrafts(owner)[0].dirty).toBe(true);
    rerender({ authenticated: false });
    await flush();
    rerender({ authenticated: true });
    await waitFor(() => expect(result.current.draft?.dirty).toBe(false));
    expect(result.current.draft?.document.general.title).toBe('Canh sau khi hết phiên');
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(2);
  });

  it('cancels autosave when the editor unmounts', async () => {
    const { result, unmount } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await flush();
    vi.useFakeTimers();
    act(() => result.current.edit(value => ({ ...value, general: { title: 'Giữ trên máy' } })));
    unmount();
    await vi.advanceTimersByTimeAsync(30_000);
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    expect(recoverDrafts(owner)[0].dirty).toBe(true);
  });
});
