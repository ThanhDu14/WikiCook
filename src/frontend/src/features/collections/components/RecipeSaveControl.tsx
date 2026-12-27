import { useContext, useEffect, useRef } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { BookmarkIcon } from '@/app/navIcons';
import { Icon } from '@/shared/ui/Icon';
import { useRecipeSave } from '../hooks/useRecipeSave';
import { strings } from '../strings.vi';
import { SaveOverlays } from './SaveOverlays';

/**
 * The save block of the recipe detail page (US1-1, US1-7, US2): the save button, the line "Đã lưu · trong N bộ sưu tập" and
 * "Lưu vào bộ sưu tập". The page owner mounts it once: `<RecipeSaveControl recipeId={id} />` (research TA-4).
 */
export function RecipeSaveControl({ recipeId, onSaved }: { recipeId: number; onSaved?: () => void }) {
  const auth = useContext(AuthContext);
  if (!auth) return null;
  return <ControlInner recipeId={recipeId} onSaved={onSaved} />;
}

function ControlInner({ recipeId, onSaved }: { recipeId: number; onSaved?: () => void }) {
  const save = useRecipeSave(recipeId);
  // tells the page once the recipe goes from not saved to saved (not on the first load of an already saved one)
  const was = useRef<boolean | null>(null);
  useEffect(() => {
    if (!save.status) return;
    if (was.current === false && save.saved) onSaved?.();
    was.current = save.saved;
  }, [save.status, save.saved, onSaved]);
  const label = save.saved ? strings.save.saved : strings.save.save;
  return (
    <div className="flex flex-wrap items-center gap-ds-3" data-testid="recipe-save-control">
      <button
        type="button"
        className={`wk-btn ${save.saved ? 'wk-btn--secondary' : 'wk-btn--primary'}`}
        aria-pressed={save.saved}
        disabled={save.busy}
        onClick={() => void save.toggle()}
        style={{ minHeight: 44 }}
      >
        <BookmarkIcon size={24} />
        {label}
      </button>
      {save.signedIn && (
        <button type="button" className="wk-btn wk-btn--ghost" onClick={save.openDialog}>
          <Icon name="plus" />
          {strings.save.saveToCollection}
        </button>
      )}
      {save.saved && (
        <span className="wk-muted" data-testid="saved-line">
          {strings.save.saved}
          {save.collectionCount > 0 && ` ${strings.save.inCollections(save.collectionCount)}`}
        </span>
      )}
      <SaveOverlays recipeId={recipeId} save={save} />
    </div>
  );
}
