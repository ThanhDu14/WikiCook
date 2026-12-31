import React, { useEffect, useLayoutEffect, useState, useRef } from 'react';
import { stepBlocks } from '@/features/recipe-detail/lib/stepText';
import { Icon, type IconName } from '@/shared/ui/Icon';
import { useCookingRuntime } from '../runtime/CookingRuntimeProvider';
import { COOKING_VI } from '../i18n/vi';
import { wakeLockAdapter, fullscreenAdapter, getAudioSynth } from '../adapters/browserCapabilities';
import { sharedAlarmCoordinator } from '../runtime/alarmCoordinator';
import { sharedSpeechAdapter, type VoiceCommand } from '../adapters/speechAdapter';
import { ExitSessionDialog } from './ExitSessionDialog';
import { StepNavigation } from './StepNavigation';
import { IngredientChecks } from './IngredientChecks';
import { IngredientDrawer } from './IngredientDrawer';
import { StepQuickTimers } from './StepQuickTimers';
import { TimerDrawer } from './TimerDrawer';
import { CustomTimerDialog } from './CustomTimerDialog';
import { parseVoiceTimer } from '../domain/voiceTimerParser';
import { ResumeSessionDialog } from './ResumeSessionDialog';
import type { RecipeSnapshot, StorageEnvelopeV1 } from '../domain/sessionModel';

export interface CookingViewProps {
  initialSnapshot?: RecipeSnapshot;
  onClose?: () => void;
  onFinish?: (recipeId: string) => void;
  onHandoffToReview?: (recipeId: string) => void;
  children?: React.ReactNode;
}

function Notice({ icon, id, onClose, children }: {
  icon: IconName;
  id?: string;
  onClose?: () => void;
  children: React.ReactNode;
}) {
  return (
    <div className="ck-notice" id={id} role="status">
      <Icon name={icon} />
      <p>{children}</p>
      {onClose && (
        <button type="button" onClick={onClose} aria-label="Đóng cảnh báo" className="wk-icon-btn wk-icon-btn--plain">
          <Icon name="close" />
        </button>
      )}
    </div>
  );
}

