import { editorText } from './strings.vi';
import { VideoPlayer } from '@/features/recipe-detail/components/VideoPlayer';
import { Icon } from '@/shared/ui/Icon';
import { Children, cloneElement, isValidElement, useEffect, useId, useState, type ChangeEvent, type ReactNode } from 'react';
import { recipeEditorApi } from './api';
import { difficultyNames, issueMessage, videoPreview } from './model';
import { ingredientGroups, moveIngredientGroup, moveIngredientToGroup, moveRow } from './lib/draftDocument';
import type { Difficulty, EditorOptions, General, Ingredient, IngredientSuggestion, Issue, Option, Step } from './model';

type ErrorAt = (name: string) => Issue | undefined;

function Field({ label, issue, children }: { label: string; issue?: Issue; children: ReactNode }) {
  const id = useId();
  const errorId = `${id}-error`;
  return <div className={`wk-field re-field${issue ? ' is-error' : ''}`}>
    <label className="wk-label" htmlFor={id}>{label}</label>
    {Children.map(children, child => isValidElement<Record<string, unknown>>(child) &&
      ['input', 'textarea', 'select'].includes(String(child.type)) ? cloneElement(child, {
        id, 'aria-invalid': Boolean(issue),
        'aria-describedby': [child.props['aria-describedby'], issue ? errorId : undefined].filter(Boolean).join(' ') || undefined,
      }) : child)}
    {issue && <small id={errorId} className="wk-error" role="alert">{issueMessage(issue)}</small>}
  </div>;
}

