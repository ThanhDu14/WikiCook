import { detailText } from '../strings.vi';
export interface IngredientDisplayGroup {
  key: string;
  name: string | null;
  rows: { key: string; line: string; note?: string | null; optional?: boolean }[];
}

/** Shared reader presentation. Draft previews have no checklist or shopping-list side effects. */
export function IngredientGroups({ groups, checkable = false, headingLevel = 3 }: {
  groups: IngredientDisplayGroup[]; checkable?: boolean; headingLevel?: 3 | 4;
}) {
  const Heading = headingLevel === 3 ? 'h3' : 'h4';
  return <>{groups.map(group => (
    <div key={group.key} className="sx-stack wx-ingredient-group" style={{ gap: 4 }}>
      {group.name && <Heading className="wk-small wk-muted">{group.name}</Heading>}
      <ul aria-label={group.name ?? undefined}
        style={{ listStyle: 'none', margin: 0, padding: 0, display: 'grid', gap: 0 }}>
        {group.rows.map(row => {
          const text = <span className="wx-ingredient-text">{row.line}{row.optional && <span className="wk-muted"> {detailText.optional}</span>}</span>;
          return <li key={row.key}>
            {checkable
              ? <label className="wk-check"><input type="checkbox" />{text}</label>
              : <div className="wk-check wx-ingredient-line">{text}</div>}
            {row.note && <p className="wk-small wk-muted" style={{ margin: `0 0 4px ${checkable ? 32 : 0}px` }}>{row.note}</p>}
          </li>;
        })}
      </ul>
    </div>
  ))}</>;
}
