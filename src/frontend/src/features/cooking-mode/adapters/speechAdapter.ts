import { COOKING_VI } from '../i18n/vi';
import { parseVoiceTimer } from '../domain/voiceTimerParser';
import { getAudioSynth } from './browserCapabilities';

export type VoiceCommand =
  | 'NEXT_STEP'
  | 'PREV_STEP'
  | 'READ_STEP'
  | 'OPEN_TIMER'
  | 'START_TIMER'
  | 'SILENCE_ALARM'
  | 'UNKNOWN';

export interface SpeechAdapterCallbacks {
  onCommand?: (command: VoiceCommand, rawTranscript: string) => void;
  onError?: (errorMessage: string) => void;
  onOffline?: (message: string) => void;
  onIdleTimeout?: () => void;
  onStopped?: () => void;
  onUnsupportedTts?: (message: string) => void;
}

interface RecognitionResult {
  isFinal: boolean;
  readonly [index: number]: { transcript: string; confidence: number };
}

interface BrowserRecognition {
  lang: string;
  continuous: boolean;
  interimResults: boolean;
  onresult: ((event: { resultIndex: number; results: ArrayLike<RecognitionResult> }) => void) | null;
  onerror: ((event: { error: string }) => void) | null;
  onend: (() => void) | null;
  start(): void;
  stop(): void;
}

type RecognitionConstructor = new () => BrowserRecognition;

function getRecognitionConstructor(): RecognitionConstructor | undefined {
  if (typeof window === 'undefined') return undefined;
  const browser = window as unknown as {
    SpeechRecognition?: RecognitionConstructor;
    webkitSpeechRecognition?: RecognitionConstructor;
  };
  return browser.SpeechRecognition || browser.webkitSpeechRecognition;
}

const INTERIM_COMMAND_DEBOUNCE_MS = 180;
const INTERIM_TIMER_DEBOUNCE_MS = 500;

export class SpeechAdapter {
  private listening: boolean = false;
  private callbacks: SpeechAdapterCallbacks = {};

  private recognition: BrowserRecognition | null = null;
  private permissionDenied = false;
  private clearPendingSpeech: (() => void) | null = null;
  private activeSynth: SpeechSynthesis | null = null;
  private consumedLengthByIndex = new Map<number, number>();
  private pendingInterimTimer: number | null = null;
  private readonly onOffline = (): void => {
    this.stopListening();
    this.callbacks.onOffline?.(COOKING_VI.voiceOfflineNotice);
  };

  public isSupported(): boolean {
    return !!getRecognitionConstructor();
  }

  public get micBlockReason(): string | null {
    if (!this.isSupported()) return COOKING_VI.micUnsupported;
    return this.permissionDenied ? COOKING_VI.micPermissionDenied : null;
  }

  public isListening(): boolean {
    return this.listening;
  }

  public classifyCommand(transcript: string, confidence: number): VoiceCommand {
    if (!Number.isFinite(confidence) || confidence < 0.7) {
      return 'UNKNOWN';
    }

    const normalized = transcript
      .trim()
      .toLowerCase()
      .replace(/[,.!?](?!\d)/g, ' ')
      .replace(/\s+/g, ' ')
      .trim();

    if (normalized === 'bắt đầu' || normalized === 'bat dau') return 'START_TIMER';

    if (
      normalized === 'dừng' ||
      normalized === 'dung' ||
      normalized === 'dừng lại' ||
      normalized === 'dung lai' ||
      normalized.includes('tắt thông báo') ||
      normalized.includes('tat thong bao') ||
      normalized.includes('tắt chuông') ||
      normalized.includes('tat chuong') ||
      normalized.includes('dừng chuông') ||
      normalized.includes('dung chuong') ||
      normalized.includes('tắt báo') ||
      normalized.includes('tat bao') ||
      normalized.includes('tắt hẹn giờ') ||
      normalized.includes('tat hen gio') ||
      normalized.includes('dừng hẹn giờ') ||
      normalized.includes('dung hen gio')
    ) {
      return 'SILENCE_ALARM';
    }

    // A timer request may contain words used by other commands in its activity label.
    if (/(?:^|\s)(?:(?:đặt|bật)\s+)?hẹn giờ(?:\s|$)/.test(normalized)) return 'OPEN_TIMER';

    // Whitelist matching of the 5 standard Vietnamese commands
    if (
      normalized.includes('tiếp theo') ||
      normalized === 'tiếp' ||
      normalized.includes('bước tiếp')
    ) {
      return 'NEXT_STEP';
    }

    if (
      normalized.includes('quay lại') ||
      normalized === 'lùi' ||
      normalized.includes('bước trước')
    ) {
      return 'PREV_STEP';
    }

    if (
      normalized.includes('đọc lại') ||
      normalized.includes('đọc bước') ||
      normalized === 'đọc'
    ) {
      return 'READ_STEP';
    }

    if (normalized.includes('hẹn giờ')) {
      return 'OPEN_TIMER';
    }

    if (
      normalized.includes('tắt chuông') ||
      normalized.includes('dừng chuông') ||
      normalized.includes('tắt báo')
    ) {
      return 'SILENCE_ALARM';
    }

    return 'UNKNOWN';
  }

