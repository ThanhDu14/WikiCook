import { detailText } from '../strings.vi';
import { useEffect, useRef, useState } from 'react';
import { COOKING_VI } from '@/features/cooking-mode/i18n/vi';
import { useAuth } from '@/features/auth/useAuth';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { NotFoundPage } from '@/app/NotFoundPage';
import { RecipeSaveControl } from '@/features/collections/components/RecipeSaveControl';
import { AiDietLabels, AllergenArea, AllergenCheck, AllergenDialog, AllergensUnavailable, NutritionBlock, useRecipeAllergens } from '@/features/nutrition';
import { AddToPlanButton } from '@/features/meal-planner/components/AddToPlanButton';
import { Icon as ReviewIcon } from '@/features/reviews/components/Icon';
import { ReportDialog } from '@/features/reviews/components/ReportDialog';
import { SignInPrompt } from '@/features/reviews/components/SignInPrompt';
import { reviewApi } from '@/features/reviews/services/reviewApi';
import { strings as reviewStrings } from '@/features/reviews/strings.vi';
import { ReviewSection } from '@/features/reviews/ReviewSection';
import { RecipeIngredientsPanel } from '@/features/shopping-list/components/RecipeIngredientsPanel';
import { ApiError } from '@/shared/api/client';
import { Icon } from '@/shared/ui/Icon';
import { recipeDetailApi } from '../api';
import { BlockSlot } from '../components/BlockSlot';
import { CookLink } from '../components/CookLink';
import { RecipeFacts } from '../components/RecipeFacts';
import { SectionNav } from '../components/SectionNav';
import { SourceCredit } from '../components/SourceCredit';
import { StepList } from '../components/StepList';
import { VideoPlayer } from '../components/VideoPlayer';
import { videoEmbedUrl } from '../lib/video';
import { readableDescription } from '../lib/description';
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
  const allergens = useRecipeAllergens(state.kind === 'ready' && state.recipe.status === 'PUBLISHED' ? recipeId : null);
  const myAllergens =
    allergens.status === 'ok' ? allergens.allergens.filter((allergen) => allergen.inMyProfile).map((allergen) => allergen.name) : [];
  // who already answered the allergen dialog, for this opening of the recipe: opening it again asks again
  const [warned, setWarned] = useState<{ recipeId: number; accountId: number | null } | null>(null);
  if (warned && warned.recipeId !== recipeId) setWarned(null);
  const allergenDialog = myAllergens.length > 0 && warned?.accountId !== allergens.accountId;
  const auth = useAuth();
  const [reportModal, setReportModal] = useState<{ recipeId: number; kind: 'report' | 'signIn' } | null>(null);
  const [reportNotice, setReportNotice] = useState<{ recipeId: number; message: string } | null>(null);
  if (reportModal && reportModal.recipeId !== recipeId) setReportModal(null);
  if (reportNotice && reportNotice.recipeId !== recipeId) setReportNotice(null);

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

  function closeAllergenDialog() {
    setWarned({ recipeId, accountId: allergens.accountId });
    // The dialog gives the focus back to its opener; it usually has none, because it opens with the page.
    heading.current?.focus({ preventScroll: true });
  }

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
  const description = readableDescription(recipe.description, recipe.source !== null);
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
  // null for an address that is not a YouTube or TikTok video page: then there is nothing to show or link
  const embed = recipe.video ? videoEmbedUrl(recipe.video.url.trim()) : null;

  return (
    // keyed by recipe: moving to another recipe starts its blocks (servings, reviews) afresh
    <div key={recipe.id} className="wx-detail">
      {allergenDialog && (
        <AllergenDialog
          names={myAllergens}
          title={title}
          coverImageUrl={recipe.coverImageUrl}
          onContinue={closeAllergenDialog}
          // the first page of the tab has nothing to go back to
          onBack={() => (location.key === 'default' ? navigate('/') : navigate(-1))}
        />
      )}
      {justCooked && <p role="status" className="wk-banner wk-banner--success">{COOKING_VI.completionBanner}</p>}
      <nav className="wx-crumbs" aria-label={detailText.breadcrumb}>
        <Link to="/">{detailText.explore}</Link>
        <Icon name="chevronRight" size={16} />
        {recipe.category && (
          <>
            <Link to={`/search?category=${recipe.category.slug}`}>{recipe.category.name}</Link>
            <Icon name="chevronRight" size={16} />
          </>
        )}
        <span aria-current="page">{title}</span>
      </nav>

      <div className="wx-hero">
        <Cover recipe={recipe} title={title} />
        <div className="wx-detail__intro">
          {eyebrow && <p className="wk-eyebrow">{eyebrow}</p>}
          <h1 ref={heading} tabIndex={-1} className="wk-display">{title}</h1>
          <RecipeFacts recipe={recipe} />
          {recipe.source ? (
            <SourceCredit source={recipe.source} />
          ) : (
            <span className="wk-byline">
              <Icon name="chef" size={16} />
              {recipe.author.id != null ? (
                <Link className="wk-link" to={`/profiles/${recipe.author.id}`}>
                  {recipe.author.displayName}
                </Link>
              ) : (
                recipe.author.displayName
              )}
            </span>
          )}
          {description && <p className="wk-muted wx-detail__desc">{description}</p>}
          <div className="wx-detail__actions">
            {/* 050 cooking mode: it opens only published recipes, so a draft gets no dead link */}
            {recipe.status === 'PUBLISHED' && <CookLink recipeId={recipe.id} className="wk-btn--lg wx-detail__cook" />}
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
            {recipe.status === 'PUBLISHED' && !recipe.isOwner && (
              <button
                type="button"
                className="wk-btn wk-btn--ghost"
                onClick={() =>
                  setReportModal({
                    recipeId: recipe.id,
                    kind: auth.status === 'authenticated' ? 'report' : 'signIn',
                  })
                }
              >
                <ReviewIcon name="flag" />
                {detailText.reportRecipe}
              </button>
            )}
          </div>
          {reportNotice && (
            <p className="wk-banner wk-banner--success" role="status">
              {reportNotice.message}
            </p>
          )}
          {allergenCheck === 'list' && (
            <p className="wk-small" role="status">
              {detailText.addedToList}{' '}
              <Link className="wk-link" to="/shopping-list">
                {detailText.viewList}
              </Link>
            </p>
          )}
          {/* one warning at a time: after the dialog */}
          {allergenCheck && !allergenDialog && <AllergenCheck recipeId={recipe.id} ingredients={ingredientNames} />}
        </div>
      </div>

      <SectionNav
        sections={[
          ...(ingredients.length > 0 ? [{ id: 'ingredients', label: detailText.ingredients }] : []),
          { id: 'steps-heading', label: detailText.steps },
          ...(recipe.status === 'PUBLISHED' ? [{ id: 'nutrition', label: detailText.nutrition }] : []),
          { id: 'reviews-heading', label: detailText.reviews },
        ]}
      >
        {recipe.status === 'PUBLISHED' && <CookLink recipeId={recipe.id} className="" />}
      </SectionNav>

      {/* the anchor is here and not on the ingredients, which stay on screen beside the steps when wide */}
      <div id="ingredients" className="wx-detail__main">
        <div className="wx-detail__side">
          {/* a reader who relies on the dialog must not take its absence for "safe" */}
          <AllergensUnavailable answer={allergens} />
          {ingredients.length > 0 && (
            <RecipeIngredientsPanel variant="list" recipe={forShopping} servings={recipe.servings}>
              {/* 090 allergens from the catalogue, never from the AI (FR-017) */}
              {recipe.status === 'PUBLISHED' && (
                <BlockSlot owner="090">
                  <AllergenArea answer={allergens} />
                </BlockSlot>
              )}
            </RecipeIngredientsPanel>
          )}
          {recipe.equipment.length > 0 && (
            <section className="wx-panel" aria-labelledby="equipment-heading">
              <h2 id="equipment-heading" className="wk-h3">
                {detailText.equipment}
              </h2>
              <ul className="wx-equipment">
                {recipe.equipment.map((item) => (
                  <li key={item.id}>{item.name}</li>
                ))}
              </ul>
            </section>
          )}
        </div>
        <section className="wx-detail__section" aria-labelledby="steps-heading">
          <h2 id="steps-heading" className="wk-h2">
            {detailText.steps}
          </h2>
          {recipe.steps.length > 0 ? <StepList steps={recipe.steps} /> : <p className="wk-muted">{detailText.noSteps}</p>}
        </section>
      </div>

      {embed && recipe.video && (
        <section className="wx-detail__section" aria-labelledby="video-heading">
          <div className="sx-between">
            <h2 id="video-heading" className="wk-h2">
              {detailText.video}
            </h2>
            {/* the owner of a video can forbid playing it on other sites, which the page cannot detect */}
            <a className="wk-btn wk-btn--ghost wk-btn--sm" href={recipe.video.url.trim()} target="_blank" rel="noopener noreferrer">
              {detailText.watchOn(recipe.video.platform === 'TIKTOK' ? 'TikTok' : 'YouTube')}
              <Icon name="external" size={16} />
            </a>
          </div>
          <div className="wx-detail__video">
            <VideoPlayer src={embed} title={detailText.videoTitle(title)} />
          </div>
        </section>
      )}

      {/* 090 AI estimate per serving and AI diet labels; only a published recipe has an estimate (FR-001) */}
      <BlockSlot owner="090">
        {recipe.status === 'PUBLISHED' && (
          <div id="nutrition" className="wx-nutrition-band">
            <NutritionBlock recipeId={recipe.id} />
            <AiDietLabels recipeId={recipe.id} />
          </div>
        )}
      </BlockSlot>

      {/* 070 reviews and Cooksnaps */}
      <BlockSlot owner="070">
        <section className="wx-detail__section" aria-labelledby="reviews-heading">
          <h2 id="reviews-heading" className="wk-h2">
            {detailText.reviews}
          </h2>
          <ReviewSection justCooked={justCooked} recipeId={recipe.id} recipeTitle={title} isRecipeAuthor={recipe.isOwner} />
        </section>
      </BlockSlot>

      {reportModal?.kind === 'report' && (
        <ReportDialog
          target={{
            type: 'RECIPE',
            recipeId: recipe.id,
            title,
            authorName: recipe.source ? recipe.source.name : recipe.author.displayName,
          }}
          onClose={() => setReportModal(null)}
          onSubmit={async (payload) => {
            await reviewApi.reportRecipe(recipe.id, payload);
            setReportModal(null);
            setReportNotice({ recipeId: recipe.id, message: detailText.reportedRecipe });
          }}
        />
      )}
      {reportModal?.kind === 'signIn' && (
        <SignInPrompt title={reviewStrings.signIn.reportTitle} onClose={() => setReportModal(null)} />
      )}
    </div>
  );
}
