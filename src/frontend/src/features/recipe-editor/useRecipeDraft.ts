import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError } from '@/shared/api/client';
import { recipeEditorApi } from './api';
import { draftInput, emptyDraft, fromRecipeDraft, withRowKeys } from './lib/draftDocument';
import type { DraftInput, EditorOptions, Issue, RecipeDraft } from './model';
import { checkpoint, pendingCovers, recoverDrafts, removeDraft } from './recovery';
import type { RecoveryDraft } from './recovery';

const SAVE_INTERVAL = 30_000;
const OPTIONS_KEY = 'wikicook:recipe-editor-options';
const blankOptions: EditorOptions = { cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] };

function previousOptions(): EditorOptions {
  try { return JSON.parse(localStorage.getItem(OPTIONS_KEY) ?? 'null') ?? blankOptions; }
  catch { return blankOptions; }
}

function fromServer(key: string, value: RecipeDraft, previous?: DraftInput): RecoveryDraft {
  const { id, status, coverImageUrl, issues, updatedAt, lastMessage } = value;
  return { key, id, status, document: withRowKeys(fromRecipeDraft(value), previous), dirty: false, coverImageUrl, savedAt: updatedAt, issues, lastMessage };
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
  const alive = useRef(true);
  useEffect(() => { alive.current = true; return () => { alive.current = false; }; }, []);
  const blocked = useRef(false);
  const [paused, setPaused] = useState(false);
  const [locked, setLocked] = useState(false);
  const pause = useCallback(() => { blocked.current = true; setPaused(true); }, []);
  const [options, setOptions] = useState(previousOptions);
  const [saving, setSaving] = useState(false);
  const [offline, setOffline] = useState(!navigator.onLine);
  const [error, setError] = useState('');
  const [storageError, setStorageError] = useState(false);
  const [coverUploadFailed, setCoverUploadFailed] = useState(false);
  const [conflict, setConflict] = useState<RecipeDraft>();
  const pendingConflict = useRef(false);
  const [recovering, setRecovering] = useState(Boolean(draft?.dirty && draft.id != null));
  const pendingRecovery = useRef(recovering);
  const [recovery, setRecovery] = useState<RecipeDraft>();
  const [recoveryAttempt, setRecoveryAttempt] = useState(0);
  const retryRecovery = useCallback(() => setRecoveryAttempt(attempt => attempt + 1), []);
  const [coverPreview, setCoverPreview] = useState<{ key: string; url: string }>();

  const remember = useCallback((value: RecoveryDraft) => {
    if (!alive.current) return;
    current.current = value;
    setDraft(value);
    try {
      if (['DRAFT', 'REVISION_REQUESTED'].includes(value.status)) checkpoint(owner, value);
      else void removeDraft(owner, value.key, value.id).catch(() => setStorageError(true));
      setStorageError(false);
    } catch {
      setStorageError(true);
    }
  }, [owner]);

  const refresh = useCallback(async () => {
    const id = current.current?.id ?? recipeId;
    if (id == null) return;
    const value = await recipeEditorApi.get(id);
    if (!alive.current) return;
    remember(fromServer(current.current?.key ?? key, value));
    setLocked(false);
    return value;
  }, [key, recipeId, remember]);

  useEffect(() => {
    if (!authenticated) return;
    let ignore = false;
    void recipeEditorApi.options().then(value => {
      if (ignore) return;
      setOptions(value);
      try { localStorage.setItem(OPTIONS_KEY, JSON.stringify(value)); } catch { /* the live options remain usable */ }
    }).catch(() => { if (!ignore && navigator.onLine && !previousOptions().units.length) setError('Không tải được danh mục. Hãy mở lại khi có kết nối.'); });
    const serverId = recipeId ?? current.current?.id;
    if (serverId != null) {
      const beforeFetch = current.current;
      void recipeEditorApi.get(serverId).then(value => {
        if (ignore) return;
        if (pendingRecovery.current) {
          setError('');
          if (['DRAFT', 'REVISION_REQUESTED'].includes(value.status)) {
            // Never let a device clock or an automatic PUT silently choose a dirty checkpoint.
            setRecovery(value);
          } else {
            pendingRecovery.current = false;
            setRecovering(false);
            remember(fromServer(current.current?.key ?? key, value));
          }
          return;
        }
        if (current.current !== beforeFetch || current.current?.dirty || busy.current) return;
        if (current.current?.document.version === value.version && current.current.status === value.status && current.current.savedAt === value.updatedAt) return;
        remember(fromServer(current.current?.key ?? key, value));
      }).catch(cause => {
        if (ignore) return;
        if (cause instanceof ApiError && cause.problem.code === 'NOT_FOUND') {
          pendingRecovery.current = false;
          setRecovering(false);
          setRecovery(undefined);
          void removeDraft(owner, current.current?.key ?? key, serverId).catch(() => setStorageError(true));
          current.current = null; setDraft(null); setError('Công thức không còn tồn tại hoặc bạn không có quyền mở.');
        } else if (pendingRecovery.current) {
          setError('Không thể đối chiếu bản nháp với máy chủ. Dữ liệu vẫn được giữ trên máy này; hãy kết nối hoặc đăng nhập lại rồi thử lại.');
        } else if (!current.current) setError('Không mở được công thức này.');
      });
    }
    return () => { ignore = true; };
  }, [authenticated, key, owner, recipeId, recoveryAttempt, remember]);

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
    if (!initial || busy.current || pendingConflict.current || pendingRecovery.current) return;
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
    let uploadedDocument: DraftInput | undefined;
    let uploadKey: string | undefined;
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
          uploadedDocument = afterSave.document;
          uploadKey = snapshot.coverPending;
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
        await removeDraft(owner, snapshot.key, id).catch(() => setStorageError(true));
      } else if (submit) {
        setError('Bản nháp vừa thay đổi. Hãy kiểm tra lại trước khi gửi.');
      }
    } catch (cause) {
      if (!alive.current) return;
      const problem = cause instanceof ApiError ? cause.problem : undefined;
      const code = typeof problem?.code === 'string' ? problem.code : '';
      const transient = !(cause instanceof ApiError) || cause.status >= 500;
      setCoverUploadFailed(uploadingCover && transient && Boolean(current.current?.coverPending));
      if (code === 'VERSION_CONFLICT' && problem?.current) {
        pendingConflict.current = true;
        setConflict(problem.current as RecipeDraft);
      } else {
        if (cause instanceof ApiError && cause.status >= 400 && cause.status < 500 && cause.status !== 401) pause();
        if (Array.isArray(problem?.issues) && current.current) remember({ ...current.current, issues: problem.issues as Issue[] });
        if (code === 'NOT_EDITABLE' || code === 'INVALID_TRANSITION') {
          setLocked(true);
          try { await refresh(); } catch { /* Keep the form locked until an explicit reload succeeds. */ }
        }
        if (code === 'NOT_FOUND') {
          await removeDraft(owner, initial.key, current.current?.id).catch(() => setStorageError(true));
          current.current = null; setDraft(null);
        }
        if (uploadingCover && ['FILE_TOO_LARGE', 'UNSUPPORTED_MEDIA_TYPE'].includes(code) && uploadKey) {
          await pendingCovers.delete(uploadKey).catch(() => setStorageError(true));
          const latest = current.current;
          if (latest?.coverPending === uploadKey) remember({ ...latest, coverPending: undefined, dirty: latest.document !== uploadedDocument });
        }
        const messages: Record<string, string> = {
          VALIDATION_ERROR: 'Bản nháp được giữ trên máy này. Sửa các mục được đánh dấu để tiếp tục đồng bộ.',
          INCOMPLETE: 'Cần bổ sung các mục được đánh dấu trước khi gửi duyệt.',
          NOT_EDITABLE: 'Công thức đã đổi trạng thái và hiện không thể chỉnh sửa. Hãy kiểm tra trạng thái mới nhất trên máy chủ.',
          INVALID_TRANSITION: 'Không thể thực hiện thao tác ở trạng thái hiện tại. Hãy kiểm tra trạng thái công thức.',
          DRAFT_LIMIT: 'Bạn đã có 20 bản nháp. Hãy hoàn tất hoặc xóa bớt trước khi tạo thêm.',
          SUBMIT_LIMIT: 'Bạn đã đạt giới hạn 10 lần gửi trong 24 giờ.' + (typeof problem?.retryAt === 'string' ? ` Có thể gửi lại lúc ${new Date(problem.retryAt).toLocaleString('vi-VN')}.` : ''),
          FILE_TOO_LARGE: 'Ảnh vượt quá 5 MB. Tệp bị từ chối đã được bỏ; hãy chọn ảnh nhỏ hơn.',
          UNSUPPORTED_MEDIA_TYPE: 'Máy chủ từ chối định dạng ảnh. Hãy chọn ảnh JPEG, PNG hoặc WebP khác.',
          NOT_FOUND: 'Công thức không còn tồn tại hoặc bạn không có quyền mở.',
          EMAIL_NOT_VERIFIED: 'Xác minh email trước khi gửi duyệt. Bản nháp vẫn được giữ.',
        };
        setError(messages[code] ?? (uploadingCover && transient
          ? 'Tải ảnh bìa thất bại. Ảnh vẫn được giữ trên máy này; hãy thử tải lại.'
          : 'Chưa đồng bộ được. Hãy thử lại sau khi kết nối hoặc đăng nhập lại.'));
      }
    } finally {
      busy.current = false;
      setSaving(false);
    }
  }, [authenticated, owner, pause, refresh, remember]);

  const unsynced = Boolean(draft?.dirty);
  useEffect(() => {
    if (!authenticated || !unsynced || offline || paused || recovering) return;
    const timer = window.setInterval(() => void save(), SAVE_INTERVAL);
    return () => window.clearInterval(timer);
  }, [authenticated, offline, paused, recovering, save, unsynced]);

  useEffect(() => {
    const online = () => {
      setOffline(false);
      if (pendingRecovery.current) {
        if (!recovery) retryRecovery();
      } else if (current.current?.dirty && !blocked.current) void save();
    };
    const disconnected = () => setOffline(true);
    window.addEventListener('online', online);
    window.addEventListener('offline', disconnected);
    // Retry after reauthentication or after opening a locally saved draft.
    if (current.current?.dirty && navigator.onLine && !blocked.current) void save();
    return () => {
      window.removeEventListener('online', online);
      window.removeEventListener('offline', disconnected);
    };
  }, [recovery, retryRecovery, save]);

  const edit = (update: (value: DraftInput) => DraftInput) => {
    const value = current.current;
    if (locked || !alive.current) return;
    blocked.current = false; setPaused(false);
    if (!pendingRecovery.current) setError('');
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
      if (!value || !alive.current) { await pendingCovers.delete(fileKey); return; }
      if (value.coverPending) void pendingCovers.delete(value.coverPending).catch(() => undefined);
      remember({ ...value, coverPending: fileKey, dirty: true, editedAt: new Date().toISOString(), issues: [] });
      if (!pendingRecovery.current) setError('');
      setCoverUploadFailed(false);
      blocked.current = false; setPaused(false);
    } catch {
      setError('Không lưu được ảnh bìa trên máy. Hãy kiểm tra dung lượng trình duyệt.');
    }
  };

  const withdraw = async () => {
    const value = current.current;
    if (!value?.id || busy.current) return;
    busy.current = true; setSaving(true); setError('');
    try {
      const next = await recipeEditorApi.withdraw(value.id);
      remember(fromServer(value.key, next));
      await removeDraft(owner, value.key, value.id).catch(() => setStorageError(true));
      blocked.current = false; setPaused(false); setLocked(false);
    } catch (cause) {
      setError(cause instanceof ApiError && cause.problem.code === 'NOT_FOUND'
        ? 'Công thức không còn tồn tại.' : 'Không rút lại được công thức. Hãy tải lại trạng thái rồi thử lại.');
    } finally { busy.current = false; setSaving(false); }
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

  const resolveRecovery = (keepLocal: boolean) => {
    if (!recovery || !current.current) return;
    const local = current.current;
    pendingRecovery.current = false;
    setRecovering(false);
    setRecovery(undefined);
    setError('');
    if (keepLocal) {
      remember({ ...local, document: { ...local.document, version: recovery.version }, status: recovery.status, dirty: true });
      void save(); // A later remote change still returns 409; the server remains authoritative.
    } else {
      if (local.coverPending) void pendingCovers.delete(local.coverPending).catch(() => undefined);
      remember(fromServer(local.key, recovery));
    }
  };

  return {
    draft, options, save, edit, selectCover, saving, offline, error, storageError, conflict, resolveConflict,
    coverUploadFailed, paused, locked, refresh, withdraw,
    recovering, recovery, resolveRecovery, retryRecovery,
    cover: coverPreview && coverPreview.key === draft?.coverPending ? coverPreview.url : draft?.coverImageUrl,
  };
}
