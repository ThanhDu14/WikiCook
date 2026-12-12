import { act, renderHook, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError } from '@/shared/api/client';
import { recipeEditorApi } from '../api';
import { emptyDraft, type RecipeDraft } from '../model';
import { checkpoint, pendingCovers, recoverDrafts } from '../recovery';
import { useRecipeDraft } from '../useRecipeDraft';

const owner = '1:recovery@example.test';
const key = 't030-local';
const server: RecipeDraft = {
  ...emptyDraft(), id: 42, status: 'DRAFT', version: 3,
  general: { title: 'Bản trên máy chủ' }, updatedAt: '2026-12-09T08:00:00Z', issues: [],
};
function local(editedAt: string | undefined = '2026-12-09T08:10:00Z') {
  return {
    key, id: 42, status: 'DRAFT' as const, dirty: true, issues: [],
    savedAt: '2026-12-09T07:50:00Z', editedAt,
    document: { ...emptyDraft(), version: 2, lastWizardStep: 5, general: { title: 'Bản chưa đồng bộ' } },
  };
}
const flush = () => act(async () => { await Promise.resolve(); });

describe('T030 reopening a private unsynced draft', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(true);
    vi.spyOn(recipeEditorApi, 'options').mockResolvedValue({ cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] });
    vi.spyOn(recipeEditorApi, 'get').mockResolvedValue(server);
    vi.spyOn(recipeEditorApi, 'save').mockImplementation(async (_id, input) => ({ ...server, ...input, video: input.video?.url ? { url: input.video.url } : null, version: input.version + 1 }));
    checkpoint(owner, local());
  });
  afterEach(() => { vi.useRealTimers(); vi.restoreAllMocks(); });

  it('waits for the server before offering recovery and blocks manual/autosave/reconnect writes until a choice', async () => {
    let reply!: (value: RecipeDraft) => void;
    vi.mocked(recipeEditorApi.get).mockReturnValue(new Promise(resolve => { reply = resolve; }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await flush();
    expect(result.current.recovering).toBe(true);
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    await act(async () => { await result.current.save(); reply(server); });
    expect(result.current.recovery).toEqual(server);
    vi.useFakeTimers();
    await act(async () => { await vi.advanceTimersByTimeAsync(60_000); });
    act(() => { window.dispatchEvent(new Event('online')); });
    await flush();
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    expect(recoverDrafts(owner)[0].document.general.title).toBe('Bản chưa đồng bộ');
  });

  it('saves the local data and last step only after consent, using the compared server version', async () => {
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.recovery).toBeDefined());
    act(() => result.current.resolveRecovery(true));
    await waitFor(() => expect(result.current.draft?.dirty).toBe(false));
    expect(recipeEditorApi.save).toHaveBeenCalledExactlyOnceWith(42, expect.objectContaining({
      version: 3, lastWizardStep: 5, general: { title: 'Bản chưa đồng bộ' },
    }));
    expect(result.current.recovering).toBe(false);
    expect(result.current.recovery).toBeUndefined();
  });

  it('compares a draft that got a server ID before a failed save even when reopened at the new-draft URL', async () => {
    const { result } = renderHook(() => useRecipeDraft(owner, undefined, key, true));
    await waitFor(() => expect(result.current.recovery).toEqual(server));
    expect(recipeEditorApi.get).toHaveBeenCalledWith(42);
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    act(() => result.current.resolveRecovery(true));
    await waitFor(() => expect(result.current.draft?.dirty).toBe(false));
    expect(result.current.draft?.id).toBe(42);
  });

  it('chooses the server without PUT and removes the discarded pending cover', async () => {
    checkpoint(owner, { ...local(), coverPending: 'pending-cover' });
    vi.spyOn(pendingCovers, 'get').mockResolvedValue(undefined);
    vi.spyOn(pendingCovers, 'delete').mockResolvedValue();
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.recovery).toBeDefined());
    act(() => result.current.resolveRecovery(false));
    expect(result.current.draft?.document.general.title).toBe(server.general.title);
    expect(result.current.draft?.dirty).toBe(false);
    expect(result.current.draft?.coverPending).toBeUndefined();
    expect(pendingCovers.delete).toHaveBeenCalledWith('pending-cover');
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
  });

  it.each(['2026-12-09T07:00:00Z', '2026-12-09T08:00:00Z', undefined])(
    'does not silently discard dirty data with an older/equal/unknown device clock (%s)', async editedAt => {
      checkpoint(owner, { ...local(), editedAt });
      const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
      await waitFor(() => expect(result.current.recovery).toBeDefined());
      expect(result.current.draft?.document.general.title).toBe('Bản chưa đồng bộ');
      expect(recipeEditorApi.save).not.toHaveBeenCalled();
    },
  );

  it('refreshes a clean checkpoint from the server without a recovery prompt', async () => {
    checkpoint(owner, { ...local(), dirty: false });
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.draft?.document.general.title).toBe(server.general.title));
    expect(result.current.recovering).toBe(false);
    expect(result.current.recovery).toBeUndefined();
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
  });

  it('retains the checkpoint and blocks writes on GET failure, then compares on reconnect', async () => {
    vi.mocked(recipeEditorApi.get).mockRejectedValueOnce(new TypeError('Network unavailable'));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.error).toContain('đối chiếu'));
    await act(async () => { await result.current.save(); });
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
    expect(recoverDrafts(owner)[0].dirty).toBe(true);
    act(() => { window.dispatchEvent(new Event('online')); });
    await waitFor(() => expect(result.current.recovery).toEqual(server));
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
  });

  it('can explicitly retry a failed comparison without changing the document', async () => {
    vi.mocked(recipeEditorApi.get).mockRejectedValueOnce(new TypeError('Network unavailable'));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.error).toContain('đối chiếu'));
    act(() => result.current.edit(doc => ({ ...doc, general: { title: 'Vẫn được nhập khi chờ đối chiếu' } })));
    expect(result.current.error).toContain('đối chiếu');
    act(() => result.current.retryRecovery());
    await waitFor(() => expect(result.current.recovery).toEqual(server));
    expect(result.current.error).toBe('');
    expect(result.current.draft?.document.lastWizardStep).toBe(5);
  });

  it.each(['PENDING', 'REJECTED', 'PUBLISHED'] as const)('uses a read-only server status %s instead of offering an invalid restore', async status => {
    vi.mocked(recipeEditorApi.get).mockResolvedValue({ ...server, status });
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.draft?.status).toBe(status));
    expect(result.current.recovery).toBeUndefined();
    expect(result.current.recovering).toBe(false);
    expect(recoverDrafts(owner)).toEqual([]);
    expect(recipeEditorApi.save).not.toHaveBeenCalled();
  });

  it('purges a missing draft instead of leaving recovery or autosave pending', async () => {
    vi.mocked(recipeEditorApi.get).mockRejectedValue(new ApiError({ status: 404, code: 'NOT_FOUND' }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.draft).toBeNull());
    expect(result.current.recovering).toBe(false);
    expect(recoverDrafts(owner)).toEqual([]);
  });

  it('still requires a 409 choice if another device saves after the recovery comparison', async () => {
    const changed = { ...server, version: 4, general: { title: 'Thay đổi sau đối chiếu' } };
    vi.mocked(recipeEditorApi.save).mockRejectedValueOnce(new ApiError({ status: 409, code: 'VERSION_CONFLICT', current: changed }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    await waitFor(() => expect(result.current.recovery).toBeDefined());
    act(() => result.current.resolveRecovery(true));
    await waitFor(() => expect(result.current.conflict).toEqual(changed));
    expect(result.current.draft?.document.general.title).toBe('Bản chưa đồng bộ');
    act(() => result.current.resolveConflict(false));
    expect(result.current.draft?.document.general.title).toBe(changed.general.title);
    expect(recipeEditorApi.save).toHaveBeenCalledTimes(1);
  });

  it('preserves edits made while the server comparison is in flight', async () => {
    let reply!: (value: RecipeDraft) => void;
    vi.mocked(recipeEditorApi.get).mockReturnValue(new Promise(resolve => { reply = resolve; }));
    const { result } = renderHook(() => useRecipeDraft(owner, 42, key, true));
    act(() => result.current.edit(doc => ({ ...doc, general: { title: 'Mới nhập thêm' } })));
    await act(async () => { reply(server); });
    expect(result.current.recovery).toEqual(server);
    act(() => result.current.resolveRecovery(true));
    await waitFor(() => expect(result.current.draft?.dirty).toBe(false));
    expect(recipeEditorApi.save).toHaveBeenCalledWith(42, expect.objectContaining({ general: { title: 'Mới nhập thêm' } }));
  });
});
