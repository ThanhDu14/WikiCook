import { detailText } from '../strings.vi';
import { useEffect, useRef, useState } from 'react';
import { fullscreenAdapter, getAudioSynth } from '@/features/cooking-mode/adapters/browserCapabilities';
import { COOKING_VI } from '@/features/cooking-mode/i18n/vi';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { NotFoundPage } from '@/app/NotFoundPage';
import { RecipeSaveControl } from '@/features/collections/components/RecipeSaveControl';
import { AiDietLabels, AllergenArea, AllergenCheck, NutritionBlock } from '@/features/nutrition';
import { AddToPlanButton } from '@/features/meal-planner/components/AddToPlanButton';
import { ReviewSection } from '@/features/reviews/ReviewSection';
import { RecipeIngredientsPanel } from '@/features/shopping-list/components/RecipeIngredientsPanel';
import { ApiError } from '@/shared/api/client';
import { recipeDetailApi } from '../api';
import { BlockSlot } from '../components/BlockSlot';
import { SourceCredit } from '../components/SourceCredit';
import { StepList } from '../components/StepList';
import { VideoPlayer } from '../components/VideoPlayer';
import { videoEmbedUrl } from '../lib/video';
import { DIFFICULTY, minutesLabel, ratingLabel } from '../lib/format';
import type { RecipeDetail } from '../types';

type State =
  | { kind: 'loading' }
  | { kind: 'notFound' }
  | { kind: 'error' }
  | { kind: 'ready'; recipe: RecipeDetail };

function Cover({ recipe, title }: { recipe: RecipeDetail; title: string }) {
  const [failed, setFailed] = useState(false);
  if (recipe.coverImageUrl && !failed) {
    return (
      <div className="wk-photo wx-detail__cover">
        <img src={recipe.coverImageUrl} alt={title} onError={() => setFailed(true)} />
      </div>
    );
  }
  return <div className="wk-photo wk-photo--warm wx-detail__cover" role="img" aria-label={detailText.photo(title)} />;
}