export function CookingView({
  initialSnapshot,
  onClose,
  onFinish,
  onHandoffToReview,
  children,
}: CookingViewProps): React.ReactElement {
  const {
    session,
    runtime,
    hasTabConflict,
    hasStorageWarning,
    hasClockJumpWarning,
    clearWarnings,
  } = useCookingRuntime();

  const [wakeLockSupported, setWakeLockSupported] = useState<boolean>(true);
  const [isExitDialogOpen, setIsExitDialogOpen] = useState<boolean>(false);
  const [isIngredientDrawerOpen, setIsIngredientDrawerOpen] = useState<boolean>(false);
  const [isCustomTimerDialogOpen, setIsCustomTimerDialogOpen] = useState<boolean>(false);
  const [voiceTimer, setVoiceTimer] = useState<{ durationSeconds: number; label: string } | null>(null);
  const voiceTimerRef = useRef<{ durationSeconds: number; label: string } | null>(null);
  const [voiceTimerNotice, setVoiceTimerNotice] = useState<string | null>(null);
  const [showCompletionBanner, setShowCompletionBanner] = useState<boolean>(false);
  const [micBlock, setMicBlock] = useState(() => sharedSpeechAdapter.micBlockReason);
  const [offline, setOffline] = useState(() => !navigator.onLine);
  useEffect(() => {
    const update = () => setOffline(!navigator.onLine);
    window.addEventListener('online', update);
    window.addEventListener('offline', update);
    return () => {
      window.removeEventListener('online', update);
      window.removeEventListener('offline', update);
    };
  }, []);
  const micNotice = micBlock ?? (offline ? COOKING_VI.voiceOfflineNotice : null);
  const [isListening, setIsListening] = useState<boolean>(false);
  const [voiceNotice, setVoiceNotice] = useState<string | null>(null);
  const [resumableEnvelope, setResumableEnvelope] = useState<StorageEnvelopeV1 | null>(null);
  const [isResumeDialogOpen, setIsResumeDialogOpen] = useState<boolean>(false);
  const [failedImages, setFailedImages] = useState<Record<string, boolean>>({});
  const voiceDialogGuard = useRef(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const headingRef = useRef<HTMLHeadingElement>(null);

  const hydratedRecipeRef = useRef<string | null>(null);
  // Hydration is scoped to each route entry, not the previous active recipe.
  useEffect(() => {
    if (initialSnapshot && hydratedRecipeRef.current !== initialSnapshot.recipeId) {
      hydratedRecipeRef.current = initialSnapshot.recipeId;
      setShowCompletionBanner(false);
      const existing = runtime.getSessions().find((item) => item.recipeId === initialSnapshot.recipeId && !item.isCompleted);
      if (existing) {
        runtime.selectSession(initialSnapshot.recipeId);
        return;
      }
      const check = runtime.checkResumableSession(initialSnapshot.recipeId);
      if (check.kind === 'RESUMABLE') {
        // Hydration synchronizes the dialog with the externally persisted session.
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setResumableEnvelope(check.value);
        setIsResumeDialogOpen(true);
      } else {
        runtime.startSession(initialSnapshot);
      }
    }
  }, [initialSnapshot, runtime, session]);

  const primeAudio = () => {
    void getAudioSynth().unlock().then((ok) => {
      if (!ok) setVoiceNotice('Âm thanh chưa được bật. Chạm nút hẹn giờ để thử lại; cảnh báo trực quan vẫn hoạt động.');
    });
  };

  const handleResumeConfirmed = () => {
    primeAudio();
    if (resumableEnvelope) {
      runtime.resumeSession(resumableEnvelope);
      setIsResumeDialogOpen(false);
      setResumableEnvelope(null);
    }
  };

  const handleStartOverConfirmed = () => {
    if (initialSnapshot) {
      runtime.startSession(initialSnapshot);
      setIsResumeDialogOpen(false);
      setResumableEnvelope(null);
    }
  };

  const sessionRef = useRef(session);
  useLayoutEffect(() => { sessionRef.current = session; }, [session]);
  const theme = session?.preferences.theme ?? 'LIGHT';
  const isHighContrast = theme === 'HIGH_CONTRAST_DARK';

  const handleVoiceCommand = (cmd: VoiceCommand, transcript: string) => {
    if (cmd !== 'SILENCE_ALARM' && cmd !== 'START_TIMER' && (voiceDialogGuard.current || document.querySelector('[role="dialog"]') || isIngredientDrawerOpen)) return;
    switch (cmd) {
      case 'NEXT_STEP':
        runtime.nextStep();
        break;
      case 'PREV_STEP':
        runtime.prevStep();
        break;
      case 'READ_STEP': {
        const active = sessionRef.current;
        const step = active?.snapshot.steps[active.currentStepIndex];
        if (step) {
          sharedSpeechAdapter.speakStep(step.instructionText);
        }
        break;
      }
      case 'OPEN_TIMER': {
        voiceDialogGuard.current = true;
        const parsed = parseVoiceTimer(transcript);
        voiceTimerRef.current = parsed;
        setVoiceTimer(parsed);
        const bare = /^(?:(?:đặt|bật)\s+)?hẹn giờ\s*$/i.test(transcript.trim());
        setVoiceTimerNotice(parsed ? 'Kiểm tra thời gian và nhãn, sau đó nhấn Bắt đầu để xác nhận.' : bare ? null : 'Không xác định được thời gian. Vui lòng nhập thủ công.');
        setIsCustomTimerDialogOpen(true);
        break;
      }
      case 'START_TIMER': {
        const pending = voiceTimerRef.current;
        if (!pending || pending.durationSeconds <= 0 || pending.durationSeconds > 86400) return;
        const active = sessionRef.current;
        const stepNumber = active?.snapshot.steps[active.currentStepIndex]?.stepNumber ?? 1;
        voiceTimerRef.current = null;
        setVoiceTimer(null);
        setVoiceTimerNotice(null);
        voiceDialogGuard.current = false;
        setIsCustomTimerDialogOpen(false);
        primeAudio();
        runtime.addTimer(pending.label || 'Hẹn giờ tùy chỉnh', pending.durationSeconds, stepNumber);
        break;
      }
      case 'SILENCE_ALARM': {
        sessionRef.current?.timers.forEach((t) => {
          if (t.status === 'EXPIRED' && t.acknowledgedAt === null) {
            runtime.acknowledgeTimer(t.timerId);
          }
        });
        sharedAlarmCoordinator.stopAlarmLoop();
        break;
      }
      case 'UNKNOWN':
        setVoiceNotice(COOKING_VI.unrecognizedCommand);
        setTimeout(() => setVoiceNotice(null), 3000);
        break;
    }
  };

  const toggleVoiceListening = () => {
    if (isListening) {
      sharedSpeechAdapter.stopListening();
      setIsListening(false);
    } else {
      const ok = sharedSpeechAdapter.startListening({
        onCommand: (cmd, transcript) => handleVoiceCommand(cmd, transcript),
        onOffline: (msg) => {
          setVoiceNotice(msg);
          setTimeout(() => setVoiceNotice(null), 4000);
        },
        onIdleTimeout: () => setIsListening(false),
        onStopped: () => setIsListening(false),
        onError: (message) => {
          setMicBlock(sharedSpeechAdapter.micBlockReason);
          setVoiceNotice(sharedSpeechAdapter.micBlockReason ? null : message);
          setIsListening(false);
        },
        onUnsupportedTts: () => {
          setVoiceNotice('Trình duyệt không hỗ trợ đọc tiếng Việt.');
          setTimeout(() => setVoiceNotice(null), 4000);
        },
      });
      setIsListening(ok);
    }
  };

  // Request Wake Lock on mount and re-acquire when tab regains visibility (FR-003, FR-004)
  useEffect(() => {
    let isMounted = true;
    const supported = wakeLockAdapter.isSupported();
    // Reflect the browser capability checked during wake-lock setup.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setWakeLockSupported(supported);
    const unsubscribeWakeLock = wakeLockAdapter.subscribe((active) => {
      if (isMounted) {
        if (!active) setWakeLockSupported(false);
      }
    });

    const acquireWakeLock = () => {
      if (!wakeLockAdapter.isSupported()) return;
      wakeLockAdapter.request().then((lock) => {
        if (isMounted) {
          setWakeLockSupported(!!lock);
        }
      });
    };

    if (supported) {
      acquireWakeLock();
    }

    const handleVisibilityChange = () => {
      if (typeof document !== 'undefined' && document.visibilityState === 'visible') {
        acquireWakeLock();
      }
    };

    if (typeof document !== 'undefined') {
      document.addEventListener('visibilitychange', handleVisibilityChange);
    }

    return () => {
      isMounted = false;
      unsubscribeWakeLock();
      if (typeof document !== 'undefined') {
        document.removeEventListener('visibilitychange', handleVisibilityChange);
      }
      wakeLockAdapter.release();
    };
  }, []);

  // Recognition must not retain microphone ownership after leaving the cooking view.
  useEffect(() => () => { sharedSpeechAdapter.cleanup(); }, []);

  // Every step starts at its top, with the focus on its number
  useEffect(() => {
    headingRef.current?.focus({ preventScroll: true });
    if (containerRef.current) containerRef.current.scrollTop = 0;
  }, [session?.currentStepIndex]);

  if (!session || (initialSnapshot && session.recipeId !== initialSnapshot.recipeId) || isResumeDialogOpen) {
    return (
      <div className="ck" data-theme="cook-light">
        {!isResumeDialogOpen && <p className="ck-none">Chưa có phiên nấu ăn nào được khởi tạo.</p>}
        <ResumeSessionDialog
          isOpen={isResumeDialogOpen}
          stepNumber={(resumableEnvelope?.session.currentStepIndex ?? 0) + 1}
          onResume={handleResumeConfirmed}
          onStartOver={handleStartOverConfirmed}
        />
      </div>
    );
  }

  const { snapshot, currentStepIndex, timers } = session;
  const currentStep = snapshot.steps[currentStepIndex] || snapshot.steps[0];
  const totalSteps = snapshot.steps.length;

  const runningCount = timers.filter((t) => t.status === 'RUNNING').length;
  const pausedCount = timers.filter((t) => t.status === 'PAUSED').length;
  const expiredCount = timers.filter((t) => t.status === 'EXPIRED' && t.acknowledgedAt === null).length;
  const hasUnresolvedTimers = runningCount > 0 || pausedCount > 0 || expiredCount > 0;

  const hasStepMapping =
    Array.isArray(currentStep.ingredientRowIds) && currentStep.ingredientRowIds.length > 0;
  const stepMappedIngredients = hasStepMapping
    ? snapshot.ingredients.filter((ing) => currentStep.ingredientRowIds!.includes(ing.rowId))
    : [];

  const handleSilenceAllAlarms = () => {
    timers.forEach((t) => {
      if (t.status === 'EXPIRED' && t.acknowledgedAt === null) {
        runtime.acknowledgeTimer(t.timerId);
      }
    });
    sharedAlarmCoordinator.stopAlarmLoop();
  };

  const handleExitClick = () => {
    if (hasUnresolvedTimers) {
      setIsExitDialogOpen(true);
    } else {
      runtime.exitSession(false);
      onClose?.();
    }
  };

  const handleFinishClick = () => {
    if (hasUnresolvedTimers) {
      setIsExitDialogOpen(true);
    } else {
      runtime.completeSession((recipeId) => {
        setShowCompletionBanner(true);
        wakeLockAdapter.release();
        if (fullscreenAdapter.isFullscreen()) {
          fullscreenAdapter.exit();
        }
        onFinish?.(recipeId);
        onHandoffToReview?.(recipeId);
      });
    }
  };

  const handleKeepTimers = () => {
    setIsExitDialogOpen(false);
    runtime.exitSession(true);
    onClose?.();
  };

  const handleDiscardAll = () => {
    setIsExitDialogOpen(false);
    runtime.exitSession(false);
    onClose?.();
  };

  const toggleHighContrast = () => {
    const nextTheme = isHighContrast ? 'LIGHT' : 'HIGH_CONTRAST_DARK';
    runtime.setTheme(nextTheme);
  };

  const cycleFontScale = () => {
    const scales = [1, 1.25, 1.5, 2];
    const currentIdx = scales.indexOf(session.preferences.fontScale);
    const nextScale = scales[(currentIdx + 1) % scales.length];
    runtime.setFontScale(nextScale);
  };

  const toggleFullscreen = () => {
    if (fullscreenAdapter.isFullscreen()) {
      fullscreenAdapter.exit();
    } else if (containerRef.current) {
      fullscreenAdapter.request(containerRef.current);
    }
  };

  const photos = currentStep.images
    .map((img, idx) => ({ ...img, key: `${currentStep.stepId}_${idx}_${img.url}` }))
    .filter((img) => !failedImages[img.key]);
  const blocks = stepBlocks(currentStep.instructionText);

  return (
    <div
      ref={containerRef}
      onClickCapture={(event) => {
        if (expiredCount > 0) {
          event.preventDefault();
          event.stopPropagation();
          handleSilenceAllAlarms();
        }
      }}
      data-testid="cooking-view-container"
      data-theme={isHighContrast ? 'cook-hc' : 'cook-light'}
      className={`ck overflow-y-auto${expiredCount > 0 ? ' is-alarming' : ''}`}
      style={{ '--ck-scale': session.preferences.fontScale } as React.CSSProperties}
    >
      <header className="ck-top">
        <div className="ck-bar">
          <button
            type="button"
            onClick={handleExitClick}
            aria-label={COOKING_VI.exitCooking}
            title={COOKING_VI.exitCooking}
            className="wk-icon-btn"
          >
            <Icon name="close" size={24} />
          </button>

          <select
            aria-label={COOKING_VI.jumpToStep}
            value={currentStepIndex}
            onChange={(e) => runtime.setStep(parseInt(e.target.value, 10))}
            className="wk-select ck-jump"
          >
            {snapshot.steps.map((step, idx) => (
              <option key={step.stepId} value={idx}>
                {COOKING_VI.stepCounter(idx + 1, totalSteps)}
              </option>
            ))}
          </select>

          <div className="ck-tools">
            <button
              type="button"
              aria-label={isListening ? COOKING_VI.listeningActive : COOKING_VI.tapToSpeak}
              aria-pressed={isListening}
              disabled={!!micNotice}
              title={micNotice ?? (isListening ? COOKING_VI.listeningActive : COOKING_VI.tapToSpeak)}
              aria-describedby={micNotice ? 'cooking-mic-notice' : undefined}
              onClick={toggleVoiceListening}
              className={`wk-icon-btn ck-mic-btn${isListening ? ' is-listening' : ''}`}
            >
              {isListening && <span className="ck-listening-dot" aria-hidden="true" />}
              <Icon name="mic" size={24} />
              {isListening && (
                <span className="ck-mic-label" data-testid="voice-listening-indicator">
                  Đang lắng nghe
                </span>
              )}
            </button>
            <button
              type="button"
              aria-label={COOKING_VI.fontScale}
              title={COOKING_VI.fontScale}
              onClick={cycleFontScale}
              className="wk-icon-btn"
            >
              <Icon name="textSize" size={24} />
            </button>
            <button
              type="button"
              aria-label={isHighContrast ? COOKING_VI.themeLight : COOKING_VI.themeHighContrastDark}
              title={isHighContrast ? COOKING_VI.themeLight : COOKING_VI.themeHighContrastDark}
              onClick={toggleHighContrast}
              className="wk-icon-btn"
            >
              <Icon name="contrast" size={24} />
            </button>
            <button
              type="button"
              aria-label={COOKING_VI.fullscreen}
              title={COOKING_VI.fullscreen}
              onClick={toggleFullscreen}
              className="wk-icon-btn"
            >
              <Icon name="expand" size={24} />
            </button>
          </div>
        </div>
        <div className="wk-cook__progress ck-progress" aria-hidden="true">
          <span style={{ width: `${((currentStepIndex + 1) / totalSteps) * 100}%` }} />
        </div>

        {/* Active Alarm Tap-to-Silence Banner (FR-014, US3-AC6, Edge Case 5) */}
        {expiredCount > 0 && (
          <button type="button" onClick={handleSilenceAllAlarms} className="ck-alarm">
            <Icon name="warning" size={24} />
            <span>
              {expiredCount > 1 ? COOKING_VI.multipleTimersExpired(expiredCount) : COOKING_VI.tapToSilence}
            </span>
          </button>
        )}
      </header>

      <main className="ck-main">
        <div className="ck-notices">
          {showCompletionBanner && <Notice icon="checkCircle">{COOKING_VI.completionBanner}</Notice>}
          {micNotice && (
            <Notice icon="info" id="cooking-mic-notice">
              {micNotice}
            </Notice>
          )}
          {voiceNotice && voiceNotice !== micNotice && <Notice icon="mic">{voiceNotice}</Notice>}
          {!wakeLockSupported && <Notice icon="info">{COOKING_VI.unsupportedWakeLockNotice}</Notice>}
          {hasStorageWarning && (
            <Notice icon="warning" onClose={clearWarnings}>
              {COOKING_VI.storageQuotaWarning}
            </Notice>
          )}
          {hasTabConflict && (
            <Notice icon="warning" onClose={clearWarnings}>
              {COOKING_VI.conflictWarning}
            </Notice>
          )}
          {hasClockJumpWarning && (
            <Notice icon="info" onClose={clearWarnings}>
              {COOKING_VI.clockJumpWarning}
            </Notice>
          )}
        </div>

        <div className={`ck-step${photos.length > 0 ? ' ck-step--photos' : ''}`} key={currentStep.stepId}>
          <div className="ck-step__body">
            <h1 ref={headingRef} tabIndex={-1} className="wk-cook__num">
              <span aria-hidden="true">{currentStepIndex + 1}</span>
              <span className="sr-only">{COOKING_VI.stepCounter(currentStepIndex + 1, totalSteps)}</span>
            </h1>

            <div className="ck-text">
              {blocks.map((block, idx) =>
                block.kind === 'text' ? (
                  <p key={idx}>{block.text}</p>
                ) : (
                  <div key={idx} className="ck-tip">
                    {block.title && <strong>{block.title}</strong>}
                    {block.lines.map((line, at) => (
                      <p key={at}>{line}</p>
                    ))}
                  </div>
                ),
              )}
            </div>

            {/* Embedded Step-Specific Ingredients Subsection (FR-009, US2-AC5) */}
            {stepMappedIngredients.length > 0 && (
              <section data-testid="step-embedded-ingredients" aria-label={COOKING_VI.stepIngredients}>
                <IngredientChecks
                  ingredients={stepMappedIngredients}
                  checkedRowIds={session.checkedIngredientRowIds}
                  onToggle={(rowId) => runtime.toggleIngredient(rowId)}
                />
              </section>
            )}

            <div className="ck-chips">
              <StepQuickTimers
                step={currentStep}
                onStartQuickTimer={(seconds, label) => {
                  primeAudio();
                  runtime.addTimer(label, seconds, currentStep.stepNumber);
                }}
              />
              <button
                type="button"
                onClick={() => { setVoiceTimer(null); setVoiceTimerNotice(null); setIsCustomTimerDialogOpen(true); }}
                className="wk-chip"
              >
                <Icon name="plus" />
                <span>{COOKING_VI.addCustomTimer}</span>
              </button>
              <button type="button" onClick={() => setIsIngredientDrawerOpen(true)} className="wk-chip">
                <Icon name="salad" />
                <span>{COOKING_VI.viewIngredients}</span>
              </button>
            </div>
          </div>

          {photos.length > 0 && (
            <div className="ck-photos" data-count={photos.length}>
              {photos.map((img) => (
                <img
                  key={img.key}
                  src={img.url}
                  alt={img.alt || COOKING_VI.stepImageAlt(currentStep.stepNumber)}
                  onError={() => setFailedImages((prev) => ({ ...prev, [img.key]: true }))}
                />
              ))}
            </div>
          )}
        </div>

        {children}
      </main>

      <footer className="ck-foot">
        <TimerDrawer
          timers={timers}
          onPauseTimer={(id) => runtime.pauseTimer(id)}
          onResumeTimer={(id) => runtime.resumeTimer(id)}
          onExtendTimer={(id, sec) => runtime.extendTimer(id, sec)}
          onAcknowledgeTimer={(id) => runtime.acknowledgeTimer(id)}
          onDeleteTimer={(id) => runtime.deleteTimer(id)}
        />
        <StepNavigation
          currentStepIndex={currentStepIndex}
          totalSteps={totalSteps}
          onNext={() => runtime.nextStep()}
          onPrev={() => runtime.prevStep()}
          onFinish={handleFinishClick}
          hasActiveAlarm={expiredCount > 0}
          onSilenceAlarm={handleSilenceAllAlarms}
        />
      </footer>

      {/* Ingredient Drawer */}
      <IngredientDrawer
        isOpen={isIngredientDrawerOpen}
        onClose={() => setIsIngredientDrawerOpen(false)}
        step={currentStep}
        allIngredients={snapshot.ingredients}
        checkedRowIds={session.checkedIngredientRowIds}
        onToggleIngredient={(rowId) => runtime.toggleIngredient(rowId)}
      />

      {/* Custom Timer Dialog */}
      <CustomTimerDialog
        key={`${isCustomTimerDialogOpen}-${voiceTimer?.durationSeconds ?? 0}-${voiceTimer?.label ?? ''}`}
        isOpen={isCustomTimerDialogOpen}
        initialValue={voiceTimer}
        notice={voiceTimerNotice}
        onClose={() => {
          voiceDialogGuard.current = false;
          voiceTimerRef.current = null;
          setVoiceTimer(null);
          setVoiceTimerNotice(null);
          setIsCustomTimerDialogOpen(false);
        }}
        onStartTimer={({ label, durationSeconds }) => {
          voiceTimerRef.current = null;
          voiceDialogGuard.current = false;
          primeAudio();
          runtime.addTimer(label, durationSeconds, currentStep.stepNumber);
        }}
      />

      {/* Exit Session Confirmation Dialog */}
      <ExitSessionDialog
        isOpen={isExitDialogOpen}
        runningCount={runningCount}
        pausedCount={pausedCount}
        expiredCount={expiredCount}
        onKeepTimers={handleKeepTimers}
        onDiscardAll={handleDiscardAll}
        onCancel={() => setIsExitDialogOpen(false)}
      />

      {/* Resume Session Dialog */}
      <ResumeSessionDialog
        isOpen={isResumeDialogOpen}
        stepNumber={(resumableEnvelope?.session.currentStepIndex ?? 0) + 1}
        onResume={handleResumeConfirmed}
        onStartOver={handleStartOverConfirmed}
      />
    </div>
  );
}
