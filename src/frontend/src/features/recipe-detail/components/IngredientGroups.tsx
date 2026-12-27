import { detailText } from '../strings.vi';
export interface IngredientDisplayGroup {
  key: string;
  name: string | null;
  rows: { key: string; name: string; amount: string; note?: string | null; optional?: boolean }[];
}

/** Shared reader presentation. Draft previews have no checklist or shopping-list side effects. */
export function IngredientGroups({ groups, checkable = false, headingLevel = 3 }: {
  groups: IngredientDisplayGroup[]; checkable?: boolean; headingLevel?: 3 | 4;
}) {
  const Heading = headingLevel === 3 ? 'h3' : 'h4';
  return <>{groups.map(group => (
    <div key={group.key} className="sx-stack wx-ingredient-group" style={{ gap: 4 }}>
      {group.name && <Heading className="wx-ingredient-group__name">{group.name}</Heading>}
      <ul aria-label={group.name ?? undefined}>
        {group.rows.map(row => {
          const text = <>
            <span className="wx-ingredient-text">{row.name}{row.optional && <span className="wk-muted"> {detailText.optional}</span>}
              {row.note && <>{' '}<small className="wx-ingredient-note">{row.note}</small></>}</span>
            {/* the space keeps the two apart when read aloud or copied */}
            {row.amount && <>{' '}<span className="wx-ingredient-amount">{row.amount}</span></>}
          </>;
          return <li key={row.key}>
            {checkable
              ? <label className="wk-check"><input type="checkbox" />{text}</label>
              : <div className="wk-check wx-ingredient-line">{text}</div>}
          </li>;
        })}
      </ul>
    </div>
  ))}</>;
}