function CountedText({ label, value, limit, change, issue, rows, placeholder }: {
  label: string; value?: string | null; limit: number; change: (value: string) => void;
  issue?: Issue; rows?: number; placeholder?: string;
}) {
  const id = useId();
  const attributes = {
    value: value ?? '', maxLength: limit, placeholder, 'aria-describedby': id,
    'aria-invalid': Boolean(issue),
    onChange: (event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => change(event.target.value),
  };
  return <div className="re-counted">
    <Field label={label} issue={issue}>
      {rows ? <textarea className="wk-textarea" {...attributes} rows={rows} /> : <input className="wk-input" {...attributes} />}
    </Field>
    <small id={id} className="wk-helper re-counter">{(value ?? '').length}/{limit} {editorText.characters}</small>
  </div>;
}

function Pick({ label, options, value, change, issue }: { label: string; options: { id: number | string; name: string }[]; value?: number | string | null; change: (value: string) => void; issue?: Issue }) {
  return (
    <Field label={label} issue={issue}>
      <select className="wk-select" value={value ?? ''} onChange={event => change(event.target.value)} aria-invalid={Boolean(issue)}>
        <option value="">{editorText.choose} {label.toLocaleLowerCase('vi')}</option>
        {options.map(option => <option key={option.id} value={option.id}>{option.name}</option>)}
      </select>
    </Field>
  );
}

export function Picks({ label, options, selected = [], change, limit, issue }: { label: string; options: Option[]; selected?: number[]; change: (values: number[]) => void; limit?: number; issue?: Issue }) {
  return (
    <fieldset className="re-picks">
      <legend>{label}</legend>
      <div className="re-pick-list">
        {options.map(({ id, name }) => {
          const on = selected.includes(id);
          return (
            <label className={`wk-chip re-chip${on ? ' wk-chip--active' : ''}`} key={id}>
              <input type="checkbox" className="re-hidden-input" checked={on} disabled={limit != null && selected.length >= limit && !on}
                onChange={event => change(event.target.checked ? [...selected, id] : selected.filter(value => value !== id))} />
              {on && <Icon name="check" size={16} />}
              {name}
            </label>
          );
        })}
      </div>
      {issue && <small className="wk-error" role="alert">{issueMessage(issue)}</small>}
    </fieldset>
  );
}

function NumberField({ label, value, set, min, max, issue }: { label: string; value?: number | null; set: (value: number | null) => void; min: number; max: number; issue?: Issue }) {
  return <Field label={label} issue={issue}>
    <input className="wk-input" type="number" min={min} max={max} value={value ?? ''} aria-invalid={Boolean(issue)}
      onChange={event => set(Number.isNaN(event.target.valueAsNumber) ? null : event.target.valueAsNumber)} />
  </Field>;
}

const difficulties = Object.entries(difficultyNames).map(([id, name]) => ({ id, name }));

function DifficultyPick({ value, change, issue }: { value?: Difficulty | null; change: (value: Difficulty) => void; issue?: Issue }) {
  return <div className={`wk-field re-field${issue ? ' is-error' : ''}`} role="group" aria-label={editorText.difficulty}>
    <span className="wk-label">{editorText.difficulty}</span>
    <div className="wk-segmented re-segmented">
      {difficulties.map(({ id, name }) => (
        <button key={id} type="button" aria-pressed={value === id} onClick={() => change(id as Difficulty)}>{name}</button>
      ))}
    </div>
    {issue && <small className="wk-error" role="alert">{issueMessage(issue)}</small>}
  </div>;
}

function CoverDrop({ cover, onCover, saving, issue }: { cover?: string | null; onCover: (file: File) => void; saving: boolean; issue?: Issue }) {
  const id = useId();
  const [over, setOver] = useState(false);
  return <div className="wk-field re-field">
    <span className="wk-label">{editorText.cover}</span>
    <label htmlFor={id} className={`re-drop${over ? ' is-over' : ''}${issue ? ' is-error' : ''}${cover ? ' has-cover' : ''}`}
      onDragOver={event => { event.preventDefault(); setOver(true); }} onDragLeave={() => setOver(false)}
      onDrop={event => { event.preventDefault(); setOver(false); const file = event.dataTransfer.files?.[0]; if (file && !saving) onCover(file); }}>
      {cover ? <>
        <img src={cover} alt={editorText.coverAlt} />
        <span className="re-drop__change"><Icon name="camera" size={16} />{editorText.coverChange}</span>
      </> : <>
        <span className="re-drop__icon"><Icon name="camera" /></span>
        <span className="re-drop__text">{editorText.coverAdd}</span>
        <small className="re-drop__hint">{editorText.coverDrop} · {editorText.coverHint}</small>
      </>}
      <input id={id} className="re-hidden-input" type="file" accept="image/jpeg,image/png,image/webp" disabled={saving} aria-invalid={Boolean(issue)}
        aria-label={editorText.cover}
        onChange={event => { const file = event.currentTarget.files?.[0]; if (file) onCover(file); }} />
    </label>
    {issue && <small className="wk-error" role="alert">{issueMessage(issue)}</small>}
  </div>;
}

export function GeneralFields({ value, options, change, cover, onCover, errorAt, saving }: {
  value: General; options: EditorOptions; change: (value: General) => void; cover?: string | null;
  onCover: (file: File) => void; errorAt: ErrorAt; saving: boolean;
}) {
  return (
    <div className="re-stack">
      <div className="re-general-top">
        <CoverDrop cover={cover} onCover={onCover} saving={saving} issue={errorAt('cover')} />
        <div className="re-stack">
          <CountedText label={editorText.title} value={value.title} limit={100} placeholder={editorText.titlePlaceholder}
            change={title => change({ ...value, title })} issue={errorAt('general.title')} />
          <CountedText label={editorText.description} value={value.description} limit={500} rows={5} issue={errorAt('general.description')}
            change={description => change({ ...value, description })} />
        </div>
      </div>
      <div className="re-grid re-grid--3">
        <Pick label={editorText.cuisine} options={options.cuisines} value={value.cuisineId} issue={errorAt('general.cuisineId')}
          change={id => change({ ...value, cuisineId: id ? Number(id) : null })} />
        <Pick label={editorText.category} options={options.categories} value={value.categoryId} issue={errorAt('general.categoryId')}
          change={id => change({ ...value, categoryId: id ? Number(id) : null })} />
        <DifficultyPick value={value.difficulty} issue={errorAt('general.difficulty')}
          change={difficulty => change({ ...value, difficulty })} />
        <NumberField label={editorText.prepMinutes} min={0} max={1440} value={value.prepTimeMinutes} issue={errorAt('general.prepTimeMinutes')}
          set={prepTimeMinutes => change({ ...value, prepTimeMinutes })} />
        <NumberField label={editorText.cookMinutes} min={0} max={1440} value={value.cookTimeMinutes} issue={errorAt('general.cookTimeMinutes')}
          set={cookTimeMinutes => change({ ...value, cookTimeMinutes })} />
        <NumberField label={editorText.servings} min={1} max={50} value={value.servings} issue={errorAt('general.servings')}
          set={servings => change({ ...value, servings })} />
      </div>
      <Picks label={editorText.methods} options={options.methods} selected={value.methodIds} issue={errorAt('general.methodIds')}
        change={methodIds => change({ ...value, methodIds })} />
      <Picks label={editorText.tags} options={options.tags} selected={value.tagIds} limit={10} issue={errorAt('general.tagIds')} change={tagIds => change({ ...value, tagIds })} />
    </div>
  );
}

function IngredientName({ row, change, issue, offline }: { row: Ingredient; change: (row: Ingredient) => void; issue?: Issue; offline: boolean }) {
  const id = useId();
  const query = row.ingredientId ? row.ingredientName ?? '' : row.proposedName ?? '';
  const [suggestions, setSuggestions] = useState<{ query: string; items: IngredientSuggestion[] }>();
  const [expanded, setExpanded] = useState(false);
  const isProposed = Boolean(row.proposed);
  useEffect(() => {
    const value = query.trim();
    if (!expanded || row.ingredientId || isProposed || !value || offline) return;
    let ignore = false;
    const timer = window.setTimeout(() => {
      void recipeEditorApi.suggestions(value).then(({ items }) => {
        if (!ignore) setSuggestions({ query: value, items });
      }).catch(() => { if (!ignore) setSuggestions(undefined); });
    }, 250);
    return () => { ignore = true; window.clearTimeout(timer); };
  }, [expanded, isProposed, offline, query, row.ingredientId]);

  const searched = !offline && suggestions?.query === query.trim();
  const items = searched ? suggestions.items : [];
  const canPropose = expanded && !isProposed && !row.ingredientId && query.trim()
    && (offline || (searched && items.length === 0));
  return (
    <div className="re-ingredient-name">
      <Field label={editorText.ingredientName} issue={issue}>
        <input className="wk-input" value={query} maxLength={100} placeholder={editorText.searchIngredient}
          aria-invalid={Boolean(issue)} aria-describedby={query && !row.ingredientId && !isProposed ? id : undefined}
          onFocus={() => setExpanded(true)} onKeyDown={event => { if (event.key === 'Escape') setExpanded(false); }}
          onChange={event => {
            setExpanded(true);
            change({ ...row, ingredientId: null, ingredientName: undefined, proposed: false, proposedName: event.target.value });
          }} />
      </Field>
      {expanded && !row.ingredientId && items.length > 0 && (
        <ul className="re-suggestions" aria-label={editorText.suggestions}>
          {items.map(item => (
            <li key={item.id}><button type="button" onClick={() => {
              change({ ...row, ingredientId: item.id, ingredientName: item.name, proposed: item.proposed, proposedName: null });
              setExpanded(false);
            }}>{item.name}{item.proposed ? editorText.pendingSuffix : ''}</button></li>
          ))}
        </ul>
      )}
      {canPropose && <button type="button" className="wk-link" onClick={() => {
        change({ ...row, proposed: true, proposedName: query.trim() });
        setExpanded(false);
      }}>{editorText.propose(query.trim())}</button>}
      {isProposed && <small className="wk-badge wk-badge--revision">{editorText.proposed}</small>}
      {!row.ingredientId && !isProposed && query && <small id={id}>{editorText.chooseIngredient}</small>}
    </div>
  );
}

function RowActions({ index, total, shift, remove }: { index: number; total: number; shift: (delta: number) => void; remove?: () => void }) {
  return <div className="re-row-actions">
    <button type="button" className="re-icon-btn" aria-label={editorText.up} title={editorText.up} disabled={index === 0} onClick={() => shift(-1)}><Icon name="arrowUp" /></button>
    <button type="button" className="re-icon-btn" aria-label={editorText.down} title={editorText.down} disabled={index === total - 1} onClick={() => shift(1)}><Icon name="arrowDown" /></button>
    {remove && <button type="button" className="re-icon-btn re-icon-btn--danger" aria-label={editorText.remove} title={editorText.remove} onClick={remove}><Icon name="trash" /></button>}
  </div>;
}

export function IngredientFields({ rows, options, change, errorAt, warnings, offline }: {
  rows: Ingredient[]; options: EditorOptions; change: (rows: Ingredient[]) => void; errorAt: ErrorAt; warnings: Issue[]; offline: boolean;
}) {
  const groups = ingredientGroups(rows);
  return <div className="re-stack">
    {groups.some(group => group.name) && <fieldset className="re-item">
      <legend>{editorText.groupOrder}</legend>
      {groups.map((group, index) => <div key={group.key} className="re-group" role="group" aria-label={group.name || editorText.ungrouped}>
        {group.name ? <input className="wk-input" type="text" aria-label={editorText.renameGroup(group.name)} defaultValue={group.name} maxLength={60}
          onKeyDown={event => { if (event.key === 'Enter') event.currentTarget.blur(); }}
          onBlur={event => {
            const groupName = event.currentTarget.value.trim();
            if (groupName !== group.name) change(rows.map(row => group.rows.includes(row) ? { ...row, groupName } : row));
          }} /> : <span>{editorText.ungrouped}</span>}
        <RowActions index={index} total={groups.length}
          shift={delta => change(moveIngredientGroup(rows, index, delta))} />
      </div>)}
    </fieldset>}
    {rows.map((row, index) => {
      const replace = (draftRow: Ingredient) => change(rows.map((entry, position) => position === index ? draftRow : entry));
      const issue = (name: string) => errorAt(`ingredients[${index}].${name}`);
      const warning = warnings.find(entry => entry.field === `ingredients[${index}]` || entry.field.startsWith(`ingredients[${index}].`));
      return <fieldset key={row.clientKey} className="re-item re-card">
        <legend className="re-card__num"><span aria-hidden="true">{index + 1}</span><span className="sr-only">{editorText.ingredients} {index + 1}</span></legend>
        <RowActions index={index} total={rows.length} shift={delta => change(moveRow(rows, index, delta))}
          remove={() => change(rows.filter((_, position) => position !== index))} />
        <div className="re-grid re-ingredient-grid">
          <IngredientName row={row} change={replace} issue={issue('ingredientId') ?? issue('proposedName')} offline={offline} />
          <Field label={editorText.group} issue={issue('groupName')}>
            <input className="wk-input" value={row.groupName ?? ''} maxLength={60} placeholder={editorText.groupExample}
              onChange={event => change(moveIngredientToGroup(rows, index, event.target.value))} />
          </Field>
          <Field label={editorText.quantity} issue={issue('quantityText')}>
            <input className="wk-input" value={row.quantityText ?? ''} maxLength={20} onChange={event => replace({ ...row, quantityText: event.target.value })} />
          </Field>
          <Pick label={editorText.unit} options={options.units} value={row.unitId} issue={issue('unitId')}
            change={id => replace({ ...row, unitId: id ? Number(id) : null })} />
          <CountedText label={editorText.note} value={row.note} limit={100} issue={issue('note')} change={note => replace({ ...row, note })} />
          <label className="wk-check"><input type="checkbox" checked={row.optional ?? false}
            onChange={event => replace({ ...row, optional: event.target.checked })} /> {editorText.optional}</label>
        </div>
        {warning && <p className="wk-banner wk-banner--warning">{issueMessage(warning)}</p>}
      </fieldset>;
    })}
    {errorAt('ingredients') && <small className="wk-error" role="alert">{editorText.requireIngredient}</small>}
    <button type="button" className="re-add" disabled={rows.length >= 50}
      onClick={() => change([...rows, { clientKey: crypto.randomUUID(), quantityText: '', optional: false }])}><Icon name="plus" />{editorText.addIngredient}</button>
  </div>;
}

function StepTimer({ value, change, issue }: { value?: number | null; change: (value: number | null) => void; issue?: Issue }) {
  const id = useId();
  const minutes = value == null ? '' : Math.floor(value / 60);
  const seconds = value == null ? '' : value % 60;
  const update = (raw: string, other: number, factor: number) => {
    const part = Math.max(0, Math.min(factor === 60 ? 1440 : 59, Math.trunc(Number(raw))));
    change(raw === '' && other === 0 ? null : Math.min(86400, part * factor + other));
  };
  return <fieldset className="re-item re-timer" aria-describedby={id}>
    <legend><Icon name="clock" /> {editorText.timer}</legend>
    <div className="re-grid">
      <Field label={editorText.timerMinutes}>
        <input className="wk-input" type="number" min={0} max={1440} step={1} value={minutes} aria-invalid={Boolean(issue)}
          onChange={event => update(event.target.value, Number(seconds), 60)} />
      </Field>
      <Field label={editorText.timerSeconds}>
        <input className="wk-input" type="number" min={0} max={59} step={1} value={seconds} aria-invalid={Boolean(issue)}
          onChange={event => update(event.target.value, Number(minutes) * 60, 1)} />
      </Field>
    </div>
    <small id={id}>{editorText.timerHint}</small>
    {value != null && <button type="button" className="wk-link" onClick={() => change(null)}>{editorText.clearTimer}</button>}
    {issue && <small className="wk-error" role="alert">{issueMessage(issue)}</small>}
  </fieldset>;
}

export function StepFields({ rows, change, errorAt }: { rows: Step[]; change: (rows: Step[]) => void; errorAt: ErrorAt }) {
  return <div className="re-stack">
    {rows.map((step, index) => {
      const update = (value: Step) => change(rows.map((entry, position) => position === index ? value : entry));
      return <fieldset key={step.clientKey} className="re-item re-card">
        <legend className="re-card__num"><span aria-hidden="true">{index + 1}</span><span className="sr-only">{editorText.step} {index + 1}</span></legend>
        <RowActions index={index} total={rows.length} shift={delta => change(moveRow(rows, index, delta))}
          remove={() => change(rows.filter((_, position) => position !== index))} />
        <CountedText label={editorText.instructions} value={step.content} limit={1000} rows={4}
          issue={errorAt(`steps[${index}].content`)} change={content => update({ ...step, content })} />
        <StepTimer value={step.timerSeconds} change={timerSeconds => update({ ...step, timerSeconds })}
          issue={errorAt(`steps[${index}].timerSeconds`)} />
      </fieldset>;
    })}
    {errorAt('steps') && <small className="wk-error" role="alert">{editorText.requireStep}</small>}
    <button type="button" className="re-add" disabled={rows.length >= 30}
      onClick={() => change([...rows, { clientKey: crypto.randomUUID() }])}><Icon name="plus" />{editorText.addStep}</button>
  </div>;
}

export function VideoPreview({ src }: { src: string }) {
  return <VideoPlayer src={src} title={editorText.videoPreview} activateLabel={editorText.previewVideo} />;
}

export function VideoFields({ url, change, issue }: { url: string; change: (url: string) => void; issue?: Issue }) {
  const preview = videoPreview(url.trim());
  return <div className="re-stack">
    <Field label={editorText.videoUrl} issue={issue}>
      <input className="wk-input" type="url" value={url} maxLength={500} placeholder={editorText.urlHint} onChange={event => change(event.target.value)} />
    </Field>
    {preview && <VideoPreview key={preview} src={preview} />}
  </div>;
}
