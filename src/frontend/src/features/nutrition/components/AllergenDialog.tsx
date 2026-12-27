import { useState } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';
import { vi } from '../strings.vi';

interface Props {
  names: string[];
  title: string;
  coverImageUrl: string | null;
  onContinue: () => void;
  onBack: () => void;
}

/** Warns a signed-in reader, as soon as the recipe opens, that it holds allergens of their profile (FR-018). */
export function AllergenDialog({ names, title, coverImageUrl, onContinue, onBack }: Props) {
  const panel = useDialogKeyboard(onContinue);
  const [photoFailed, setPhotoFailed] = useState(false);
  const photo = coverImageUrl && !photoFailed;
  return (
    <div className="wx-overlay wx-print-hide" role="presentation">
      <div
        ref={panel}
        className="wk-dialog wx-allergen-dialog"
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="allergen-dialog-title"
        aria-describedby="allergen-dialog-body"
        tabIndex={-1}
      >
        {photo && <img className="wx-allergen-dialog__photo" src={coverImageUrl} alt="" onError={() => setPhotoFailed(true)} />}
        <div className="wx-allergen-dialog__content">
          <span className="wx-allergen-icon" data-over-photo={photo ? 'true' : undefined}>
            <Icon name="warning" size={32} />
          </span>
          <h2 id="allergen-dialog-title" className="wk-h2">
            {vi.allergenDialog.title}
          </h2>
          <div id="allergen-dialog-body" className="wx-allergen-dialog__body">
            <p className="wk-muted">{vi.allergenDialog.body(title)}</p>
            <ul className="wx-allergen-names">
              {names.map((name) => (
                <li key={name}>{name}</li>
              ))}
            </ul>
          </div>
          <div className="wx-allergen-dialog__actions">
            <button type="button" className="wk-btn wk-btn--primary" onClick={onBack}>
              {vi.allergenDialog.back}
            </button>
            <button type="button" className="wk-btn wk-btn--secondary" onClick={onContinue}>
              {vi.allergenDialog.continue}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
