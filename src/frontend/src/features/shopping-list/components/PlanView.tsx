import { useState } from 'react';
import { MEAL_NAMES, shortDayLabel, type PlanDish, type PlanEntry, type PlanGroup } from '../services/byDay';
import { formatQuantity } from '../services/format';
import type { ShoppingList, ShoppingListItem } from '../services/types';
import { Icon } from './Icon';

interface RowProps {
  isItemChecked: (item: ShoppingListItem) => boolean;
  onToggle: (clientUuid: string) => void;
  onOpen: (item: ShoppingListItem) => void;
  pendingChecked: ReadonlySet<string>;
  /** History: ticks are shown but cannot be changed. */
  readOnly?: boolean;
}

function quantityLabel(item: ShoppingListItem, quantity: number | null, unit: string | null): string {
  const label = formatQuantity(quantity, unit);
  return item.isManuallyEdited ? `${label} (đã sửa)` : label;
}

/** One ingredient line: tick, name (opens where it comes from), amount, and "dùng chung" when other dishes need it. */
function ItemRow({ entry, isItemChecked, onToggle, onOpen, pendingChecked, readOnly }: RowProps & { entry: PlanEntry }) {
  const { item, quantity, unit, sharedWith } = entry;
  const checked = isItemChecked(item);
  return (
    <li className={`sl-row${checked ? ' is-checked' : ''}`}>
      <label className="sl-row__box">
        <input
          type="checkbox"
          aria-label={item.displayName}
          checked={checked}
          disabled={readOnly || pendingChecked.has(item.clientUuid)}
          onChange={() => onToggle(item.clientUuid)}
        />
      </label>
      {readOnly ? (
        <span className="sl-row__name">
          {item.displayName}
          {sharedWith > 0 && <span className="sl-row__shared">{`dùng chung ${sharedWith + 1} món`}</span>}
        </span>
      ) : (
        <button type="button" className="sl-row__name" onClick={() => onOpen(item)}>
          {item.displayName}
          {sharedWith > 0 && <span className="sl-row__shared">{`dùng chung ${sharedWith + 1} món`}</span>}
        </button>
      )}
      <span className="sl-row__qty">{quantityLabel(item, quantity, unit)}</span>
    </li>
  );
}

function DishCard({ dish, ...row }: RowProps & { dish: PlanDish }) {
  const [open, setOpen] = useState(true);
  const [coverFailed, setCoverFailed] = useState(false);
  const left = dish.entries.filter((e) => !row.isItemChecked(e.item)).length;
  const done = left === 0;
  const meta = [dish.meal && MEAL_NAMES[dish.meal], dish.servings && `${dish.servings.toLocaleString('vi-VN')} người`].filter(Boolean).join(' · ');
  return (
    <section className={`sl-dish${done ? ' is-done' : ''}`} aria-label={dish.title}>
      <button type="button" className="sl-dish__head" aria-expanded={open} onClick={() => setOpen(!open)}>
        <span className="sl-dish__media">
          {dish.coverUrl && !coverFailed ? (
            <img src={dish.coverUrl} alt="" loading="lazy" onError={() => setCoverFailed(true)} />
          ) : (
            <Icon name={dish.key === 'custom' ? 'plus' : 'bag'} />
          )}
        </span>
        <span className="sl-dish__title">
          <strong>{dish.title}</strong>
          {meta && <small>{meta}</small>}
        </span>
        <span className={`sl-dish__count${done ? ' is-done' : ''}`}>
          {done ? '✓ Đã đủ' : `${dish.entries.length - left}/${dish.entries.length}`}
        </span>
        <span className="sl-dish__chevron" aria-hidden="true">{open ? '▾' : '▸'}</span>
      </button>
      {open && (
        <ul className="sl-dish__items">
          {dish.entries.map((entry) => (
            <ItemRow key={entry.item.clientUuid} entry={entry} {...row} />
          ))}
        </ul>
      )}
    </section>
  );
}

function GroupBlock({ group, ...row }: RowProps & { group: PlanGroup }) {
  const entries = group.dishes.flatMap((d) => d.entries);
  const bought = entries.filter((e) => row.isItemChecked(e.item)).length;
  return (
    <section className="sl-group" aria-label={group.label}>
      <header className="sl-group__head">
        <h2 className="wk-h3">
          {group.label}
          {group.dateLabel && <span className="sl-group__date">{group.dateLabel}</span>}
        </h2>
        <span className="wk-small wk-muted">
          {group.kind === 'custom' ? `${entries.length} món đồ` : `${group.dishes.length} món`} · {bought}/{entries.length} đã mua
        </span>
      </header>
      <div className="sl-group__dishes">
        {group.dishes.map((dish) => (
          <DishCard key={dish.key} dish={dish} {...row} />
        ))}
      </div>
    </section>
  );
}

/** "Theo món": a tab per day of the plan (and "Món lẻ", "Đồ tự thêm"), every dish a card with its own ingredients. */
export function ByDishView({ groups, showAll, ...row }: RowProps & { groups: PlanGroup[]; showAll: boolean }) {
  const [tab, setTab] = useState('all');
  const active = groups.some((g) => g.key === tab) ? tab : 'all';
  const shown = showAll || active === 'all' ? groups : groups.filter((g) => g.key === active);
  return (
    <div className="sl-plan">
      {groups.length > 1 && (
        <div className="sl-tabs wx-print-hide" role="tablist" aria-label="Lọc theo ngày">
          {[{ key: 'all', text: 'Tất cả' }, ...groups.map((g) => ({ key: g.key, text: shortDayLabel(g) }))].map((t) => (
            <button key={t.key} type="button" role="tab" aria-selected={active === t.key} onClick={() => setTab(t.key)}>
              {t.text}
            </button>
          ))}
        </div>
      )}
      {shown.map((group) => (
        <GroupBlock key={group.key} group={group} {...row} />
      ))}
    </div>
  );
}

/** "Đi chợ": every item once with its total, by aisle, the way the market is walked. */
export function ByAisleView({ list, ...row }: RowProps & { list: ShoppingList }) {
  return (
    <div className="sl-plan">
      {list.aisleGroups
        .filter((g) => g.items.length > 0)
        .map((group) => {
          const bought = group.items.filter(row.isItemChecked).length;
          return (
            <section key={group.aisleId} className="sl-dish" aria-label={group.aisleName}>
              <header className="sl-dish__head sl-dish__head--static">
                <span className="sl-dish__title">
                  <strong>{group.aisleName}</strong>
                </span>
                <span className={`sl-dish__count${bought === group.items.length ? ' is-done' : ''}`}>
                  {`${bought}/${group.items.length}`}
                </span>
              </header>
              <ul className="sl-dish__items">
                {group.items.map((item) => (
                  <ItemRow
                    key={item.clientUuid}
                    entry={{ item, quantity: item.displayQuantity, unit: item.displayUnit, sharedWith: 0 }}
                    {...row}
                  />
                ))}
              </ul>
            </section>
          );
        })}
    </div>
  );
}
