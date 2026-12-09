import type { DraftInput, Ingredient, RecipeDraft } from '../model';

/** Editable document only. Status/cover/issues/timestamps belong to the server envelope. */
function copyDocument(draft: DraftInput): DraftInput {
  return {
    version: draft.version,
    lastWizardStep: draft.lastWizardStep,
    general: {
      ...draft.general,
      ...(draft.general.methodIds && { methodIds: [...draft.general.methodIds] }),
      ...(draft.general.tagIds && { tagIds: [...draft.general.tagIds] }),
    },
    ingredients: draft.ingredients.map(row => ({ ...row })),
    equipmentIds: [...draft.equipmentIds],
    steps: draft.steps.map(step => ({ ...step })),
    video: draft.video ? { ...draft.video } : draft.video,
  };
}

export const emptyDraft = (): DraftInput => ({
  version: 0, lastWizardStep: 1, general: {}, ingredients: [], equipmentIds: [], steps: [], video: null,
});

/** Reopen an API response without sharing mutable arrays/objects with its cache. */
export function fromRecipeDraft(draft: RecipeDraft): DraftInput {
  return copyDocument(draft);
}

/** OpenAPI RecipeDraftInput: positions are array order; UI/read-only fields never go on the wire. */
export function draftInput(draft: DraftInput): DraftInput {
  const document = copyDocument(draft);
  return {
    ...document,
    ingredients: document.ingredients.map(({ ingredientId, proposedName, groupName, quantityText, unitId, note, optional }) =>
      ({ ingredientId, proposedName, groupName, quantityText, unitId, note, optional })),
    steps: document.steps.map(({ content, timerSeconds }) => ({ content, timerSeconds })),
    video: document.video ? { url: document.video.url.trim() } : document.video,
  };
}

/** Server responses preserve request array order, so reuse keys from that saved snapshot. */
export function withRowKeys(draft: DraftInput, previous?: DraftInput): DraftInput {
  return {
    ...draft,
    ingredients: draft.ingredients.map((row, index) => ({
      ...row, clientKey: row.clientKey ?? previous?.ingredients[index]?.clientKey ?? crypto.randomUUID(),
    })),
    steps: draft.steps.map((step, index) => ({
      ...step, clientKey: step.clientKey ?? previous?.steps[index]?.clientKey ?? crypto.randomUUID(),
    })),
  };
}

const ingredientGroupKey = (name?: string | null) => name?.trim().normalize('NFC').toLocaleLowerCase('vi') ?? '';

/** Groups follow their first occurrence; rows inside each group keep their array order. */
export function ingredientGroups(rows: readonly Ingredient[]) {
  const groups = new Map<string, { key: string; name: string; rows: Ingredient[] }>();
  for (const row of rows) {
    const key = ingredientGroupKey(row.groupName);
    const group = groups.get(key);
    if (group) group.rows.push(row);
    else groups.set(key, { key, name: row.groupName?.trim() ?? '', rows: [row] });
  }
  return [...groups.values()];
}

function canMove(length: number, index: number, delta: number) {
  return Number.isInteger(index) && (delta === -1 || delta === 1)
    && index >= 0 && index < length && index + delta >= 0 && index + delta < length;
}

/** Move one row, carrying its key and all fields. Boundary/invalid moves leave contents unchanged. */
export function moveRow<T>(rows: readonly T[], index: number, delta: number): T[] {
  const next = [...rows];
  if (canMove(rows.length, index, delta)) [next[index], next[index + delta]] = [next[index + delta], next[index]];
  return next;
}

/** Preserve typed group text and every other field; normalization is only for grouping. */
export function moveIngredientToGroup(rows: readonly Ingredient[], index: number, groupName: string): Ingredient[] {
  return rows.map((row, position) => position === index ? { ...row, groupName } : row);
}

export function moveIngredientGroup(rows: readonly Ingredient[], index: number, delta: number): Ingredient[] {
  const groups = ingredientGroups(rows);
  if (!canMove(groups.length, index, delta)) return [...rows];
  return moveRow(groups, index, delta).flatMap(group => group.rows);
}
