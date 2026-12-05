import { useCallback, useEffect, useRef, useState, useSyncExternalStore } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useContext } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { loginPathFor } from '@/shared/api/safeRedirect';
import { collectionsApi } from '../api/collectionsApi';
import { isOfflineError, messageFor } from '../lib/problem';
import { getStatus, requestStatus, setStatus, subscribe } from '../lib/savedStore';
import { strings } from '../strings.vi';
import type { SavedStatus, UnsaveSnapshot } from '../types';

/** A short message at the bottom, with an optional action (Undo, "Thêm vào bộ sưu tập"). */
export interface Notice {
  text: string;
  actionLabel?: string;
  onAction?: () => void;
  error?: boolean;
}

const UNDO_MS = 5000;
const SAVE_PARAM = 'saveRecipe';

/**
 * Everything one save button needs (US1): the state from the shared store, the tap with optimistic change and rollback
 * (FR-007), the confirmation before unsaving a recipe that is in collections (FR-006), Undo for 5 seconds (FR-008), the
 * guest detour through sign-in (FR-004) and the offline refusal (FR-024).
 */
export function useRecipeSave(recipeId: number) {
  const auth = useContext(AuthContext);
  const signedIn = auth?.status === 'authenticated';
  const navigate = useNavigate();
  const location = useLocation();

  const status = useSyncExternalStore(subscribe, () => getStatus(recipeId));
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState<Notice | null>(null);
  const [confirming, setConfirming] = useState(false);
  const [dialogOpen, setDialogOpen] = useState(false);
  const timer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const busyRef = useRef(false);

  useEffect(() => {
    if (signedIn) requestStatus(recipeId);
  }, [signedIn, recipeId]);

  const clearTimer = () => {
    if (timer.current) clearTimeout(timer.current);
    timer.current = null;
  };
  useEffect(() => clearTimer, []);

  const show = useCallback((next: Notice | null, ms = UNDO_MS) => {
    clearTimer();
    setNotice(next);
    if (next) timer.current = setTimeout(() => setNotice(null), ms);
  }, []);

  const fail = useCallback(
    (error: unknown) => {
      show({ text: messageFor(error), error: true }, 6000);
    },
    [show],
  );

  const openDialog = useCallback(() => {
    if (!signedIn) return;
    if (!navigator.onLine) {
      fail(new TypeError('offline'));
      return;
    }
    setNotice(null);
    setDialogOpen(true);
  }, [signedIn, fail]);

  const doSave = useCallback(async () => {
    const before = getStatus(recipeId) ?? { recipeId, saved: false, collectionIds: [] };
    setStatus({ ...before, saved: true });
    try {
      const next = await collectionsApi.save(recipeId);
      setStatus(next);
      show({ text: strings.save.savedToast, actionLabel: strings.save.addToCollection, onAction: openDialog }, 6000);
    } catch (error) {
      setStatus(before);
      fail(error);
    }
  }, [recipeId, show, fail, openDialog]);

  const undo = useCallback(
    async (snapshot: UnsaveSnapshot) => {
      setNotice(null);
      try {
        setStatus(await collectionsApi.restore(snapshot));
        show({ text: strings.save.restored }, 3000);
      } catch (error) {
        fail(error);
      }
    },
    [show, fail],
  );

  const doUnsave = useCallback(async () => {
    const before = getStatus(recipeId) ?? { recipeId, saved: true, collectionIds: [] };
    setStatus({ recipeId, saved: false, collectionIds: [] });
    try {
      const snapshot = await collectionsApi.unsave(recipeId);
      show({ text: strings.save.unsavedToast, actionLabel: strings.save.undo, onAction: () => void undo(snapshot) });
    } catch (error) {
      setStatus(before);
      fail(error);
    }
  }, [recipeId, show, fail, undo]);

  /** The tap on the icon. */
  const toggle = useCallback(async () => {
    if (!signedIn) {
      // FR-004: sign in, come back to this page, and the save is repeated once (see `useResumeSave`)
      const params = new URLSearchParams(location.search);
      params.set(SAVE_PARAM, String(recipeId));
      navigate(loginPathFor(location.pathname, `?${params.toString()}`));
      return;
    }
    if (busyRef.current) return; // a double tap makes one request (FR-023)
    if (!navigator.onLine) {
      fail(new TypeError('offline'));
      return;
    }
    const current: SavedStatus | undefined = getStatus(recipeId);
    if (current?.saved && current.collectionIds.length > 0) {
      setConfirming(true);
      return;
    }
    busyRef.current = true;
    setBusy(true);
    try {
      await (current?.saved ? doUnsave() : doSave());
    } finally {
      busyRef.current = false;
      setBusy(false);
    }
  }, [signedIn, recipeId, location, navigate, fail, doSave, doUnsave]);

  const confirmUnsave = useCallback(async () => {
    setConfirming(false);
    busyRef.current = true;
    setBusy(true);
    try {
      await doUnsave();
    } finally {
      busyRef.current = false;
      setBusy(false);
    }
  }, [doUnsave]);

  /** After the dialog stored the choices. */
  const applied = useCallback(
    (next: SavedStatus, count: number) => {
      setStatus(next);
      setDialogOpen(false);
      show({ text: strings.dialog.added(count) }, 4000);
    },
    [show],
  );

  /** Back from sign-in with `?saveRecipe=<id>`: save once and remove the parameter (US1-6). */
  const resumed = useRef(false);
  useEffect(() => {
    if (!signedIn || resumed.current) return;
    const params = new URLSearchParams(location.search);
    if (params.get(SAVE_PARAM) !== String(recipeId)) return;
    resumed.current = true;
    params.delete(SAVE_PARAM);
    const search = params.toString();
    navigate({ pathname: location.pathname, search: search ? `?${search}` : '' }, { replace: true });
    void Promise.resolve().then(doSave);
  }, [signedIn, recipeId, location, navigate, doSave]);

  return {
    signedIn,
    status,
    saved: status?.saved ?? false,
    collectionCount: status?.collectionIds.length ?? 0,
    busy,
    notice,
    dismissNotice: () => show(null),
    confirming,
    cancelConfirm: () => setConfirming(false),
    confirmUnsave,
    dialogOpen,
    openDialog,
    closeDialog: () => setDialogOpen(false),
    applied,
    toggle,
    isOffline: isOfflineError,
  };
}

export type RecipeSave = ReturnType<typeof useRecipeSave>;
