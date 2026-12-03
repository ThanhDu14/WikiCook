import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError } from '@/shared/api/client';
import { recipeEditorApi } from './api';
import { draftInput, emptyDraft, withRowKeys } from './model';
import type { DraftInput, EditorOptions, Issue, RecipeDraft } from './model';
import { checkpoint, pendingCovers, recoverDrafts } from './recovery';
import type { RecoveryDraft } from './recovery';

const SAVE_INTERVAL = 30_000;
const OPTIONS_KEY = 'wikicook:recipe-editor-options';
const blankOptions: EditorOptions = { cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] };

function previousOptions(): EditorOptions {
  try { return JSON.parse(localStorage.getItem(OPTIONS_KEY) ?? 'null') ?? blankOptions; }
  catch { return blankOptions; }
}

function fromServer(key: string, value: RecipeDraft, previous?: DraftInput): RecoveryDraft {
  const { id, status, coverImageUrl, issues, updatedAt, ...document } = value;
  return { key, id, status, document: withRowKeys(document, previous), dirty: false, coverImageUrl, savedAt: updatedAt, issues };
}

function restore(owner: string, recipeId: number | undefined, key: string): RecoveryDraft | null {
  const prior = recoverDrafts(owner).find(draft => recipeId == null ? draft.key === key : draft.id === recipeId);
  if (prior) return { ...prior, document: withRowKeys(prior.document) };
  if (recipeId != null) return null;
  return { key, id: null, status: 'DRAFT', document: emptyDraft(), dirty: false, issues: [] };
}

