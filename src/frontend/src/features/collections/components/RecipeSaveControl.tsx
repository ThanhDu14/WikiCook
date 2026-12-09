import { useContext } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { BookmarkIcon } from '@/app/navIcons';
import { useRecipeSave } from '../hooks/useRecipeSave';
import { strings } from '../strings.vi';
import { SaveOverlays } from './SaveOverlays';

/**
 * The save block of the recipe detail page (US1-1, US1-7, US2): the save button, the line "Đã lưu · trong N bộ sưu tập" and
 * "Lưu vào bộ sưu tập". The page owner mounts it once: `<RecipeSaveControl recipeId={id} />` (research TA-4).
 */
export function RecipeSaveControl({ recipeId }: { recipeId: number }) {
  const auth = useContext(AuthContext);
  if (!auth) return null;
  return <ControlInner recipeId={recipeId} />;
}

function ControlInner({ recipeId }: { recipeId: number }) {
  const save = useRecipeSave(recipeId);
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
