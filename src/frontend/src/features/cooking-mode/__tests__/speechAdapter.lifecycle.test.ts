import { COOKING_VI } from '../i18n/vi';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { SpeechAdapter } from '../adapters/speechAdapter';

class Recognition {
  static instances: Recognition[] = [];
  lang = '';
  continuous = false;
  interimResults = true;
  onresult: ((event: { resultIndex: number; results: { isFinal: boolean; 0: { transcript: string; confidence: number } }[] }) => void) | null = null;
  onerror: ((event: { error: string }) => void) | null = null;
  onend: (() => void) | null = null;
  start = vi.fn();
  stop = vi.fn();
  constructor() { Recognition.instances.push(this); }
  result(transcript = 'tiếp theo', confidence = 0.9, isFinal = true) {
    this.onresult?.({ resultIndex: 0, results: [{ isFinal, 0: { transcript, confidence } }] });
  }
}

describe('browser speech lifecycle', () => {
  let adapter: SpeechAdapter;
  const latest = () => Recognition.instances[Recognition.instances.length - 1];
  beforeEach(() => {
    vi.useFakeTimers();
    Recognition.instances = [];
    vi.stubGlobal('SpeechRecognition', Recognition);
    vi.stubGlobal('webkitSpeechRecognition', undefined);
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(true);
    adapter = new SpeechAdapter();
  });
  afterEach(() => {
    adapter.cleanup();
    vi.restoreAllMocks();
    vi.unstubAllGlobals();
    vi.useRealTimers();
  });

  it('starts Vietnamese browser recognition, dispatches fast interim commands once, and checks final confidence', () => {
    const onCommand = vi.fn();
    expect(adapter.startListening({ onCommand })).toBe(true);
    expect(latest().start).toHaveBeenCalledOnce();
    expect(latest().lang).toBe('vi-VN');
    expect(latest().interimResults).toBe(true);

    // Interim short command fires quickly after debounce and is not duplicated on final
    latest().result('tiếp theo', 0, false);
    expect(onCommand).not.toHaveBeenCalled();
    vi.advanceTimersByTime(180);
    expect(onCommand).toHaveBeenCalledTimes(1);
    expect(onCommand).toHaveBeenLastCalledWith('NEXT_STEP', 'tiếp theo');
    latest().result('tiếp theo', 0.95, true);
    expect(onCommand).toHaveBeenCalledTimes(1);

    // Interim timer waits for valid parse + stability debounce
    latest().result('nấu cháo hẹn giờ 10 giây', 0, false);
    vi.advanceTimersByTime(499);
    expect(onCommand).toHaveBeenCalledTimes(1);
    vi.advanceTimersByTime(1);
    expect(onCommand).toHaveBeenCalledTimes(2);
    expect(onCommand).toHaveBeenLastCalledWith('OPEN_TIMER', 'nấu cháo hẹn giờ 10 giây');
    latest().result('nấu cháo hẹn giờ 10 giây', 0.95, true);
    expect(onCommand).toHaveBeenCalledTimes(2);

    // Direct final results still enforce confidence >= 0.7
    latest().result('tiếp theo', 0.69);
    expect(onCommand).toHaveBeenLastCalledWith('UNKNOWN', 'tiếp theo');
    latest().result('tiếp theo', 0.7);
    expect(onCommand).toHaveBeenLastCalledWith('NEXT_STEP', 'tiếp theo');
    latest().result('tiếp theo', NaN);
    expect(onCommand).toHaveBeenLastCalledWith('UNKNOWN', 'tiếp theo');
  });

  it('dispatches back-to-back commands appended to the same interim resultIndex without waiting for final', () => {
    const onCommand = vi.fn();
    adapter.startListening({ onCommand });

    latest().result('tiếp theo', 0, false);
    vi.advanceTimersByTime(180);
    expect(onCommand).toHaveBeenCalledTimes(1);
    expect(onCommand).toHaveBeenNthCalledWith(1, 'NEXT_STEP', 'tiếp theo');

    // User immediately speaks another command while Chrome appends to the same resultIndex
    latest().result('tiếp theo bắt đầu', 0, false);
    vi.advanceTimersByTime(180);
    expect(onCommand).toHaveBeenCalledTimes(2);
    expect(onCommand).toHaveBeenNthCalledWith(2, 'START_TIMER', 'bắt đầu');

    // Final arrives with trailing punctuation — must not duplicate or emit UNKNOWN
    latest().result('Tiếp theo bắt đầu.', 0.95, true);
    expect(onCommand).toHaveBeenCalledTimes(2);
  });

  it('classifies expanded Vietnamese alarm-silencing phrases without breaking timer creation', () => {
    expect(adapter.classifyCommand('tắt thông báo', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('tat thong bao', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('dừng', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('dừng lại', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('tắt hẹn giờ', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('dừng hẹn giờ', 0.9)).toBe('SILENCE_ALARM');
    expect(adapter.classifyCommand('dừng lửa hẹn giờ 5 phút', 0.9)).toBe('OPEN_TIMER');
  });

  it('supports the webkit vendor constructor', () => {
    vi.stubGlobal('SpeechRecognition', undefined);
    vi.stubGlobal('webkitSpeechRecognition', Recognition);
    expect(adapter.startListening()).toBe(true);
    expect(latest().start).toHaveBeenCalledOnce();
  });

  it('returns false when unsupported or offline without opening the microphone', () => {
    vi.stubGlobal('SpeechRecognition', undefined);
    expect(adapter.startListening()).toBe(false);
    vi.stubGlobal('SpeechRecognition', Recognition);
    vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(false);
    const onOffline = vi.fn();
    expect(adapter.startListening({ onOffline })).toBe(false);
    expect(onOffline).toHaveBeenCalledOnce();
    expect(Recognition.instances).toHaveLength(0);
  });

  it('returns false on synchronous permission denial', () => {
    vi.stubGlobal('SpeechRecognition', class extends Recognition {
      start = vi.fn(() => { throw new DOMException('Denied', 'NotAllowedError'); });
    });
    const onError = vi.fn();
    expect(adapter.startListening({ onError })).toBe(false);
    expect(adapter.isListening()).toBe(false);
    expect(onError).toHaveBeenCalledOnce();
  });

  it('handles asynchronous permission denial and refuses subsequent starts', () => {
    const onError = vi.fn();
    adapter.startListening({ onError });
    latest().onerror?.({ error: 'not-allowed' });
    expect(onError).toHaveBeenCalledWith(COOKING_VI.micPermissionDenied);
    expect(adapter.isListening()).toBe(false);
    expect(onError).toHaveBeenCalledOnce();
    expect(adapter.startListening()).toBe(false);
  });

  it('keeps listening continuously without an idle timeout until stopped manually', () => {
    const onStopped = vi.fn();
    adapter.startListening({ onStopped });
    vi.advanceTimersByTime(120000);
    expect(adapter.isListening()).toBe(true);
    expect(latest().stop).not.toHaveBeenCalled();
    expect(onStopped).not.toHaveBeenCalled();
    adapter.stopListening();
    expect(adapter.isListening()).toBe(false);
    expect(latest().stop).toHaveBeenCalledOnce();
    expect(onStopped).toHaveBeenCalledOnce();
  });

  it('stops on network loss and reports offline', () => {
    const onOffline = vi.fn();
    adapter.startListening({ onOffline });
    window.dispatchEvent(new Event('offline'));
    expect(adapter.isListening()).toBe(false);
    expect(onOffline).toHaveBeenCalledOnce();
    expect(latest().stop).toHaveBeenCalledOnce();
  });

  it('cleans handlers, microphone and pending timers and ignores stale callbacks', () => {
    const onCommand = vi.fn();
    const onStopped = vi.fn();
    adapter.startListening({ onCommand, onStopped });
    const recognition = latest();
    const staleResult = recognition.onresult;
    adapter.cleanup();
    expect(recognition.stop).toHaveBeenCalledOnce();
    expect(recognition.onresult).toBeNull();
    expect(onStopped).toHaveBeenCalledOnce();
    staleResult?.({ resultIndex: 0, results: [{ isFinal: true, 0: { transcript: 'tiếp theo', confidence: 1 } }] });
    vi.runAllTimers();
    expect(onCommand).not.toHaveBeenCalled();
    expect(onStopped).toHaveBeenCalledOnce();
  });

  it('auto-restarts recognition on natural end or no-speech while user has not stopped listening', () => {
    const onStopped = vi.fn();
    adapter.startListening({ onStopped });
    expect(Recognition.instances).toHaveLength(1);
    latest().onerror?.({ error: 'no-speech' });
    expect(adapter.isListening()).toBe(true);
    latest().onend?.();
    expect(adapter.isListening()).toBe(true);
    expect(onStopped).not.toHaveBeenCalled();
    expect(Recognition.instances).toHaveLength(2);
    expect(latest().start).toHaveBeenCalledOnce();
  });

  it('does not create duplicate recognition sessions', () => {
    adapter.startListening();
    adapter.startListening();
    expect(Recognition.instances).toHaveLength(1);
  });

  it('waits briefly for voiceschanged and cancels speech on cleanup', () => {
    const synth = new EventTarget();
    const voice = { lang: 'vi-VN' };
    const getVoices = vi.fn().mockReturnValue([]);
    const speak = vi.fn();
    const cancel = vi.fn();
    Object.assign(synth, { getVoices, speak, cancel });
    vi.stubGlobal('speechSynthesis', synth);
    vi.stubGlobal('SpeechSynthesisUtterance', class { constructor(public text: string) {} });
    const fallback = vi.fn();
    adapter.speakStep('Đun sôi', fallback);
    expect(fallback).not.toHaveBeenCalled();
    getVoices.mockReturnValue([voice]);
    synth.dispatchEvent(new Event('voiceschanged'));
    expect(speak).toHaveBeenCalledOnce();
    expect(speak.mock.calls[0][0]).toMatchObject({ text: 'Đun sôi', lang: 'vi-VN', voice });
    adapter.cleanup();
    expect(cancel).toHaveBeenCalled();
    vi.runAllTimers();
    expect(fallback).not.toHaveBeenCalled();
  });
});
