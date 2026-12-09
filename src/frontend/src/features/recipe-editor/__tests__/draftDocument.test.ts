import { describe, expect, it } from 'vitest';
import type { DraftInput, RecipeDraft } from '../model';
import {
  draftInput, emptyDraft, fromRecipeDraft, ingredientGroups,
  moveIngredientGroup, moveIngredientToGroup, moveRow, withRowKeys,
} from '../lib/draftDocument';

function document(): DraftInput {
  return {
    version: 7, lastWizardStep: 6,
    general: { title: 'Canh rau', description: 'Nấu cả phần nước và rau.', cuisineId: 2, categoryId: 3,
      methodIds: [4, 5], tagIds: [6], difficulty: 'EASY', prepTimeMinutes: 5, cookTimeMinutes: 10, servings: 4 },
    ingredients: [
      { clientKey: 'a', ingredientId: 11, ingredientName: 'Hành lá', proposed: false, groupName: 'Nước dùng', quantityText: '1/2', unitId: 1, note: 'Thái nhỏ', optional: false },
      { clientKey: 'b', ingredientId: null, proposedName: 'Rau mới', proposed: true, groupName: '', quantityText: '', unitId: 26, note: null, optional: true },
      { clientKey: 'c', ingredientId: 12, ingredientName: 'Gừng', groupName: 'Nước dùng', quantityText: '0,5', unitId: 1 },
    ],
    equipmentIds: [8, 9], steps: [
      { clientKey: 's1', content: 'Đun nước.', timerSeconds: 150 },
      { clientKey: 's2', content: 'Cho rau vào.', timerSeconds: null },
    ], video: { url: 'https://youtu.be/dQw4w9WgXcQ' },
  };
}

const rowKeys = (value: DraftInput) => value.ingredients.map(row => row.clientKey);
function freeze<T>(value: T): T {
  if (value && typeof value === 'object') { Object.values(value).forEach(freeze); Object.freeze(value); }
  return value;
}
function server(input: DraftInput): RecipeDraft {
  return { ...input, id: 42, status: 'DRAFT', updatedAt: '2026-12-09T05:00:00Z',
    coverImageUrl: '/api/v1/media/cover.png', issues: [], lastMessage: 'Server-only note' };
}

