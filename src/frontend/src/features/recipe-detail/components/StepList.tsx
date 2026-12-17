import { detailText } from '../strings.vi';
import { useEffect, useRef, useState } from 'react';
import { timerLabel } from '../lib/format';
import type { RecipeStep } from '../types';

type Photo = { url: string; alt: string };

function StepImage({ photo, onOpen }: { photo: Photo; onOpen: () => void }) {
  const [failed, setFailed] = useState(false);
  if (failed) return null;
  return (
    <button type="button" className="wx-step__photo" onClick={onOpen} aria-label={detailText.openPhoto(photo.alt)}>
      <img src={photo.url} alt={photo.alt} loading="lazy" onError={() => setFailed(true)} />
    </button>
  );
}

/** Full-size viewer of the step photos: ← → move through every photo of the recipe, Esc or a click outside closes. */
function PhotoViewer({ photos, start, onClose }: { photos: Photo[]; start: number; onClose: () => void }) {
  const [index, setIndex] = useState(start);
  const dialog = useRef<HTMLDivElement>(null);
  const total = photos.length;

  useEffect(() => {
    const previous = document.activeElement as HTMLElement | null;
    dialog.current?.focus();
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape') onClose();
      else if (event.key === 'ArrowRight') setIndex((i) => (i + 1) % total);
      else if (event.key === 'ArrowLeft') setIndex((i) => (i - 1 + total) % total);
    };
    document.addEventListener('keydown', onKey);
    document.body.style.overflow = 'hidden';
    return () => {
      document.removeEventListener('keydown', onKey);
      document.body.style.overflow = '';
      previous?.focus?.();
    };
  }, [total, onClose]);

  const photo = photos[index];
  return (
    <div
      ref={dialog}
      className="wx-photoviewer"
      role="dialog"
      aria-modal="true"
      aria-label={photo.alt}
      tabIndex={-1}
    >
      <button type="button" className="wx-photoviewer__backdrop" onClick={onClose} aria-label={detailText.closePhoto} tabIndex={-1} />
      <button type="button" className="wx-photoviewer__close" onClick={onClose} aria-label={detailText.closePhoto}>
        ✕
      </button>
      {total > 1 && (
        <button
          type="button"
          className="wx-photoviewer__nav wx-photoviewer__nav--prev"
          onClick={() => setIndex((i) => (i - 1 + total) % total)}
          aria-label={detailText.prevPhoto}
        >
          ‹
        </button>
      )}
      <figure>
        <img src={photo.url} alt={photo.alt} />
        <figcaption>
          {photo.alt} · {index + 1}/{total}
        </figcaption>
      </figure>
      {total > 1 && (
        <button
          type="button"
          className="wx-photoviewer__nav wx-photoviewer__nav--next"
          onClick={() => setIndex((i) => (i + 1) % total)}
          aria-label={detailText.nextPhoto}
        >
          ›
        </button>
      )}
    </div>
  );
}

/** "Các bước" of W-NU01: number, title, text, timer chip, and the step's photos, which open full size on a click. */
export function StepList({ steps }: { steps: RecipeStep[] }) {
  const [open, setOpen] = useState<number | null>(null);
  const photos: Photo[] = steps.flatMap((step) =>
    step.imageUrls.map((url, index) => ({ url, alt: detailText.stepPhoto(step.position, index + 1) })),
  );
  // index in `photos` of the first photo of each step
  const firsts = steps.map((_, i) => steps.slice(0, i).reduce((n, step) => n + step.imageUrls.length, 0));
  return (
    <>
      <ol className="wx-steps">
        {steps.map((step, stepIndex) => {
          const first = firsts[stepIndex];
          return (
            <li key={step.position} className="wx-step">
              <span className="wx-step__num" aria-hidden="true">
                {step.position}
              </span>
              <div className="wx-step__body">
                {step.title && <h3 className="wk-h3 wx-step__title">{step.title}</h3>}
                {step.content && <p className="wx-step__text">{step.content}</p>}
                {step.timerSeconds != null && step.timerSeconds > 0 && (
                  <span className="wk-chip wx-step__timer">{`⏱ ${timerLabel(step.timerSeconds)}`}</span>
                )}
                {step.imageUrls.length > 0 && (
                  <div className="wx-step__photos">
                    {step.imageUrls.map((url, index) => (
                      <StepImage key={url} photo={photos[first + index]} onOpen={() => setOpen(first + index)} />
                    ))}
                  </div>
                )}
              </div>
            </li>
          );
        })}
      </ol>
      {open !== null && <PhotoViewer photos={photos} start={open} onClose={() => setOpen(null)} />}
    </>
  );
}
