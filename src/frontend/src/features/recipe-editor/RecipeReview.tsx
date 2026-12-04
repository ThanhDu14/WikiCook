import { VideoPreview } from './WizardFields';
import { difficultyNames, ingredientGroups, issueMessage, stepNames, videoPreview } from './model';
import type { DraftInput, EditorOptions, Issue, Option } from './model';

const optionName = (options: Option[], id?: number | null) => options.find(option => option.id === id)?.name;
const optionNames = (options: Option[], ids?: number[]) => ids?.map(id => optionName(options, id)).filter(Boolean).join(', ');

export function RecipeReview({ draft, options, cover, issues = [], jump }: {
  draft: DraftInput; options: EditorOptions; cover?: string | null; issues?: Issue[]; jump?: (issue: Issue) => void;
}) {
  const { general } = draft;
  const groups = ingredientGroups(draft.ingredients).sort((a, b) => Number(Boolean(a.name)) - Number(Boolean(b.name)));
  const video = draft.video?.url && videoPreview(draft.video.url.trim());
  const details = [
    ['Ẩm thực', optionName(options.cuisines, general.cuisineId)],
    ['Danh mục', optionName(options.categories, general.categoryId)],
    ['Độ khó', general.difficulty && difficultyNames[general.difficulty]],
    ['Phương pháp nấu', optionNames(options.methods, general.methodIds)],
    ['Thẻ', optionNames(options.tags, general.tagIds)],
    ['Dụng cụ', optionNames(options.equipment, draft.equipmentIds)],
  ];
  return <div className="re-stack">
    {cover && <img className="re-review-cover" src={cover} alt="Ảnh bìa công thức" />}
    <div>
      <h3 className="wk-h3">{general.title || 'Công thức chưa đặt tên'}</h3>
      {general.description && <p>{general.description}</p>}
      <p className="wk-muted">{general.servings ?? '—'} khẩu phần · {(general.prepTimeMinutes ?? 0) + (general.cookTimeMinutes ?? 0)} phút
        {' '}({general.prepTimeMinutes ?? '—'} phút sơ chế, {general.cookTimeMinutes ?? '—'} phút nấu)</p>
    </div>
    <dl className="re-details">
      {details.map(([label, value]) => value && <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
    </dl>
    <div className="re-grid">
      <div>
        <h4>Nguyên liệu</h4>
        {groups.map(group => <div key={group.key}>
          {group.name && <h5>{group.name}</h5>}
          <ul className="re-review-list">
            {group.rows.map(ingredient => <li key={ingredient.clientKey}>
              {[ingredient.quantityText, options.units.find(unit => unit.id === ingredient.unitId)?.name, ingredient.ingredientName ?? ingredient.proposedName].filter(Boolean).join(' ')}
              {ingredient.optional && ' (tùy chọn)'}
              {ingredient.note && <small className="wk-muted"> · {ingredient.note}</small>}
            </li>)}
          </ul>
        </div>)}
      </div>
      <div>
        <h4>Các bước</h4>
        <ol className="re-review-list">
          {draft.steps.map(step => <li key={step.clientKey}>
            {step.content}
            {step.timerSeconds != null && <small className="wk-muted"> · Hẹn giờ {step.timerSeconds} giây</small>}
          </li>)}
        </ol>
      </div>
    </div>
    {video && <section className="re-stack" aria-label="Video công thức">
      <h4>Video</h4>
      <VideoPreview key={video} src={video} />
    </section>}
    {jump && issues.length > 0 && <section className="wk-banner wk-banner--info" aria-label="Thông tin cần kiểm tra">
      <h4>Kiểm tra trước khi gửi</h4>
      <ul className="re-review-list">{issues.map(issue =>
        <li key={`${issue.field}-${issue.code}`}>
          <button type="button" className="wk-link" onClick={() => jump(issue)}>
            {stepNames[issue.step - 1]} · {issueMessage(issue)}
          </button>
        </li>)}</ul>
    </section>}
  </div>;
}
