import React from 'react';
import type { IngredientRowId, IngredientSnapshot } from '../domain/sessionModel';

export interface IngredientChecksProps {
  ingredients: IngredientSnapshot[];
  checkedRowIds: IngredientRowId[];
  onToggle: (rowId: IngredientRowId) => void;
}

/** Ingredients to tick off while cooking; the whole row is the target. */
export function IngredientChecks({ ingredients, checkedRowIds, onToggle }: IngredientChecksProps): React.ReactElement {
  return (
    <ul className="ck-ings">
      {ingredients.map((ing) => {
        const isChecked = checkedRowIds.includes(ing.rowId);
        const amount = ing.amountText || (ing.quantity ? `${ing.quantity} ${ing.unitName}`.trim() : '');
        return (
          <li key={ing.rowId} className={isChecked ? 'is-checked' : undefined}>
            <label>
              <input type="checkbox" checked={isChecked} aria-label={ing.name} onChange={() => onToggle(ing.rowId)} />
              <span className="ck-ings__name">{ing.name}</span>
              {amount && <span className="ck-ings__qty">{amount}</span>}
              {ing.note && <small>{ing.note}</small>}
            </label>
          </li>
        );
      })}
    </ul>
  );
}
