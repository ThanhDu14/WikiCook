import { Children, cloneElement, isValidElement, useEffect, useId, useState, type ChangeEvent, type ReactNode } from 'react';
import { recipeEditorApi } from './api';
import { difficultyNames, ingredientGroups, issueMessage, videoPreview } from './model';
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
    <small id={id} className="wk-helper re-counter">{(value ?? '').length}/{limit} ký tự</small>
  </div>;
}

function Pick({ label, options, value, change, issue }: { label: string; options: { id: number | string; name: string }[]; value?: number | string | null; change: (value: string) => void; issue?: Issue }) {
  return (
    <Field label={label} issue={issue}>
      <select className="wk-select" value={value ?? ''} onChange={event => change(event.target.value)} aria-invalid={Boolean(issue)}>
        <option value="">Chọn {label.toLocaleLowerCase('vi')}</option>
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
        {options.map(({ id, name }) => (
          <label className="wk-check" key={id}>
            <input type="checkbox" checked={selected.includes(id)} disabled={limit != null && selected.length >= limit && !selected.includes(id)}
              onChange={event => change(event.target.checked ? [...selected, id] : selected.filter(value => value !== id))} />
            {name}
          </label>
        ))}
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

export function GeneralFields({ value, options, change, cover, onCover, errorAt, saving }: {
  value: General; options: EditorOptions; change: (value: General) => void; cover?: string | null;
  onCover: (file: File) => void; errorAt: ErrorAt; saving: boolean;
}) {
  return (
    <div className="re-stack">
      <CountedText label="Tên công thức" value={value.title} limit={100} placeholder="Ví dụ: Canh chua cá lóc"
        change={title => change({ ...value, title })} issue={errorAt('general.title')} />
      <CountedText label="Mô tả ngắn" value={value.description} limit={500} rows={3} issue={errorAt('general.description')}
        change={description => change({ ...value, description })} />
      <div className="re-cover">
        {cover && <img src={cover} alt="Ảnh bìa công thức" />}
        <Field label="Ảnh bìa" issue={errorAt('cover')}>
          <input className="wk-input" type="file" accept="image/jpeg,image/png,image/webp" disabled={saving}
            onChange={event => { const file = event.currentTarget.files?.[0]; if (file) onCover(file); }} />
          <small>JPEG, PNG hoặc WebP, tối đa 5 MB.</small>
        </Field>
      </div>
      <div className="re-grid">
        <Pick label="Ẩm thực" options={options.cuisines} value={value.cuisineId} issue={errorAt('general.cuisineId')}
          change={id => change({ ...value, cuisineId: id ? Number(id) : null })} />
        <Pick label="Danh mục" options={options.categories} value={value.categoryId} issue={errorAt('general.categoryId')}
          change={id => change({ ...value, categoryId: id ? Number(id) : null })} />
        <Pick label="Độ khó" options={difficulties} value={value.difficulty} issue={errorAt('general.difficulty')}
          change={id => change({ ...value, difficulty: id ? id as Difficulty : null })} />
        <NumberField label="Khẩu phần" min={1} max={50} value={value.servings} issue={errorAt('general.servings')}
          set={servings => change({ ...value, servings })} />
        <NumberField label="Sơ chế (phút)" min={0} max={1440} value={value.prepTimeMinutes} issue={errorAt('general.prepTimeMinutes')}
          set={prepTimeMinutes => change({ ...value, prepTimeMinutes })} />
        <NumberField label="Nấu (phút)" min={0} max={1440} value={value.cookTimeMinutes} issue={errorAt('general.cookTimeMinutes')}
          set={cookTimeMinutes => change({ ...value, cookTimeMinutes })} />
      </div>
      <Picks label="Phương pháp nấu" options={options.methods} selected={value.methodIds} issue={errorAt('general.methodIds')}
        change={methodIds => change({ ...value, methodIds })} />
      <Picks label="Thẻ" options={options.tags} selected={value.tagIds} limit={10} issue={errorAt('general.tagIds')} change={tagIds => change({ ...value, tagIds })} />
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
      <Field label="Tên nguyên liệu" issue={issue}>
        <input className="wk-input" value={query} maxLength={100} placeholder="Tìm nguyên liệu"
          aria-invalid={Boolean(issue)} aria-describedby={query && !row.ingredientId && !isProposed ? id : undefined}
          onFocus={() => setExpanded(true)} onKeyDown={event => { if (event.key === 'Escape') setExpanded(false); }}
          onChange={event => {
            setExpanded(true);
            change({ ...row, ingredientId: null, ingredientName: undefined, proposed: false, proposedName: event.target.value });
          }} />
      </Field>
      {expanded && !row.ingredientId && items.length > 0 && (
        <ul className="re-suggestions" aria-label="Nguyên liệu gợi ý">
          {items.map(item => (
            <li key={item.id}><button type="button" onClick={() => {
              change({ ...row, ingredientId: item.id, ingredientName: item.name, proposed: item.proposed, proposedName: null });
              setExpanded(false);
            }}>{item.name}{item.proposed ? ' · chờ duyệt' : ''}</button></li>
          ))}
        </ul>
      )}
      {canPropose && <button type="button" className="wk-link" onClick={() => {
        change({ ...row, proposed: true, proposedName: query.trim() });
        setExpanded(false);
      }}>Đề xuất “{query.trim()}” là nguyên liệu mới</button>}
      {isProposed && <small className="wk-badge wk-badge--revision">Mới — chờ duyệt</small>}
      {!row.ingredientId && !isProposed && query && <small id={id}>Chọn nguyên liệu gợi ý hoặc đề xuất tên mới.</small>}
    </div>
  );
}

function move<T>(items: T[], index: number, delta: number) {
  const next = [...items];
  [next[index], next[index + delta]] = [next[index + delta], next[index]];
  return next;
}

function RowActions({ index, total, shift, remove }: { index: number; total: number; shift: (delta: number) => void; remove?: () => void }) {
  return <div className="re-row-actions">
    <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" disabled={index === 0} onClick={() => shift(-1)}>Lên</button>
    <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" disabled={index === total - 1} onClick={() => shift(1)}>Xuống</button>
    {remove && <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={remove}>Xóa</button>}
  </div>;
}

export function IngredientFields({ rows, options, change, errorAt, warnings, offline }: {
  rows: Ingredient[]; options: EditorOptions; change: (rows: Ingredient[]) => void; errorAt: ErrorAt; warnings: Issue[]; offline: boolean;
}) {
  const groups = ingredientGroups(rows);
  return <div className="re-stack">
    {groups.some(group => group.name) && <fieldset className="re-item">
      <legend>Thứ tự nhóm nguyên liệu</legend>
      {groups.map((group, index) => <div key={group.key} className="re-group" role="group" aria-label={group.name || 'Không phân nhóm'}>
        {group.name ? <input className="wk-input" type="text" aria-label={`Đổi tên nhóm ${group.name}`} defaultValue={group.name} maxLength={60}
          onKeyDown={event => { if (event.key === 'Enter') event.currentTarget.blur(); }}
          onBlur={event => {
            const groupName = event.currentTarget.value.trim();
            if (groupName !== group.name) change(rows.map(row => group.rows.includes(row) ? { ...row, groupName } : row));
          }} /> : <span>Không phân nhóm</span>}
        <RowActions index={index} total={groups.length}
          shift={delta => change(move(groups, index, delta).flatMap(entry => entry.rows))} />
      </div>)}
    </fieldset>}
    {rows.map((row, index) => {
      const replace = (draftRow: Ingredient) => change(rows.map((entry, position) => position === index ? draftRow : entry));
      const issue = (name: string) => errorAt(`ingredients[${index}].${name}`);
      const warning = warnings.find(entry => entry.field === `ingredients[${index}]` || entry.field.startsWith(`ingredients[${index}].`));
      return <fieldset key={row.clientKey} className="re-item">
        <legend>Nguyên liệu {index + 1}</legend>
        <div className="re-grid">
          <IngredientName row={row} change={replace} issue={issue('ingredientId') ?? issue('proposedName')} offline={offline} />
          <Field label="Nhóm" issue={issue('groupName')}>
            <input className="wk-input" value={row.groupName ?? ''} maxLength={60} placeholder="Ví dụ: Nước dùng"
              onChange={event => replace({ ...row, groupName: event.target.value })} />
          </Field>
          <Field label="Lượng" issue={issue('quantityText')}>
            <input className="wk-input" value={row.quantityText ?? ''} maxLength={20} onChange={event => replace({ ...row, quantityText: event.target.value })} />
          </Field>
          <Pick label="Đơn vị" options={options.units} value={row.unitId} issue={issue('unitId')}
            change={id => replace({ ...row, unitId: id ? Number(id) : null })} />
          <CountedText label="Ghi chú" value={row.note} limit={100} issue={issue('note')} change={note => replace({ ...row, note })} />
          <label className="wk-check"><input type="checkbox" checked={row.optional ?? false}
            onChange={event => replace({ ...row, optional: event.target.checked })} /> Không bắt buộc</label>
        </div>
        {warning && <p className="wk-banner wk-banner--warning">{issueMessage(warning)}</p>}
        <RowActions index={index} total={rows.length} shift={delta => change(move(rows, index, delta))}
          remove={() => change(rows.filter((_, position) => position !== index))} />
      </fieldset>;
    })}
    {errorAt('ingredients') && <small className="wk-error" role="alert">Thêm ít nhất một nguyên liệu.</small>}
    <button type="button" className="wk-btn wk-btn--secondary" disabled={rows.length >= 50}
      onClick={() => change([...rows, { clientKey: crypto.randomUUID(), quantityText: '', optional: false }])}>Thêm nguyên liệu</button>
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
  return <fieldset className="re-item" aria-describedby={id}>
    <legend>Hẹn giờ (tùy chọn)</legend>
    <div className="re-grid">
      <Field label="Phút hẹn giờ">
        <input className="wk-input" type="number" min={0} max={1440} step={1} value={minutes} aria-invalid={Boolean(issue)}
          onChange={event => update(event.target.value, Number(seconds), 60)} />
      </Field>
      <Field label="Giây hẹn giờ">
        <input className="wk-input" type="number" min={0} max={59} step={1} value={seconds} aria-invalid={Boolean(issue)}
          onChange={event => update(event.target.value, Number(minutes) * 60, 1)} />
      </Field>
    </div>
    <small id={id}>Từ 10 giây đến 24 giờ. Để trống nếu không cần hẹn giờ.</small>
    {value != null && <button type="button" className="wk-link" onClick={() => change(null)}>Bỏ hẹn giờ</button>}
    {issue && <small className="wk-error" role="alert">{issueMessage(issue)}</small>}
  </fieldset>;
}

export function StepFields({ rows, change, errorAt }: { rows: Step[]; change: (rows: Step[]) => void; errorAt: ErrorAt }) {
  return <div className="re-stack">
    {rows.map((step, index) => {
      const update = (value: Step) => change(rows.map((entry, position) => position === index ? value : entry));
      return <fieldset key={step.clientKey} className="re-item">
        <legend>Bước {index + 1}</legend>
        <CountedText label="Cách thực hiện" value={step.content} limit={1000} rows={4}
          issue={errorAt(`steps[${index}].content`)} change={content => update({ ...step, content })} />
        <StepTimer value={step.timerSeconds} change={timerSeconds => update({ ...step, timerSeconds })}
          issue={errorAt(`steps[${index}].timerSeconds`)} />
        <RowActions index={index} total={rows.length} shift={delta => change(move(rows, index, delta))}
          remove={() => change(rows.filter((_, position) => position !== index))} />
      </fieldset>;
    })}
    {errorAt('steps') && <small className="wk-error" role="alert">Thêm ít nhất một bước nấu.</small>}
    <button type="button" className="wk-btn wk-btn--secondary" disabled={rows.length >= 30}
      onClick={() => change([...rows, { clientKey: crypto.randomUUID() }])}>Thêm bước nấu</button>
  </div>;
}

export function VideoPreview({ src }: { src: string }) {
  const [open, setOpen] = useState(false);
  return open
    ? <iframe title="Xem trước video công thức" className="re-video" src={src} loading="lazy"
        sandbox="allow-scripts allow-same-origin allow-presentation" allow="encrypted-media; fullscreen; picture-in-picture"
        referrerPolicy="strict-origin-when-cross-origin" />
    : <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setOpen(true)}>Xem trước video</button>;
}

export function VideoFields({ url, change, issue }: { url: string; change: (url: string) => void; issue?: Issue }) {
  const preview = videoPreview(url.trim());
  return <div className="re-stack">
    <Field label="Video YouTube hoặc TikTok (tùy chọn)" issue={issue}>
      <input className="wk-input" type="url" value={url} maxLength={500} placeholder="https://…" onChange={event => change(event.target.value)} />
    </Field>
    {preview && <VideoPreview key={preview} src={preview} />}
  </div>;
}
