import type { IngredientDisplayGroup } from '@/features/recipe-detail/components/IngredientGroups';
import { scaleQuantity } from '@/features/shopping-list/hooks/useIngredientAggregation';
import { formatQuantity } from '@/features/shopping-list/services/format';
import { ingredientGroups, parseQuantity } from '../model';
import type { DraftInput, EditorOptions } from '../model';

/** Match the reader at base servings, preserving the editable document and invalid text for correction. */
export function reviewIngredientGroups(draft: DraftInput, options: EditorOptions): IngredientDisplayGroup[] {
  return ingredientGroups(draft.ingredients).map(group => ({
    key: group.key, name: group.name || null,
    rows: group.rows.map((row, index) => {
      const unit = options.units.find(option => option.id === row.unitId);
      const quantity = unit?.requiresQuantity === false ? null : parseQuantity(row.quantityText ?? '');
      const scaled = scaleQuantity(quantity, unit?.name ?? null, 1);
      const name = row.ingredientName ?? row.proposedName ?? '';
      const amount = unit?.requiresQuantity === false ? '' : row.quantityText?.trim();
      const line = quantity == null
        ? [name, amount, unit?.name].filter(Boolean).join(' ')
        : `${formatQuantity(scaled.quantity, scaled.unit)} ${name}`;
      return { key: row.clientKey ?? `${group.key}-${index}`, line, note: row.note, optional: row.optional ?? false };
    }),
  }));
}
