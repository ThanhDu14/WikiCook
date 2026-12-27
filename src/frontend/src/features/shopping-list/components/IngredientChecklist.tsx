export interface IngredientChoice {
  ingredientId: number;
  name: string;
  amount: string;
  isStaple: boolean;
  selected: boolean;
}

/** The review before an import: one line per ingredient, the whole line ticks it. */
export function IngredientChecklist({ rows, onToggle }: { rows: IngredientChoice[]; onToggle: (ingredientId: number) => void }) {
  return (
    <ul className="sl-review">
      {rows.map((row) => (
        <li key={row.ingredientId}>
          <label className="sl-review__row">
            <input type="checkbox" aria-label={row.name} checked={row.selected} onChange={() => onToggle(row.ingredientId)} />
            <span className="sl-review__name">
              {row.name}
              {row.isStaple && <small>gia vị cơ bản</small>}
            </span>
            <span className="sl-row__qty">{row.amount}</span>
          </label>
        </li>
      ))}
    </ul>
  );
}
