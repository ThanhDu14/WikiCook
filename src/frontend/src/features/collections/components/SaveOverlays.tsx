import { useId } from 'react';
import type { RecipeSave } from '../hooks/useRecipeSave';
import { strings } from '../strings.vi';
import { Modal } from './Modal';
import { SaveToCollectionDialog } from './SaveToCollectionDialog';
import { Toast } from './Toast';

/** The notice (with Undo), the confirmation before unsaving and the collection dialog of one save button. */
export function SaveOverlays({ recipeId, save }: { recipeId: number; save: RecipeSave }) {
  const confirmId = useId();
  const { notice } = save;
  return (
    <>
      {notice && (
        <Toast
          text={notice.text}
          actionLabel={notice.actionLabel}
          onAction={notice.onAction}
          error={notice.error}
          onClose={save.dismissNotice}
        />
      )}
      {save.confirming && (
        <Modal titleId={confirmId} title={strings.save.confirmTitle} role="alertdialog" onClose={save.cancelConfirm}>
          <p>{strings.save.confirmBody(save.collectionCount)}</p>
          <div className="wk-dialog__actions">
            <button type="button" className="wk-btn wk-btn--secondary" onClick={save.cancelConfirm}>
              {strings.save.cancel}
            </button>
            <button type="button" className="wk-btn wk-btn--danger" onClick={() => void save.confirmUnsave()}>
              {strings.save.confirmYes}
            </button>
          </div>
        </Modal>
      )}
      {save.dialogOpen && (
        <SaveToCollectionDialog recipeId={recipeId} onClose={save.closeDialog} onApplied={save.applied} />
      )}
    </>
  );
}
