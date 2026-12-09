import { Link, useLocation, useParams } from 'react-router-dom';
import { NotFoundPage } from '@/app/NotFoundPage';
import { RecipeSaveControl } from '@/features/collections/components/RecipeSaveControl';
import { ReviewSection } from './ReviewSection';
import { strings } from './strings.vi';

/**
 * W-RV01 "Đánh giá cho …" page at /recipes/:id. The title comes from the card that linked here (router state).
 * shortcut: no recipe header/author check until the 060 detail page and GET /recipes/{id} land on main; then mount
 * <ReviewSection> inside that page and pass `isRecipeAuthor` (the server already refuses self-reviews with 403).
 */
export function RecipeReviewsPage() {
  const { id } = useParams();
  const recipeId = Number(id);
  const title = (useLocation().state as { title?: string } | null)?.title;
  if (!Number.isInteger(recipeId) || recipeId <= 0) return <NotFoundPage />;

  return (
    <div className="sx-stack" style={{ gap: 16 }}>
      <nav className="wx-crumbs" aria-label={strings.page.crumbsLabel}>
        <Link to="/">{strings.page.explore}</Link>
        <span aria-hidden="true">›</span>
        <span aria-current="page">{title ?? strings.page.fallbackTitle}</span>
      </nav>
      <div>
        <p className="wk-eyebrow">{strings.page.eyebrow}</p>
        <h1 className="wk-h1">{title ?? strings.page.fallbackTitle}</h1>
        <Link to={`/cooking/${recipeId}`} className="wk-btn wk-btn--primary" style={{ marginTop: 12 }}>
          {strings.page.startCooking}
        </Link>
      </div>
      {/* 080 stop-gap (research TA-4): the real detail page from #119 mounts this itself, then this line goes. */}
      <RecipeSaveControl recipeId={recipeId} />
      <ReviewSection key={recipeId} recipeId={recipeId} recipeTitle={title} />
    </div>
  );
}