export function useRecipeDraft(owner: string, recipeId: number | undefined, key: string, authenticated: boolean) {
  const [draft, setDraft] = useState(() => restore(owner, recipeId, key));
  const current = useRef(draft);
  const busy = useRef(false);
  const [options, setOptions] = useState(previousOptions);
  const [saving, setSaving] = useState(false);
  const [offline, setOffline] = useState(!navigator.onLine);
  const [error, setError] = useState('');
  const [storageError, setStorageError] = useState(false);
  const [coverUploadFailed, setCoverUploadFailed] = useState(false);
  const [conflict, setConflict] = useState<RecipeDraft>();
  const pendingConflict = useRef(false);
  const [coverPreview, setCoverPreview] = useState<{ key: string; url: string }>();

  const remember = useCallback((value: RecoveryDraft) => {
    current.current = value;
    setDraft(value);
    try {
      checkpoint(owner, value);
      setStorageError(false);
    } catch {
      setStorageError(true);
    }
  }, [owner]);

  useEffect(() => {
    if (!authenticated) return;
    let ignore = false;
    void recipeEditorApi.options().then(value => {
      if (ignore) return;
      setOptions(value);
      try { localStorage.setItem(OPTIONS_KEY, JSON.stringify(value)); } catch { /* the live options remain usable */ }
    }).catch(() => { if (!ignore && navigator.onLine && !previousOptions().units.length) setError('Không tải được danh mục. Hãy mở lại khi có kết nối.'); });
    if (recipeId != null) {
      void recipeEditorApi.get(recipeId).then(value => {
        if (ignore || current.current?.dirty || busy.current) return;
        if (current.current?.document.version === value.version && current.current.status === value.status && current.current.savedAt === value.updatedAt) return;
        remember(fromServer(current.current?.key ?? key, value));
      }).catch(() => { if (!ignore && !current.current) setError('Không mở được công thức này.'); });
    }
    return () => { ignore = true; };
  }, [authenticated, key, recipeId, remember]);

  const coverKey = draft?.coverPending;
  useEffect(() => {
    if (!coverKey) return;
    let ignore = false;
    let url: string | undefined;
    void pendingCovers.get(coverKey).then(file => {
      if (file && !ignore) {
        url = URL.createObjectURL(file);
        setCoverPreview({ key: coverKey, url });
      }
    }).catch(() => { if (!ignore) setError('Không đọc được ảnh bìa lưu trên máy.'); });
    return () => {
      ignore = true;
      if (url) URL.revokeObjectURL(url);
    };
  }, [coverKey]);

  const save = useCallback(async (submit = false) => {
    const initial = current.current;
    if (!initial || busy.current || pendingConflict.current) return;
    if (!authenticated || !navigator.onLine) {
      remember(initial);
      return;
    }
    if (initial.id != null && !initial.dirty && !submit) return;
    busy.current = true;
    setSaving(true);
    setError('');
    setCoverUploadFailed(false);
    let uploadingCover = false;
    try {
      let id = initial.id;
      if (id == null) {
        const created = await recipeEditorApi.create(initial.key);
        id = created.id;
        const latest = current.current!;
        remember(latest.dirty
          ? { ...latest, id, document: { ...latest.document, version: created.version } }
          : fromServer(latest.key, created));
      }
      const snapshot = current.current!;
      let version = snapshot.document.version;
      if (snapshot.dirty) {
        let saved = await recipeEditorApi.save(id, draftInput(snapshot.document));
        version = saved.version;
        const latest = current.current!;
        const changed = latest.document !== snapshot.document || latest.coverPending !== snapshot.coverPending;
        const afterSave = {
          ...latest, document: changed ? { ...latest.document, version } : fromServer(snapshot.key, saved, snapshot.document).document,
          coverImageUrl: saved.coverImageUrl, savedAt: saved.updatedAt, issues: saved.issues,
          editedAt: changed || latest.coverPending ? latest.editedAt : undefined,
          dirty: changed || Boolean(latest.coverPending),
        };
        remember(afterSave);
        if (snapshot.coverPending && snapshot.coverPending === current.current?.coverPending) {
          uploadingCover = true;
          const file = await pendingCovers.get(snapshot.coverPending);
          if (!file) throw new Error('Cover unavailable');
          const uploaded = await recipeEditorApi.cover(id, file);
          const beforeRefresh = current.current!;
          remember({
            ...beforeRefresh,
            coverImageUrl: uploaded.coverImageUrl,
            coverPending: beforeRefresh.coverPending === snapshot.coverPending ? undefined : beforeRefresh.coverPending,
          });
          void pendingCovers.delete(snapshot.coverPending).catch(() => undefined);
          saved = await recipeEditorApi.get(id);
          version = saved.version;
          const newest = current.current!;
          const edited = changed || newest.document !== afterSave.document || Boolean(newest.coverPending);
          remember(edited
            ? { ...newest, document: { ...newest.document, version }, dirty: true }
            : fromServer(snapshot.key, saved, newest.document));
        }
      }
      if (submit && !current.current?.dirty) {
        remember(fromServer(snapshot.key, await recipeEditorApi.submit(id, version), current.current?.document));
      } else if (submit) {
        setError('Bản nháp vừa thay đổi. Hãy kiểm tra lại trước khi gửi.');
      }
    } catch (cause) {
      setCoverUploadFailed(uploadingCover && Boolean(current.current?.coverPending));
      if (cause instanceof ApiError && cause.problem.code === 'VERSION_CONFLICT' && cause.problem.current) {
        pendingConflict.current = true;
        setConflict(cause.problem.current as RecipeDraft);
      } else {
        if (cause instanceof ApiError && Array.isArray(cause.problem.issues) && current.current) {
          remember({ ...current.current, issues: cause.problem.issues as Issue[] });
        }
        const message = uploadingCover && current.current?.coverPending
          ? 'Tải ảnh bìa thất bại. Ảnh vẫn được giữ trên máy này; hãy thử tải lại.'
          : cause instanceof ApiError && cause.problem.code === 'INCOMPLETE'
          ? 'Cần bổ sung các mục được đánh dấu trước khi gửi duyệt.'
          : 'Chưa đồng bộ được. Hãy thử lại sau khi kết nối hoặc đăng nhập lại.';
        setError(navigator.onLine ? message : '');
      }
    } finally {
      busy.current = false;
      setSaving(false);
    }
  }, [authenticated, remember]);

  const unsynced = Boolean(draft?.dirty);
  useEffect(() => {
    if (!authenticated || !unsynced || offline) return;
    const timer = window.setInterval(() => void save(), SAVE_INTERVAL);
    return () => window.clearInterval(timer);
  }, [authenticated, offline, save, unsynced]);

  useEffect(() => {
    const online = () => { setOffline(false); if (current.current?.dirty) void save(); };
    const disconnected = () => setOffline(true);
    window.addEventListener('online', online);
    window.addEventListener('offline', disconnected);
    // Retry after reauthentication or after opening a locally saved draft.
    if (current.current?.dirty && navigator.onLine) void save();
    return () => {
      window.removeEventListener('online', online);
      window.removeEventListener('offline', disconnected);
    };
  }, [save]);

  const edit = (update: (value: DraftInput) => DraftInput) => {
    const value = current.current;
    if (value) remember({
      ...value, document: update(value.document), dirty: true, editedAt: new Date().toISOString(), issues: [],
    });
  };

  const selectCover = async (file: File) => {
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 5 * 1024 * 1024) {
      setError('Chọn ảnh JPEG, PNG hoặc WebP không quá 5 MB.');
      return;
    }
    const fileKey = `${owner}/${crypto.randomUUID()}`;
    try {
      await pendingCovers.put(fileKey, file);
      const value = current.current;
      if (!value) return;
      if (value.coverPending) void pendingCovers.delete(value.coverPending).catch(() => undefined);
      remember({ ...value, coverPending: fileKey, dirty: true, editedAt: new Date().toISOString(), issues: [] });
      setError('');
      setCoverUploadFailed(false);
    } catch {
      setError('Không lưu được ảnh bìa trên máy. Hãy kiểm tra dung lượng trình duyệt.');
    }
  };

  const resolveConflict = (keepLocal: boolean) => {
    if (!conflict || !current.current) return;
    const local = current.current;
    pendingConflict.current = false;
    setConflict(undefined);
    if (keepLocal) {
      remember({ ...local, document: { ...local.document, version: conflict.version }, status: conflict.status, dirty: true });
      void save();
    } else {
      if (local.coverPending) void pendingCovers.delete(local.coverPending).catch(() => undefined);
      remember(fromServer(local.key, conflict));
    }
  };

  return {
    draft, options, save, edit, selectCover, saving, offline, error, storageError, conflict, resolveConflict,
    coverUploadFailed,
    cover: coverPreview && coverPreview.key === draft?.coverPending ? coverPreview.url : draft?.coverImageUrl,
  };
}
