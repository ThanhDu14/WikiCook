import { createElement, type ComponentType, type ReactNode } from 'react';
import type { Day, DraftChange, DraftItem, ItemSource, Meal, PickerResult } from '../types';

/** The "Tạo bằng AI" button of spec 031: it enables, disables or hides itself and opens its own dialog. */
export type AiGenerateButton = ComponentType<{ weekStart: string }>;

/**
 * The unsaved AI draft of a week (spec 031, T046): dishes for `WeekGrid`/`DayView`, where their changes go, and a
 * banner shown over the calendar while there is a draft.
 */
export interface AiPlannerDraft {
  draftItems?: DraftItem[];
  onDraftChange?: (change: DraftChange) => void;
  /** while a draft is open: puts a dish added to a meal without saved dishes in the draft, to be saved with it */
  onAddDish?: (day: Day, meal: Meal, recipe: PickerResult, source?: ItemSource) => void;
  banner?: ReactNode;
  /** dialogs of 031 shown whatever the state of the page (e.g. "Bỏ bản nháp?" before leaving) */
  overlay?: ReactNode;
}

/** What the page lends 031: read the week again after saving a draft, show the offline notice. */
export interface AiPlannerPageContext {
  reload?: () => void;
  reportNetworkError?: () => void;
}

/** A React hook of 031 that returns the draft of a week. */
export type AiPlannerDraftHook = (weekStart: string, page?: AiPlannerPageContext) => AiPlannerDraft;

/**
 * "Gợi ý cho bạn" of spec 031 in the picker of a saved meal (030 FR-007c, 031 FR-033): `onPick` adds the dish like a
 * result of the picker, labelled `AI` (031 FR-038).
 */
export type AiPlannerSuggestions = ComponentType<{
  weekStart: string;
  day: Day;
  meal: Meal;
  /** the dish being replaced, if any (031 FR-041) */
  replacing?: number | null;
  onPick: (recipe: PickerResult) => void;
}>;

let entry: AiGenerateButton | null = null;
let suggestions: AiPlannerSuggestions | null = null;

const NO_DRAFT: AiPlannerDraft = {};
const noDraft: AiPlannerDraftHook = () => NO_DRAFT;
let draftHook: AiPlannerDraftHook = noDraft;

/**
 * Optional entry of the AI planner (contracts/integration.md section 3, T075). Spec 031 registers its button at
 * start-up; until then the planner shows no AI button and stays fully usable (FR-031). `null` unregisters it.
 */
export function registerAiPlannerEntry(button: AiGenerateButton | null): void {
  entry = button;
}

/** Spec 031 registers how the page reads the draft of a week, at start-up before the first render; `null` unregisters. */
export function registerAiPlannerDraft(hook: AiPlannerDraftHook | null): void {
  draftHook = hook ?? noDraft;
}

/** Spec 031 registers its suggestions for the picker at start-up; `null` unregisters. Without it the picker has none. */
export function registerAiPlannerSuggestions(component: AiPlannerSuggestions | null): void {
  suggestions = component;
}

/** The registered suggestions as the picker's `suggestionsSlot`, or undefined when 031 has not registered any. */
export function aiPlannerSuggestionsSlot(props: { weekStart: string; day: Day; meal: Meal; replacing?: number | null }) {
  const component = suggestions;
  if (!component) return undefined;
  return ({ pick }: { pick: (recipe: PickerResult, source: 'AI') => void }): ReactNode =>
    createElement(component, { ...props, onPick: (recipe: PickerResult) => pick(recipe, 'AI') });
}

export function hasAiPlannerEntry(): boolean {
  return entry !== null;
}

/** The registered button for a week, or nothing. */
export function AiPlannerAction({ weekStart }: { weekStart: string }) {
  return entry ? createElement(entry, { weekStart }) : null;
}

/** The AI draft of `weekStart`, or none while 031 has not registered (the hook is fixed before the first render). */
export function useAiPlannerDraft(weekStart: string, page?: AiPlannerPageContext): AiPlannerDraft {
  return draftHook(weekStart, page);
}
