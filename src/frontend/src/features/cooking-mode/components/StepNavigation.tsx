import React, { useEffect } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { COOKING_VI } from '../i18n/vi';

export interface StepNavigationProps {
  currentStepIndex: number;
  totalSteps: number;
  onNext: () => void;
  onPrev: () => void;
  onFinish?: () => void;
  hasActiveAlarm?: boolean;
  onSilenceAlarm?: () => void;
}

export function StepNavigation({
  currentStepIndex,
  totalSteps,
  onNext,
  onPrev,
  onFinish,
  hasActiveAlarm = false,
  onSilenceAlarm,
}: StepNavigationProps): React.ReactElement {
  const isFirstStep = currentStepIndex <= 0;
  const isLastStep = currentStepIndex >= totalSteps - 1;

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      const interactiveSelector =
        'button, a[href], area[href], input, textarea, select, summary, audio[controls], video[controls], [contenteditable]:not([contenteditable="false"]), [tabindex]:not([tabindex="-1"]), [role]:not([role="presentation"]):not([role="none"])';
      const isInteractive = (target: EventTarget | null) =>
        target instanceof Element && Boolean(target.closest(interactiveSelector));

      if (
        e.defaultPrevented ||
        document.querySelector('dialog[open], [aria-modal="true"]') ||
        isInteractive(e.target) ||
        isInteractive(document.activeElement)
      ) return;

      // FR-008 & FR-014: Spacebar priority silences active alarm without advancing step
      if (e.key === ' ' && hasActiveAlarm && onSilenceAlarm) {
        e.preventDefault();
        onSilenceAlarm();
        return;
      }

      if (e.key === ' ' || e.key === 'ArrowRight') {
        e.preventDefault();
        if (!isLastStep) {
          onNext();
        }
      } else if (e.key === 'ArrowLeft') {
        e.preventDefault();
        if (!isFirstStep) {
          onPrev();
        }
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [currentStepIndex, isFirstStep, isLastStep, onNext, onPrev, onFinish, hasActiveAlarm, onSilenceAlarm]);

  return (
    <nav aria-label="Điều hướng bước nấu ăn" className="wk-cook__nav">
      <button
        type="button"
        disabled={isFirstStep}
        onClick={onPrev}
        aria-label={COOKING_VI.prevStep}
        className="wk-btn wk-btn--secondary min-h-[64px] min-w-[64px]"
      >
        <Icon name="chevronLeft" size={24} />
        <span>{COOKING_VI.prevShort}</span>
      </button>
      {isLastStep ? (
        <button
          type="button"
          onClick={onFinish}
          aria-label={COOKING_VI.finishCooking}
          className="wk-btn wk-btn--primary min-h-[64px] min-w-[64px]"
        >
          <Icon name="check" size={24} />
          <span>{COOKING_VI.finishShort}</span>
        </button>
      ) : (
        <button
          type="button"
          onClick={onNext}
          aria-label={COOKING_VI.nextStep}
          className="wk-btn wk-btn--primary min-h-[64px] min-w-[64px]"
        >
          <span>{COOKING_VI.nextStep}</span>
          <Icon name="chevronRight" size={24} />
        </button>
      )}
    </nav>
  );
}
