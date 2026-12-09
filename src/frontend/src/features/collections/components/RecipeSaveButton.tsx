import { useContext } from 'react';
import { AuthContext } from '@/features/auth/authContext';
import { BookmarkIcon } from '@/app/navIcons';
import { useRecipeSave } from '../hooks/useRecipeSave';
import { strings } from '../strings.vi';
import { SaveOverlays } from './SaveOverlays';

/**
 * The save icon of a recipe card (US1, FR-006): filled when saved, 44 x 44 px, announces its state to screen readers
 * (NFR-006). A guest sees it too: the tap sends them to sign-in and back (FR-004). Outside an `AuthProvider` (a card shown
 * in isolation) it renders nothing, so the shared card keeps working where 080 is not wired.
 */
export function RecipeSaveButton({ recipeId }: { recipeId: number }) {
  const auth = useContext(AuthContext);
  if (!auth) return null;
  return <SaveButtonInner recipeId={recipeId} />;
}

function SaveButtonInner({ recipeId }: { recipeId: number }) {
  const save = useRecipeSave(recipeId);
  const label = save.saved ? strings.save.saved : strings.save.save;
  return (
    <>
      <button
        type="button"
        className="wk-icon-btn"
        aria-pressed={save.saved}
        aria-label={label}
        title={save.signedIn ? label : strings.save.guestHint}
        disabled={save.busy}
        onClick={(event) => {
          event.preventDefault();
          event.stopPropagation();
          void save.toggle();
        }}
        style={{ minWidth: 44, minHeight: 44, color: save.saved ? 'var(--color-primary)' : undefined }}
      >
        <span className={save.saved ? '[&_svg]:fill-current' : ''} style={{ display: 'inline-flex' }} data-saved={save.saved ? 'true' : 'false'}>
          <BookmarkIcon size={24} />
        </span>
      </button>
      <SaveOverlays recipeId={recipeId} save={save} />
    </>
  );
}