describe('060 T021 draft document', () => {
  it('starts an empty incomplete draft and does not share mutable defaults', () => {
    const first = emptyDraft(); const second = emptyDraft();
    expect(first).toEqual({ version: 0, lastWizardStep: 1, general: {}, ingredients: [], equipmentIds: [], steps: [], video: null });
    first.general.title = 'Changed'; first.ingredients.push({ proposedName: 'Muối' });
    first.equipmentIds.push(1); first.steps.push({ content: 'Nấu' });
    expect(second).toEqual({ version: 0, lastWizardStep: 1, general: {}, ingredients: [], equipmentIds: [], steps: [], video: null });
    expect(fromRecipeDraft(server(second))).toEqual(second);
  });

  it.each([-1, 1])('moves an ingredient one place (%i), keeping its key, quantity and notes', delta => {
    const original = freeze(document());
    const rows = moveRow(original.ingredients, 1, delta);
    expect(rows.map(row => row.clientKey)).toEqual(delta === -1 ? ['b', 'a', 'c'] : ['a', 'c', 'b']);
    expect(rows[1 + delta]).toBe(original.ingredients[1]);
    expect(rowKeys(original)).toEqual(['a', 'b', 'c']);
  });

  it.each([-1, 1])('moves a cooking step (%i) with its timer and stable key', delta => {
    const original = freeze(document()); const index = delta === -1 ? 1 : 0;
    const steps = moveRow(original.steps, index, delta);
    expect(steps.map(step => step.clientKey)).toEqual(['s2', 's1']);
    expect(steps[1]).toEqual({ clientKey: 's1', content: 'Đun nước.', timerSeconds: 150 });
    expect(original.steps.map(step => step.clientKey)).toEqual(['s1', 's2']);
  });

  it.each([[-1, 1], [3, -1], [0, -1], [2, 1], [0.5, 1], [0, 2]])('keeps row order for invalid/boundary move %i, %i', (index, delta) => {
    const original = freeze(document());
    expect(moveRow(original.ingredients, index, delta)).toEqual(original.ingredients);
    expect(moveRow([], index, delta)).toEqual([]);
  });

  it('moves only the selected row into a group, including an ungrouped destination', () => {
    const original = freeze(document());
    const grouped = moveIngredientToGroup(original.ingredients, 1, 'Nước dùng');
    expect(grouped.map(row => row.groupName)).toEqual(['Nước dùng', 'Nước dùng', 'Nước dùng']);
    expect(grouped[1]).toEqual({ ...original.ingredients[1], groupName: 'Nước dùng' });
    expect(moveIngredientToGroup(grouped, 0, '')[0]).toEqual({ ...original.ingredients[0], groupName: '' });
    expect(original.ingredients[1].groupName).toBe('');
    expect(moveIngredientToGroup(original.ingredients, -1, 'New')).toEqual(original.ingredients);
  });

  it('groups by normalized name, preserving first appearance and row order within each group', () => {
    const rows = freeze([
      { clientKey: 'a', groupName: ' Nước dùng ' }, { clientKey: 'b', groupName: null },
      { clientKey: 'c', groupName: 'NƯỚC DÙNG'.normalize('NFD') }, { clientKey: 'd', groupName: '   ' },
      { clientKey: 'e', groupName: 'Rau' },
    ]);
    const groups = ingredientGroups(rows);
    expect(groups.map(group => group.name)).toEqual(['Nước dùng', '', 'Rau']);
    expect(groups.map(group => group.rows.map(row => row.clientKey))).toEqual([['a', 'c'], ['b', 'd'], ['e']]);
  });

  it('moves a complete group both ways without reversing or dropping its rows', () => {
    const original = freeze(document());
    const moved = moveIngredientGroup(original.ingredients, 0, 1);
    expect(moved.map(row => row.clientKey)).toEqual(['b', 'a', 'c']);
    expect(moveIngredientGroup(moved, 1, -1).map(row => row.clientKey)).toEqual(['a', 'c', 'b']);
    expect(moveIngredientGroup(original.ingredients, 0, -1)).toEqual(original.ingredients);
    expect(moveIngredientGroup(original.ingredients, 2, -1)).toEqual(original.ingredients);
    expect(moveIngredientGroup([], 0, 1)).toEqual([]);
  });

  it('serializes array order as positions without leaking client/server/display metadata', () => {
    const original = freeze(server(document()));
    const edited = { ...original, ingredients: moveIngredientGroup(original.ingredients, 0, 1), steps: moveRow(original.steps, 1, -1) };
    const payload = JSON.parse(JSON.stringify(draftInput(edited)));
    expect(Object.keys(payload).sort()).toEqual(['equipmentIds', 'general', 'ingredients', 'lastWizardStep', 'steps', 'version', 'video']);
    expect(payload.ingredients.map((row: { ingredientId: number | null }) => row.ingredientId)).toEqual([null, 11, 12]);
    expect(payload.ingredients[0]).toEqual({ ingredientId: null, proposedName: 'Rau mới', groupName: '', quantityText: '', unitId: 26, note: null, optional: true });
    expect(payload.ingredients[1]).toEqual({ ingredientId: 11, groupName: 'Nước dùng', quantityText: '1/2', unitId: 1, note: 'Thái nhỏ', optional: false });
    expect(payload.steps).toEqual([{ content: 'Cho rau vào.', timerSeconds: null }, { content: 'Đun nước.', timerSeconds: 150 }]);
    expect(JSON.stringify(payload)).not.toMatch(/clientKey|ingredientName|proposed"|position|coverImageUrl|updatedAt|lastMessage/);
  });

  it('round-trips all editable fields and current order through a JSON save response', () => {
    const original = document(); original.ingredients = moveIngredientGroup(original.ingredients, 0, 1); original.steps = moveRow(original.steps, 0, 1);
    const payload = JSON.parse(JSON.stringify(draftInput(freeze(original))));
    const response = freeze(server({ ...payload, version: 8 }));
    const reopened = fromRecipeDraft(response);
    expect(JSON.parse(JSON.stringify(draftInput(reopened)))).toEqual({ ...payload, version: 8 });
    expect(reopened).not.toHaveProperty('id'); expect(reopened).not.toHaveProperty('coverImageUrl');
    const keyed = withRowKeys(reopened, original);
    expect(rowKeys(keyed)).toEqual(['b', 'a', 'c']);
    expect(keyed.steps.map(step => step.clientKey)).toEqual(['s2', 's1']);
  });

  it('preserves server ingredient labels for display but excludes them from the next payload', () => {
    const response = freeze(server(document()));
    const reopened = fromRecipeDraft(response);
    expect(reopened.ingredients[0].ingredientName).toBe('Hành lá');
    expect(reopened.ingredients[1].proposed).toBe(true);
    expect(draftInput(reopened).ingredients[0]).not.toHaveProperty('ingredientName');
  });

  it('copies mutable fields so editing a payload or reopened document cannot change its source', () => {
    const response = server(document()); const original = document();
    const reopened = fromRecipeDraft(response); const payload = draftInput(original);
    for (const copy of [reopened, payload]) {
      copy.general.title = 'Changed'; copy.general.methodIds!.push(99); copy.general.tagIds!.push(99);
      copy.ingredients[0].note = 'Changed'; copy.steps[0].timerSeconds = 900; copy.equipmentIds.push(99); copy.video!.url = 'Changed';
    }
    expect(response).toEqual(server(document())); expect(original).toEqual(document());
  });

  it('preserves null/absent optional fields and only trims the video URL when creating an API payload', () => {
    const draft = { ...emptyDraft(), video: { url: ' https://youtu.be/dQw4w9WgXcQ ' } };
    expect(draftInput(freeze(draft)).video).toEqual({ url: 'https://youtu.be/dQw4w9WgXcQ' });
    expect(draft.video.url).toBe(' https://youtu.be/dQw4w9WgXcQ ');
    expect(draftInput({ ...emptyDraft(), video: undefined }).video).toBeUndefined();
    expect(fromRecipeDraft(server(emptyDraft())).video).toBeNull();
  });
});