/** `/recipes/:id`, W-NU01 (desktop) and NU01 (mobile): the recipe page of 060 with the blocks of the other specs. */
export function RecipeDetailPage() {
  const { id } = useParams();
  const recipeId = Number(id);
  const location = useLocation();
  const navigate = useNavigate();
  const [completedId, setCompletedId] = useState<string | undefined>(() => location.state?.cookedRecipeId);
  const justCooked = completedId !== undefined && completedId === id;
  // The page stays mounted across recipes: once another recipe is shown, coming back must not invite again.
  if (completedId !== undefined && completedId !== id) setCompletedId(undefined);

  useEffect(() => {
    // Consume the handoff so reload and Back cannot repeat the invitation.
    if (location.state?.cookedRecipeId === id && id) {
      void navigate(location.pathname, { replace: true, state: null });
    }
  }, [id, location, navigate]);
  const valid = Number.isInteger(recipeId) && recipeId > 0;
  // The state remembers which recipe it belongs to: right after the route changes, the old recipe is not shown.
  const [loaded, setLoaded] = useState<{ recipeId: number; state: State } | null>(null);
  const [attempt, setAttempt] = useState(0);
  const state: State = loaded?.recipeId === recipeId ? loaded.state : { kind: 'loading' };
  const heading = useRef<HTMLHeadingElement>(null);
  // where the allergen check was asked for: after saving (hero) or after adding to the shopping list (ingredients)
  const [allergenCheck, setAllergenCheck] = useState<'save' | 'list' | null>(null);
  const focusAfterRetry = useRef(false);

  useEffect(() => {
    if (focusAfterRetry.current && state.kind !== 'loading') {
      heading.current?.focus();
      focusAfterRetry.current = false;
    }
  }, [state.kind]);

  useEffect(() => {
    if (!valid) return undefined;
    // A response for a recipe the user already left (or an older attempt) is ignored.
    let current = true;
    recipeDetailApi.get(recipeId).then(
      (recipe) => current && setLoaded({ recipeId, state: { kind: 'ready', recipe } }),
      (error: unknown) =>
        current &&
        setLoaded({
          recipeId,
          state: { kind: error instanceof ApiError && error.status === 404 ? 'notFound' : 'error' },
        }),
    );
    return () => {
      current = false;
    };
  }, [valid, recipeId, attempt]);

  if (!valid) return <NotFoundPage />;

  if (state.kind === 'loading') {
    return (
      <div className="sx-stack" style={{ gap: 24 }} role="status" aria-label={detailText.loading} aria-busy="true" data-testid="detail-skeleton">
        <div className="wk-skel" style={{ height: 20, width: 240 }} />
        <div className="wx-hero">
          <div className="wk-skel" style={{ aspectRatio: '4 / 3', borderRadius: 24 }} />
          <div className="sx-stack" style={{ gap: 12 }}>
            <div className="wk-skel" style={{ height: 48, width: '80%' }} />
            <div className="wk-skel" style={{ height: 20, width: '50%' }} />
          </div>
        </div>
      </div>
    );
  }

  if (state.kind === 'notFound') {
    return (
      <div className="wk-state">
        <h1 ref={heading} tabIndex={-1} className="wk-h2">{detailText.missing}</h1>
        <p>{detailText.missingHint}</p>
        <Link className="wk-btn wk-btn--secondary" to="/">
          {detailText.backToExplore}
        </Link>
      </div>
    );
  }

  if (state.kind === 'error') {
    return (
      <div className="wk-state wk-state--error" role="alert">
        <h1 ref={heading} tabIndex={-1} className="wk-h3">{detailText.loadError}</h1>
        <button
          type="button"
          className="wk-btn wk-btn--secondary"
          onClick={() => {
            focusAfterRetry.current = true;
            setLoaded(null);
            setAttempt((n) => n + 1);
          }}
        >
          {detailText.retry}
        </button>
      </div>
    );
  }

  const { recipe } = state;
  // Presentation only: incomplete drafts retain their null fields for editing/validation.
  const title = recipe.title?.trim() ? recipe.title : detailText.untitled;
  const eyebrow = [recipe.category?.name, recipe.cuisine?.name].filter(Boolean).join(' · ');
  const ingredients = recipe.ingredientGroups.flatMap((group) =>
    group.items.map((item) => ({ ...item, group: group.name })),
  );
  const ingredientNames = ingredients.map((item) => item.name);
  const forShopping = {
    recipeId: recipe.id,
    title,
    baseServings: recipe.servings ?? 1,
    ingredients: ingredients.map((item) => ({
      ingredientId: item.ingredientId,
      name: item.name,
      quantity: item.quantity,
      unit: item.unit.name,
      group: item.group,
      note: item.note,
      optional: item.optional,
    })),
  };
  const embed = recipe.video ? videoEmbedUrl(recipe.video.url.trim()) : null;

  return (
    // keyed by recipe: moving to another recipe starts its blocks (servings, reviews) afresh
    <div key={recipe.id} className="sx-stack wx-detail" style={{ gap: 32 }}>
      {justCooked && <p role="status" className="wk-banner wk-banner--success">{COOKING_VI.completionBanner}</p>}
      <nav className="wx-crumbs" aria-label={detailText.breadcrumb}>
        <Link to="/">{detailText.explore}</Link>
        {recipe.category && <Link to={`/search?category=${recipe.category.slug}`}>{recipe.category.name}</Link>}
        <span aria-current="page">{title}</span>
      </nav>

      <div className="wx-hero">
        <Cover recipe={recipe} title={title} />
        <div className="sx-stack" style={{ gap: 16 }}>
          {eyebrow && <p className="wk-eyebrow">{eyebrow}</p>}
          <h1 ref={heading} tabIndex={-1} className="wk-display">{title}</h1>
          <div className="wk-meta">
            {recipe.totalTimeMinutes != null && <span>{minutesLabel(recipe.totalTimeMinutes)}</span>}
            <span>{recipe.difficulty == null ? detailText.noDifficulty : DIFFICULTY[recipe.difficulty]}</span>
            {recipe.servings != null && <span>{detailText.servings(recipe.servings)}</span>}
            {recipe.ratingAvg != null ? (
              <span className="wk-rating">
                <strong>{ratingLabel(recipe.ratingAvg)}</strong> ({recipe.reviewCount})
              </span>
            ) : (
              <span>{detailText.noRatings}</span>
            )}
          </div>
          {(recipe.prepTimeMinutes != null || recipe.cookTimeMinutes != null) && (
            <p className="wk-small wk-muted">
              {[
                recipe.prepTimeMinutes != null && detailText.prep(minutesLabel(recipe.prepTimeMinutes)),
                recipe.cookTimeMinutes != null && detailText.cook(minutesLabel(recipe.cookTimeMinutes)),
              ]
                .filter(Boolean)
                .join(' · ')}
            </p>
          )}
          {!recipe.source && <span className="wk-byline">{recipe.author.displayName}</span>}
          {recipe.description && <p className="wk-muted wx-detail__desc">{recipe.description}</p>}
          <div className="sx-row wx-detail__actions">
            {/* 050 cooking mode: it opens only published recipes, so a draft gets no dead link */}
            {recipe.status === 'PUBLISHED' && (
              <Link
                className="wk-btn wk-btn--primary"
                to={`/cooking/${recipe.id}`}
                onClick={(event) => {
                  if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
                  // Both requests need the original user gesture, before route loading.
                  void getAudioSynth().unlock();
                  if (!fullscreenAdapter.isFullscreen()) void fullscreenAdapter.request();
                }}
              >
                {detailText.startCooking}
              </Link>
            )}
            {/* 030 meal planner */}
            <BlockSlot owner="030">
              {recipe.status === 'PUBLISHED' && (
                <AddToPlanButton
                  recipe={{
                    recipeId: recipe.id,
                    title,
                    coverImageUrl: recipe.coverImageUrl,
                    totalTimeMinutes: recipe.totalTimeMinutes,
                    servings: recipe.servings,
                  }}
                />
              )}
            </BlockSlot>
            {/* 040 shopping list: the button opens the pre-import sheet with the ingredients */}
            <BlockSlot owner="040">
              {recipe.status === 'PUBLISHED' && (
                <RecipeIngredientsPanel
                  variant="button"
                  onAdded={() => setAllergenCheck('list')}
                  recipe={forShopping}
                />
              )}
            </BlockSlot>
            {/* 080 save and collections, with the guest sign-in detour; only a published recipe can be saved */}
            <BlockSlot owner="080">
              {recipe.status === 'PUBLISHED' && (
                <RecipeSaveControl recipeId={recipe.id} onSaved={() => setAllergenCheck('save')} />
              )}
            </BlockSlot>
          </div>
          {allergenCheck === 'list' && (
            <p className="wk-small" role="status">
              {detailText.addedToList}{' '}
              <Link className="wk-link" to="/shopping-list">
                {detailText.viewList}
              </Link>
            </p>
          )}
          {allergenCheck && <AllergenCheck recipeId={recipe.id} ingredients={ingredientNames} />}
        </div>
      </div>

      <div className="sx-stack wx-detail__main">
        {ingredients.length > 0 && <RecipeIngredientsPanel variant="list" recipe={forShopping} />}
        {recipe.equipment.length > 0 && (
          <section className="wx-panel" aria-labelledby="equipment-heading">
            <h2 id="equipment-heading" className="wk-h3">
              {detailText.equipment}
            </h2>
            <ul style={{ margin: 0, paddingLeft: 20 }}>
              {recipe.equipment.map((item) => (
                <li key={item.id}>{item.name}</li>
              ))}
            </ul>
          </section>
        )}
        {/* 090 AI estimate per serving and AI diet labels; only a published recipe has an estimate (FR-001) */}
        <BlockSlot owner="090">
          {recipe.status === 'PUBLISHED' && (
            <div className="sx-stack">
              <AllergenArea recipeId={recipe.id} />
              <NutritionBlock recipeId={recipe.id} />
              <AiDietLabels recipeId={recipe.id} />
            </div>
          )}
        </BlockSlot>
      </div>

      <div className="sx-stack wx-detail__main" style={{ gap: 32 }}>
        <section className="sx-stack" style={{ gap: 16 }} aria-labelledby="steps-heading">
          <h2 id="steps-heading" className="wk-h2">
            {detailText.steps}
          </h2>
          {recipe.steps.length > 0 ? (
            <StepList steps={recipe.steps} />
          ) : (
            <p className="wk-muted">{detailText.noSteps}</p>
          )}
          {/* attribution of an imported recipe (060, scraper licence): small, after the steps */}
          {recipe.source && <SourceCredit source={recipe.source} />}
        </section>

        {embed && (
          <section className="sx-stack" style={{ gap: 12 }} aria-labelledby="video-heading">
            <h2 id="video-heading" className="wk-h2">
              {detailText.video}
            </h2>
            <div className="wx-detail__video">
              <VideoPlayer src={embed} title={detailText.videoTitle(title)} />
            </div>
          </section>
        )}
      </div>

      {/* 070 reviews and Cooksnaps */}
      <BlockSlot owner="070">
        <section className="sx-stack" style={{ gap: 16 }} aria-labelledby="reviews-heading">
          <h2 id="reviews-heading" className="wk-h2">
            {detailText.reviews}
          </h2>
          <ReviewSection justCooked={justCooked} recipeId={recipe.id} recipeTitle={title} isRecipeAuthor={recipe.isOwner} />
        </section>
      </BlockSlot>
    </div>
  );
}
