import { useState } from 'react';
import { MEAL_NAMES, shortDayLabel, type PlanDish, type PlanEntry, type PlanGroup } from '../services/byDay';
import { formatQuantity } from '../services/format';
import type { ShoppingList, ShoppingListItem } from '../services/types';
import { Icon } from './Icon';
import { aisleIcon } from './iconPaths';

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

/** One ingredient line: anywhere on it ticks it; the button at its end opens where it comes from. */
function ItemRow({ entry, isItemChecked, onToggle, onOpen, pendingChecked, readOnly }: RowProps & { entry: PlanEntry }) {
  const { item, quantity, unit, sharedWith } = entry;
  const checked = isItemChecked(item);
  return (
    <li className={`sl-row${checked ? ' is-checked' : ''}`}>
      <label className="sl-row__tick">
        <input
          type="checkbox"
          aria-label={item.displayName}
          checked={checked}
          disabled={readOnly || pendingChecked.has(item.clientUuid)}
          onChange={() => onToggle(item.clientUuid)}
        />
        <span className="sl-row__name">
          <span>{item.displayName}</span>
          {sharedWith > 0 && <small>{`dùng chung ${sharedWith + 1} món`}</small>}
        </span>
        <span className="sl-row__qty">{quantityLabel(item, quantity, unit)}</span>
      </label>
      {!readOnly && (
        <button type="button" className="sl-row__more wx-print-hide" aria-label={`Chi tiết: ${item.displayName}`} onClick={() => onOpen(item)}>
          <Icon name="chevronRight" />
        </button>
      )}
    </li>
  );
}

function Count({ bought, total }: { bought: number; total: number }) {
  const done = bought === total;
  return (
    <span className={`sl-dish__count${done ? ' is-done' : ''}`}>
      {done ? (
        <>
          <Icon name="check" className="wk-icon--16" />
          Đã đủ
        </>
      ) : (
        `${bought}/${total}`
      )}
    </span>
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
            <Icon name="bag" />
          )}
        </span>
        <span className="sl-dish__title">
          <strong>{dish.title}</strong>
          {meta && <small>{meta}</small>}
        </span>
        <Count bought={dish.entries.length - left} total={dish.entries.length} />
        <span className="wx-chevron">
          <Icon name="chevronDown" />
        </span>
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

/** A day with its dishes; the items typed in belong to no dish, so they are one card without a dish header. */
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
        <Count bought={bought} total={entries.length} />
      </header>
      {group.kind === 'custom' ? (
        <div className="sl-dish">
          <ul className="sl-dish__items sl-dish__items--flow">
            {entries.map((entry) => (
              <ItemRow key={entry.item.clientUuid} entry={entry} {...row} />
            ))}
          </ul>
        </div>
      ) : (
        <div className="sl-group__dishes">
          {group.dishes.map((dish) => (
            <DishCard key={dish.key} dish={dish} {...row} />
          ))}
        </div>
      )}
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
  const aisles = list.aisleGroups.filter((g) => g.items.length > 0);
  // one aisle fills the page with its rows in columns; several share the columns
  const only = aisles.length === 1;
  return (
    <div className={only ? 'sl-all' : 'sl-aisles'}>
      {aisles.map((group) => {
        const bought = group.items.filter(row.isItemChecked).length;
        // ingredients without a known aisle all land in GENERAL: "Đồ dùng khác" would be a wrong name for a whole list
        const name = only && group.aisleCode === 'GENERAL' ? 'Tất cả nguyên liệu' : group.aisleName;
        return (
          <section key={group.aisleId} className="sl-dish" aria-label={name}>
            <header className="sl-dish__head sl-dish__head--static">
              <Icon name={aisleIcon(group.aisleCode)} />
              <h2 className="sl-dish__title">{name}</h2>
              <Count bought={bought} total={group.items.length} />
            </header>
            <ul className={`sl-dish__items${only ? ' sl-dish__items--flow' : ''}`}>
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
