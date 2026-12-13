import { editorText } from './strings.vi';
import { IngredientGroups } from '@/features/recipe-detail/components/IngredientGroups';
import { StepList } from '@/features/recipe-detail/components/StepList';
import { VideoPlayer } from '@/features/recipe-detail/components/VideoPlayer';
import { reviewIngredientGroups } from './lib/reviewContent';
import { difficultyNames, issueMessage, stepNames, videoPreview } from './model';
import type { DraftInput, EditorOptions, Issue, Option } from './model';

const optionName = (options: Option[], id?: number | null) => options.find(option => option.id === id)?.name;
const optionNames = (options: Option[], ids?: number[]) => ids?.map(id => optionName(options, id)).filter(Boolean).join(', ');

export function RecipeReview({ draft, options, cover, issues = [], jump }: {
  draft: DraftInput; options: EditorOptions; cover?: string | null; issues?: Issue[]; jump?: (issue: Issue) => void;
}) {
  const { general } = draft;
  const groups = reviewIngredientGroups(draft, options);
  const video = draft.video?.url && videoPreview(draft.video.url.trim());
  const details = [
    [editorText.cuisine, optionName(options.cuisines, general.cuisineId)],
    [editorText.category, optionName(options.categories, general.categoryId)],
    [editorText.difficulty, general.difficulty && difficultyNames[general.difficulty]],
    [editorText.methods, optionNames(options.methods, general.methodIds)],
    [editorText.tags, optionNames(options.tags, general.tagIds)],
    [editorText.equipment, optionNames(options.equipment, draft.equipmentIds)],
  ];
  return <div className="re-stack">
    {cover && <img className="re-review-cover" src={cover} alt={editorText.coverAlt} />}
    <div>
      <h3 className="wk-h3">{general.title || editorText.untitled}</h3>
      {general.description && <p>{general.description}</p>}
      <p className="wk-muted">{editorText.summary(general)}</p>
    </div>
    <dl className="re-details">
      {details.map(([label, value]) => value && <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
    </dl>
    <div className="re-grid">
      <div>
        <h3 className="wk-h3">{editorText.ingredients}</h3>
        <IngredientGroups groups={groups} headingLevel={4} />
      </div>
      <div>
        <h3 className="wk-h3">{editorText.steps}</h3>
        <StepList steps={draft.steps.map((step, index) => ({
          position: index + 1, title: null, content: step.content ?? null,
          timerSeconds: step.timerSeconds ?? null, imageUrls: [],
        }))} />
      </div>
    </div>
    {video && <section className="re-stack" aria-label={editorText.recipeVideo}>
      <h3 className="wk-h3">{editorText.video}</h3>
      <VideoPlayer src={video} title={editorText.videoPreview} activateLabel={editorText.previewVideo} />
    </section>}
    {jump && issues.length > 0 && <section className="wk-banner wk-banner--info" aria-label={editorText.issues}>
      <h4>{editorText.checkBeforeSubmit}</h4>
      <ul className="re-review-list">{issues.map(issue =>
        <li key={`${issue.field}-${issue.code}`}>
          <button type="button" className="wk-link" onClick={() => jump(issue)}>
            {stepNames[issue.step - 1]} · {issueMessage(issue)}
          </button>
        </li>)}</ul>
    </section>}
  </div>;
}
