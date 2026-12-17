import { useState } from 'react';
import { VALID_CALORIE_RANGES } from '../lib/searchState';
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

/** One labelled group of chips (W-SR02); NFR-002 keeps every chip a 44 px touch target. */
function ChipGroup({ label, choices, onToggle }: { label: string; choices: Choice[]; onToggle: (value: string) => void }) {
  const [open, setOpen] = useState(false);
  if (choices.length === 0) return null;
  const foldable = choices.length > FOLDED + 1;
  const shown = !foldable || open ? choices : choices.filter((c, i) => i < FOLDED || c.active);
  const hidden = choices.length - shown.length;
  return (
    <div className="sx-stack" style={{ gap: 8 }}>
      <p className="wk-label">{label}</p>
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
      {foldable && (open || hidden > 0) ? (
        <button type="button" className="wk-link wk-small wx-filter-more" onClick={() => setOpen(!open)}>
          {open ? strings.filters.showLess : strings.filters.showMore(hidden)}
        </button>
      ) : null}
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

  if (variant === 'sheet') {
    return (
      <div className={`sx-stack ${className}`} style={{ gap: 16 }}>
        <h2 className="wk-h3">{strings.filters.title}</h2>
        {groups}
      </div>
    );
  }

  return (
    <aside className={`wx-panel wx-aside ${className}`} aria-label={strings.filters.title}>
      <div className="sx-between">
        <h2 className="wk-h3">{strings.filters.title}</h2>
        <button className="wk-link wk-small" type="button" onClick={() => onChange({})}>
          {strings.filters.reset}
        </button>
      </div>
      {groups}
    </aside>
  );
}
