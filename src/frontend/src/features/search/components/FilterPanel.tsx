import { useId, useState } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { countFilters, VALID_CALORIE_RANGES } from '../lib/searchState';
import { strings } from '../strings.vi';
import type { CalorieRange, Difficulty, DietFilter, SearchOptions, SearchState, TimeRange } from '../types';

export interface FilterPanelProps {
  options: SearchOptions;
  selected: SearchState;
  onChange: (next: SearchState) => void;
  variant?: 'sidebar' | 'sheet';
  className?: string;
}

/** Choices shown before "Xem thêm" in a long group; chosen ones are always shown. */
const FOLDED = 6;

type Choice = { value: string; label: string; active: boolean };

/**
 * One group of chips (W-SR02) behind its heading, which names the chosen ones while the group is closed. NFR-002 keeps
 * every chip a 44 px touch target.
 */
function ChipGroup({ label, choices, onToggle, startOpen = false }: {
  label: string;
  choices: Choice[];
  onToggle: (value: string) => void;
  startOpen?: boolean;
}) {
  const bodyId = useId();
  const chosen = choices.filter((c) => c.active);
  const [open, setOpen] = useState(startOpen || chosen.length > 0);
  const [all, setAll] = useState(false);
  if (choices.length === 0) return null;
  const foldable = choices.length > FOLDED + 1;
  const shown = !foldable || all ? choices : choices.filter((c, i) => i < FOLDED || c.active);
  const hidden = choices.length - shown.length;
  return (
    <div className="wx-filter">
      <h3 className="wx-filter__head">
        <button type="button" aria-expanded={open} aria-controls={bodyId} onClick={() => setOpen(!open)}>
          <span className="wx-filter__label">
            <span>{label}</span>{' '}
            {!open && chosen.length > 0 && <span className="wx-filter__chosen">{chosen.map((c) => c.label).join(', ')}</span>}
          </span>
          <span className="wx-chevron">
            <Icon name="chevronDown" />
          </span>
        </button>
      </h3>
      <div id={bodyId} hidden={!open}>
        <div className="wx-filter__body">
          <div className="wk-chips">
            {shown.map((c) => (
              <button
                key={c.value}
                type="button"
                className={`wk-chip${c.active ? ' wk-chip--active' : ''}`}
                aria-pressed={c.active}
                onClick={() => onToggle(c.value)}
                style={{ minHeight: '44px' }}
              >
                {c.label}
              </button>
            ))}
          </div>
          {foldable && (all || hidden > 0) ? (
            <button type="button" className="wk-link wk-small wx-filter-more" onClick={() => setAll(!all)}>
              {all ? strings.filters.showLess : strings.filters.showMore(hidden)}
            </button>
          ) : null}
        </div>
      </div>
    </div>
  );
}

export function FilterPanel({ options, selected, onChange, variant = 'sidebar', className = '' }: FilterPanelProps) {
  const toggleSingle = <K extends 'time' | 'diet' | 'calories'>(key: K, value: NonNullable<SearchState[K]>) => {
    const next = { ...selected };
    if (selected[key] !== value) next[key] = value;
    else delete next[key];
    onChange(next);
  };

  const toggleMulti = (key: 'cuisine' | 'category' | 'difficulty' | 'method', value: string) => {
    const current = (selected[key] as string[] | undefined) ?? [];
    const values = current.includes(value) ? current.filter((v) => v !== value) : [...current, value];
    const next = { ...selected };
    if (values.length > 0) (next[key] as unknown) = values;
    else delete next[key];
    onChange(next);
  };

  const multi = (key: 'cuisine' | 'category' | 'method', items: { slug: string; name: string }[] | undefined) =>
    (items ?? []).map((i) => ({ value: i.slug, label: i.name, active: selected[key]?.includes(i.slug) ?? false }));

  const groups = (
    <>
      <ChipGroup
        startOpen
        label={strings.filters.timeGroup}
        choices={(options.timeRanges ?? []).map((time) => ({
          value: time,
          label: strings.timeRange[time],
          active: selected.time === time,
        }))}
        onToggle={(v) => toggleSingle('time', v as TimeRange)}
      />
      <ChipGroup label={strings.filters.cuisineGroup} choices={multi('cuisine', options.cuisines)} onToggle={(v) => toggleMulti('cuisine', v)} />
      <ChipGroup
        startOpen
        label={strings.filters.difficultyGroup}
        choices={(options.difficulties ?? []).map((d) => ({
          value: d,
          label: strings.difficulty[d] ?? d,
          active: selected.difficulty?.includes(d as Difficulty) ?? false,
        }))}
        onToggle={(v) => toggleMulti('difficulty', v)}
      />
      <ChipGroup label={strings.filters.categoryGroup} choices={multi('category', options.categories)} onToggle={(v) => toggleMulti('category', v)} />
      <ChipGroup label={strings.filters.methodGroup} choices={multi('method', options.methods)} onToggle={(v) => toggleMulti('method', v)} />
      {/* Fixed bands of the AI estimate of 090, not an option of 020 (US6-1, FR-016). */}
      <ChipGroup
        label={strings.filters.calorieGroup}
        choices={VALID_CALORIE_RANGES.map((band) => ({
          value: band,
          label: strings.calorieRange[band],
          active: selected.calories === band,
        }))}
        onToggle={(v) => toggleSingle('calories', v as CalorieRange)}
      />
      <ChipGroup
        label={strings.filters.dietGroup}
        choices={(options.diets ?? []).map((d) => ({ value: d, label: strings.diet[d] ?? d, active: selected.diet === d }))}
        onToggle={(v) => toggleSingle('diet', v as DietFilter)}
      />
    </>
  );

  // the sheet has its own title and buttons
  if (variant === 'sheet') return <div className={className}>{groups}</div>;

  return (
    <aside className={`wx-panel wx-aside wx-filters ${className}`} aria-label={strings.filters.title}>
      <div className="sx-between wx-filters__head">
        <h2 className="wk-h3">{strings.filters.title}</h2>
        {countFilters(selected) > 0 && (
          <button className="wk-link wk-small" type="button" onClick={() => onChange({})}>
            {strings.filters.reset}
          </button>
        )}
      </div>
      {groups}
    </aside>
  );
}
