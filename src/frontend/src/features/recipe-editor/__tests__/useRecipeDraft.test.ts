import { act, renderHook, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from '@/shared/api/client';
import { pendingCovers } from '../recovery';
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
      ...serverDraft, ...input, video: input.video?.url ? { url: input.video.url } : null, version: input.version + 1,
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
    await waitFor(() => expect(result.current.recovery).toBeDefined());
    act(() => result.current.resolveRecovery(true));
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
  it('pauses autosave on 400 validation errors until the next edit and retains issues', async () => {
    vi.mocked(recipeEditorApi.save).mockRejectedValueOnce(new ApiError({ status: 400, code: 'VALIDATION_ERROR', issues: [{ step: 1, field: 'general.servings', code: 'OUT_OF_RANGE' }] }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await flush();
    vi.useFakeTimers();
    act(() => result.current.edit(doc => ({ ...doc, general: { servings: 0 } })));
    await act(async () => { await result.current.save(); });
    expect(result.current.paused).toBe(true);
    expect(result.current.error).toContain('Sửa các mục');
    expect(result.current.draft?.issues[0].field).toBe('general.servings');
    await act(async () => { await vi.advanceTimersByTimeAsync(60_000); });
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(1);
    act(() => result.current.edit(doc => ({ ...doc, general: { servings: 2 } })));
    await act(async () => { await vi.advanceTimersByTimeAsync(30_000); });
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(2);
    expect(result.current.draft?.dirty).toBe(false);
  });

  it.each([[413, 'FILE_TOO_LARGE'], [415, 'UNSUPPORTED_MEDIA_TYPE']] as const)('drops a rejected cover (%s), stops retrying and preserves the recipe', async (status, code) => {
    vi.spyOn(pendingCovers, 'get').mockResolvedValue(new File(['cover'], 'cover.png', { type: 'image/png' }));
    vi.spyOn(pendingCovers, 'delete').mockResolvedValue();
    vi.spyOn(URL, 'createObjectURL').mockReturnValue('blob:cover');
    vi.spyOn(recipeEditorApi, 'cover').mockRejectedValue(new ApiError({ status, code }));
    checkpoint(owner, { key, id: 42, status: 'DRAFT', dirty: true, issues: [], coverPending: owner + '/cover',
      document: { ...emptyDraft(), general: { title: 'Giữ công thức này' } } });
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.recovery).toBeDefined());
    act(() => result.current.resolveRecovery(true));
    await waitFor(() => expect(result.current.paused).toBe(true));
    expect(result.current.draft?.coverPending).toBeUndefined();
    expect(result.current.draft?.document.general.title).toBe('Giữ công thức này');
    expect(pendingCovers.delete).toHaveBeenCalledWith(owner + '/cover');
    expect(result.current.coverUploadFailed).toBe(false);
    vi.useFakeTimers();
    await act(async () => { await vi.advanceTimersByTimeAsync(60_000); });
    expect(recipeEditorApi.cover).toHaveBeenCalledTimes(1);
  });

  it('refetches NOT_EDITABLE, switches to the server status and purges stale private edits', async () => {
    vi.mocked(recipeEditorApi.get).mockResolvedValue({ ...serverDraft, status: 'PENDING' });
    vi.mocked(recipeEditorApi.save).mockRejectedValue(new ApiError({ status: 409, code: 'NOT_EDITABLE' }));
    checkpoint(owner, { key, id: 42, status: 'DRAFT', dirty: true, issues: [], document: emptyDraft() });
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.draft?.status).toBe('PENDING'));
    expect(recoverDrafts(owner)).toEqual([]);
    expect(result.current.draft?.dirty).toBe(false);
  });

  it('purges a missing recipe and shows a specific error', async () => {
    vi.mocked(recipeEditorApi.get).mockRejectedValue(new ApiError({ status: 404, code: 'NOT_FOUND' }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.draft).toBeNull());
    expect(result.current.error).toContain('không còn tồn tại');
    expect(recoverDrafts(owner)).toEqual([]);
  });

  it('purges checkpoints after submit and withdraw success', async () => {
    vi.spyOn(recipeEditorApi, 'submit').mockResolvedValue({ ...serverDraft, status: 'PENDING' });
    vi.spyOn(recipeEditorApi, 'withdraw').mockResolvedValue({ ...serverDraft, status: 'DRAFT' });
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await flush();
    await act(async () => { await result.current.save(true); });
    expect(result.current.draft?.status).toBe('PENDING');
    expect(recoverDrafts(owner)).toEqual([]);
    await act(async () => { await result.current.withdraw(); });
    expect(result.current.draft?.status).toBe('DRAFT');
    expect(recoverDrafts(owner)).toEqual([]);
  });

  it.each([
    [409, 'DRAFT_LIMIT', '20 bản nháp'], [429, 'SUBMIT_LIMIT', 'Có thể gửi lại lúc'],
    [409, 'INVALID_TRANSITION', 'trạng thái hiện tại'], [403, 'EMAIL_NOT_VERIFIED', 'Xác minh email'],
  ] as const)('shows %s %s and pauses automatic retries', async (status, code, message) => {
    vi.mocked(recipeEditorApi.save).mockRejectedValue(new ApiError({ status, code, retryAt: '2026-12-05T00:00:00Z' }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await flush();
    act(() => result.current.edit(doc => ({ ...doc, general: { title: 'Bản nháp giữ lại' } })));
    await act(async () => { await result.current.save(); });
    expect(result.current.error).toContain(message);
    expect(result.current.paused).toBe(true);
  });

});