  public startListening(callbacks: SpeechAdapterCallbacks = {}): boolean {
    this.callbacks = callbacks;

    if (typeof navigator !== 'undefined' && !navigator.onLine) {
      this.stopListening();
      this.callbacks.onOffline?.(COOKING_VI.voiceOfflineNotice);
      return false;
    }

    const Constructor = getRecognitionConstructor();
    if (!Constructor || this.permissionDenied) {
      this.callbacks.onError?.(this.permissionDenied ? COOKING_VI.micPermissionDenied : COOKING_VI.micUnsupported);
      return false;
    }
    if (this.listening) return true;

    try {
      this.listening = true;
      window.addEventListener('offline', this.onOffline);
      return this.attachRecognition(Constructor);
    } catch (error) {
      if (error instanceof DOMException && error.name === 'NotAllowedError') {
        this.permissionDenied = true;
      }
      this.stopListening();
      this.callbacks.onError?.(this.micBlockReason ?? (error instanceof Error ? error.message : String(error)));
      return false;
    }
  }

  private attachRecognition(Constructor: RecognitionConstructor): boolean {
    this.clearPendingInterim();
    this.consumedLengthByIndex.clear();
    const recognition = new Constructor();
    this.recognition = recognition;
    recognition.lang = 'vi-VN';
    recognition.continuous = true;
    recognition.interimResults = true;
    recognition.onresult = (event) => {
      if (this.recognition !== recognition || !this.listening) return;
      for (let index = event.resultIndex; index < event.results.length; index++) {
        const result = event.results[index];
        if (!result || !result[0]) continue;
        const { transcript, confidence } = result[0];
        const consumed = this.consumedLengthByIndex.get(index) ?? 0;
        const delta = consumed > 0 ? transcript.slice(consumed).trim() : transcript;
        const hasMeaningfulDelta = delta.replace(/[,.!?\s]+/g, '').length > 0;
        if (result.isFinal) {
          this.clearPendingInterim();
          this.consumedLengthByIndex.delete(index);
          if (!hasMeaningfulDelta) continue;
          this.callbacks.onCommand?.(this.classifyCommand(delta, confidence), delta);
          if (this.recognition !== recognition) break;
          continue;
        }
        if (!hasMeaningfulDelta) continue;
        // Chrome reports confidence 0 on interim results; only reject explicit low non-zero confidence.
        if (Number.isFinite(confidence) && confidence > 0 && confidence < 0.7) continue;
        const cmd = this.classifyCommand(delta, 1);
        if (cmd === 'UNKNOWN') continue;
        if (cmd === 'OPEN_TIMER' && !parseVoiceTimer(delta)) continue;
        const delay = cmd === 'OPEN_TIMER' ? INTERIM_TIMER_DEBOUNCE_MS : INTERIM_COMMAND_DEBOUNCE_MS;
        const targetLength = transcript.length;
        this.clearPendingInterim();
        if (typeof window !== 'undefined') {
          this.pendingInterimTimer = window.setTimeout(() => {
            this.pendingInterimTimer = null;
            if (this.recognition !== recognition || !this.listening) return;
            this.consumedLengthByIndex.set(index, targetLength);
            this.callbacks.onCommand?.(cmd, delta);
          }, delay);
        }
      }
    };
    recognition.onerror = ({ error }) => {
      if (this.recognition !== recognition) return;
      if (error === 'no-speech' && this.listening) return;
      if (error === 'not-allowed' || error === 'service-not-allowed') {
        this.permissionDenied = true;
      }
      this.stopListening();
      if (error === 'network') this.callbacks.onOffline?.(COOKING_VI.voiceOfflineNotice);
      else this.callbacks.onError?.(this.micBlockReason ?? error);
    };
    recognition.onend = () => {
      if (this.recognition !== recognition) return;
      if (!this.listening) return;
      if (typeof navigator !== 'undefined' && !navigator.onLine) {
        this.stopListening();
        this.callbacks.onOffline?.(COOKING_VI.voiceOfflineNotice);
        return;
      }
      recognition.onresult = null;
      recognition.onerror = null;
      recognition.onend = null;
      const NextConstructor = getRecognitionConstructor();
      if (!NextConstructor || this.permissionDenied) {
        this.stopListening();
        return;
      }
      try {
        this.attachRecognition(NextConstructor);
      } catch (error) {
        if (error instanceof DOMException && error.name === 'NotAllowedError') {
          this.permissionDenied = true;
        }
        this.stopListening();
        this.callbacks.onError?.(this.micBlockReason ?? (error instanceof Error ? error.message : String(error)));
      }
    };
    recognition.start();
    return this.listening;
  }

