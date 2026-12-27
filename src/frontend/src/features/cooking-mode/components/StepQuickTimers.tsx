import React from 'react';
import { Icon } from '@/shared/ui/Icon';
import type { InstructionStep } from '../domain/sessionModel';
import { resolveStepDurations } from '../domain/durationParser';

export interface StepQuickTimersProps {
  step: InstructionStep;
  onStartQuickTimer: (seconds: number, label: string) => void;
}

function formatDurationChip(seconds: number): string {
  const hrs = Math.floor(seconds / 3600);
  const mins = Math.floor((seconds % 3600) / 60);
  const secs = seconds % 60;

  if (hrs > 0 && mins > 0) return `${hrs} giờ ${mins} phút`;
  if (hrs > 0) return `${hrs} giờ`;
  if (mins > 0 && secs > 0) return `${mins} phút ${secs} giây`;
  if (mins > 0) return `${mins} phút`;
  return `${secs} giây`;
}

export function StepQuickTimers({
  step,
  onStartQuickTimer,
}: StepQuickTimersProps): React.ReactElement | null {
  const resolved = resolveStepDurations(step.timerSeconds, step.instructionText);
  const allCandidates = [
    ...(resolved.primary ? [resolved.primary] : []),
    ...resolved.alternatives,
  ];

  if (allCandidates.length === 0) return null;

  return (
    <>
      {allCandidates.map((cand, idx) => (
        <React.Fragment key={idx}>
          <button type="button" onClick={() => onStartQuickTimer(cand.seconds, cand.label)} className="wk-chip">
            <Icon name="clock" />
            <span>{formatDurationChip(cand.seconds)}</span>
          </button>
          {cand.lowerSeconds && (
            <button type="button" onClick={() => onStartQuickTimer(cand.lowerSeconds!, cand.label)} className="wk-chip">
              <Icon name="clock" />
              <span>{formatDurationChip(cand.lowerSeconds)}</span>
            </button>
          )}
        </React.Fragment>
      ))}
    </>
  );
}
