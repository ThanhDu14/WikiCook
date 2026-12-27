import { detailText } from '../strings.vi';
import { useEffect, useId, useState } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { useDialogKeyboard } from '@/shared/ui/useDialogKeyboard';
import { timerLabel } from '../lib/format';
import { isResultStep, resultParagraphs, splitDurations, stepBlocks, type StepBlock } from '../lib/stepText';
import type { RecipeStep } from '../types';

/** Characters a tip may have and still be shown open. */
const LONG_TIP = 220;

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
  const dialog = useDialogKeyboard(onClose);
  const total = photos.length;

  useEffect(() => {
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'ArrowRight') setIndex((i) => (i + 1) % total);
      else if (event.key === 'ArrowLeft') setIndex((i) => (i - 1 + total) % total);
    };
    document.addEventListener('keydown', onKey);
    document.body.style.overflow = 'hidden';
    return () => {
      document.removeEventListener('keydown', onKey);
      document.body.style.overflow = '';
    };
  }, [total]);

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
        <Icon name="close" size={24} />
      </button>
      {total > 1 && (
        <button
          type="button"
          className="wx-photoviewer__nav wx-photoviewer__nav--prev"
          onClick={() => setIndex((i) => (i - 1 + total) % total)}
          aria-label={detailText.prevPhoto}
        >
          <Icon name="chevronLeft" size={24} />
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
          <Icon name="chevronRight" size={24} />
        </button>
      )}
    </div>
  );
}

function StepSentence({ text }: { text: string }) {
  return <>{splitDurations(text).map((part, index) => (index % 2 ? <strong key={index} className="wx-step__time">{part}</strong> : part))}</>;
}

/** A tip apart from what to do; a long one is folded, so the step stays short to read. */
function StepTip({ tip }: { tip: Extract<StepBlock, { kind: 'tip' }> }) {
  const long = tip.lines.join(' ').length > LONG_TIP;
  return (
    <details className="wx-tip" open={!long}>
      <summary>
        <Icon name="tip" />
        <span>{tip.title ?? detailText.tip}</span>
        <Icon name="chevronDown" />
      </summary>
      <div className="wx-tip__body">
        {tip.lines.map((line, index) => {
          const way = /^(Cách \d+):\s*(.*)$/u.exec(line);
          return (
            <p key={index}>
              {way && <><strong>{way[1]}</strong>{' '}</>}
              <StepSentence text={way ? way[2] : line} />
            </p>
          );
        })}
      </div>
    </details>
  );
}

/** The text of "Thành phẩm": its first sentence and any advice; the rest opens with a button and is always printed. */
function ResultText({ content }: { content: string }) {
  const id = useId();
  const [open, setOpen] = useState(false);
  const paragraphs = resultParagraphs(stepBlocks(content));
  const folds = paragraphs.some((part) => Array.isArray(part) && part.some((sentence) => sentence.folded));
  return (
    <div className="wx-step__text">
      <div id={id} className="wx-step__result">
        {paragraphs.map((part, index) =>
          Array.isArray(part) ? (
            <p key={index} className="wx-step__more" hidden={!open && part.every((sentence) => sentence.folded)}>
              {part.map((sentence, at) => (
                <span key={at} className="wx-step__more" hidden={!open && sentence.folded}>
                  {at > 0 && ' '}
                  <StepSentence text={sentence.text} />
                </span>
              ))}
            </p>
          ) : (
            <StepTip key={index} tip={part} />
          ),
        )}
      </div>
      {folds && (
        <button type="button" className="wx-step__toggle wx-print-hide" aria-expanded={open} aria-controls={id} onClick={() => setOpen(!open)}>
          {open ? detailText.showLess : detailText.showMore}
          <span className="wx-chevron">
            <Icon name="chevronDown" />
          </span>
        </button>
      )}
    </div>
  );
}

/** "Các bước" of W-NU01: number, title, text, tips, timer, and the step's photos, which open full size on a click. */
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
          const isResult = isResultStep(step.title);
          return (
            <li key={step.position} className={isResult ? 'wx-step wx-step--result' : 'wx-step'}>
              <span className="wx-step__num" aria-hidden="true">
                {step.position}
              </span>
              <div className="wx-step__body">
                {step.title && <h3 className="wk-h3 wx-step__title">{step.title}</h3>}
                {step.content && isResult && <ResultText content={step.content} />}
                {step.content && !isResult && (
                  <div className="wx-step__text">
                    {stepBlocks(step.content).map((block, index) =>
                      block.kind === 'tip' ? <StepTip key={index} tip={block} /> : <p key={index}><StepSentence text={block.text} /></p>,
                    )}
                  </div>
                )}
                {step.timerSeconds != null && step.timerSeconds > 0 && (
                  <span className="wx-step__timer">
                    <Icon name="clock" />
                    <span>{timerLabel(step.timerSeconds)}</span>
                  </span>
                )}
              </div>
              {step.imageUrls.length > 0 && (
                <div className="wx-step__photos">
                  {step.imageUrls.map((url, index) => (
                    <StepImage key={url} photo={photos[first + index]} onOpen={() => setOpen(first + index)} />
                  ))}
                </div>
              )}
            </li>
          );
        })}
      </ol>
      {open !== null && <PhotoViewer photos={photos} start={open} onClose={() => setOpen(null)} />}
    </>
  );
}