  public stopListening(): void {
    const wasListening = this.listening;
    this.listening = false;
    if (wasListening) this.callbacks.onStopped?.();
    this.clearPendingInterim();
    this.consumedLengthByIndex.clear();
    if (typeof window !== 'undefined') window.removeEventListener('offline', this.onOffline);
    const recognition = this.recognition;
    this.recognition = null;
    if (recognition) {
      recognition.onresult = null;
      recognition.onerror = null;
      recognition.onend = null;
      try { recognition.stop(); } catch { /* Already ended by the browser. */ }
    }
  }

  private clearPendingInterim(): void {
    if (this.pendingInterimTimer !== null) {
      clearTimeout(this.pendingInterimTimer);
      this.pendingInterimTimer = null;
    }
  }

  public speakStep(text: string, onFallback?: () => void): void {
    this.clearPendingSpeech?.();
    this.activeSynth?.cancel();
    const fallback = (): void => {
      getAudioSynth().playEarcon();
      this.callbacks.onUnsupportedTts?.(COOKING_VI.unsupportedTtsNotice);
      onFallback?.();
    };
    if (typeof window === 'undefined' || !window.speechSynthesis) {
      fallback();
      return;
    }

    const synth = window.speechSynthesis;
    this.activeSynth = synth;
    try {
      const speak = (): boolean => {
        const voice = synth.getVoices().find((v) => v.lang.toLowerCase().startsWith('vi'));
        if (!voice) return false;
        const utterance = new SpeechSynthesisUtterance(text);
        utterance.voice = voice;
        utterance.lang = 'vi-VN';
        utterance.rate = 1.0;
        synth.speak(utterance);
        return true;
      };
      if (speak()) return;
      if (synth.getVoices().length > 0) {
        fallback();
        return;
      }
      // Some browsers populate voices asynchronously after the first request.
      const clear = (): void => {
        window.clearTimeout(timeout);
        synth.removeEventListener('voiceschanged', onVoicesChanged);
        this.clearPendingSpeech = null;
      };
      const onVoicesChanged = (): void => {
        clear();
        try { if (!speak()) fallback(); } catch { fallback(); }
      };
      const timeout = window.setTimeout(() => {
        clear();
        fallback();
      }, 1000);
      this.clearPendingSpeech = clear;
      synth.addEventListener('voiceschanged', onVoicesChanged);
    } catch {
      this.clearPendingSpeech?.();
      fallback();
    }
  }

  public cleanup(): void {
    this.permissionDenied = false;
    this.stopListening();
    this.clearPendingSpeech?.();
    this.activeSynth?.cancel();
    this.activeSynth = null;
    this.callbacks = {};
  }
}

export const sharedSpeechAdapter = new SpeechAdapter();
