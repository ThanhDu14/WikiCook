import { useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '@/features/auth/authContext';
import { searchApi } from '../api/searchApi';
import { CategoryTile } from '../components/CategoryTile';
import { QuickFilters } from '../components/QuickFilters';
import { RecipeRow } from '../components/RecipeRow';
import { SearchBox } from '../components/SearchBox';
import { SessionGate } from '../components/SessionGate';
import { strings } from '../strings.vi';
import type { RecipeCard as RecipeCardType, SearchResponse, TaxonomyOption } from '../types';

const TONES = ['warm', 'olive', 'saffron', 'cream'] as const;
const MAX_TILES = 8;

/**
 * Rows of everyday family dishes, so the page is not only the latest posts. Only presentation: a row shows only while
 * its slug is an active category of GET /recipes/search/options (020 FR-009), since an unknown slug would be dropped
 * by the search and the row would list unrelated dishes under its title.
 */
const CATEGORY_ROWS = [
  { slug: 'mon-kho', title: 'Món kho đưa cơm', subtitle: 'Đậm đà, để được lâu, hợp bữa cơm nhà' },
  { slug: 'mon-canh', title: 'Canh cho bữa cơm', subtitle: 'Thanh mát, nấu nhanh trong 30 phút' },
  { slug: 'mon-xao', title: 'Món xào nhanh gọn', subtitle: 'Lửa lớn, vài phút là xong' },
] as const;

const loadNewest = () => searchApi.searchRecipes({ sort: 'NEWEST' });

/**
 * One search per category for the whole page: its tile and its row share it. A failure is forgotten, so a retry of
 * the row searches again.
 */
function categorySearches() {
  const cache = new Map<string, Promise<SearchResponse>>();
  return (slug: string) => {
    let search = cache.get(slug);
    if (!search) {
      search = searchApi.searchRecipes({ category: [slug] });
      search.catch(() => cache.delete(slug));
      cache.set(slug, search);
    }
    return search;
  };
}

type Featured = Pick<RecipeCardType, 'id' | 'title' | 'coverImageUrl' | 'totalTimeMinutes' | 'difficulty'>;

function readFeatured(): Featured | null {
  const hint = document.querySelector<HTMLMetaElement>('meta[name="featured-recipe"]');
  if (!hint) return null;
  try {
    const card = JSON.parse(decodeURIComponent(hint.content));
    return Number.isInteger(card?.id) && card.id > 0 && typeof card.title === 'string' &&
      Number.isFinite(card.totalTimeMinutes) && typeof card.difficulty === 'string' &&
      (card.coverImageUrl === null || typeof card.coverImageUrl === 'string') ? card : null;
  } catch {
    return null;
  }
}

export function HomePage() {
  const navigate = useNavigate();
  const displayName = useContext(AuthContext)?.account?.displayName;

  const [initial] = useState(readFeatured);
  const [featured, setFeatured] = useState(initial);
  const [loadingFeatured, setLoadingFeatured] = useState(!initial);
  const [errorFeatured, setErrorFeatured] = useState(false);
  const [coverFailed, setCoverFailed] = useState(false);

  // setState only after the response, so the effect below never sets state synchronously.
  const fetchFeatured = useCallback(
    () =>
      searchApi
        .getFeaturedRecipes(1)
        .then((res) => setFeatured(res.items[0] ?? null))
        .catch(() => setErrorFeatured(true))
        .finally(() => setLoadingFeatured(false)),
    [],
  );

  useEffect(() => {
    // A later SPA visit should request a fresh card.
    document.querySelector('meta[name="featured-recipe"]')?.remove();
    if (!initial) void fetchFeatured();
  }, [fetchFeatured, initial]);

  const retryFeatured = () => {
    setLoadingFeatured(true);
    setErrorFeatured(false);
    void fetchFeatured();
  };

  const handleSearch = (keyword: string) => {
    const trimmed = keyword.trim();
    navigate(trimmed ? `/search?${new URLSearchParams({ q: trimmed }).toString()}` : '/search');
  };

  const cover = featured?.coverImageUrl && !coverFailed ? featured.coverImageUrl : null;

  return (
    <div className="wk-desktop flex flex-col gap-ds-7">
      <section className={`wx-hero wx-home-hero${cover ? ' has-cover' : ''}`}>
        {cover && <img className="wx-home-hero__bg" src={cover} alt="" onError={() => setCoverFailed(true)} />}
        {loadingFeatured && <div className="wx-home-hero__bg wk-skel" aria-busy="true" data-testid="featured-skeleton" />}

        <div className="wx-home-hero__content">
          <p className="wk-eyebrow">{displayName ? `Chào ${displayName}` : strings.home.greeting}</p>
          <h1 className="wk-display">{strings.home.title}</h1>
          <SearchBox onSearch={handleSearch} inputClassName="min-h-[56px] min-[901px]:min-h-[60px] shadow-2" />
          <QuickFilters />
        </div>

        {!loadingFeatured && errorFeatured && (
          <div className="wx-home-hero__featured wk-state wk-state--error" role="alert">
            <p>{strings.home.featuredError}</p>
            <button type="button" className="wk-btn wk-btn--secondary wk-btn--sm" onClick={retryFeatured}>
              {strings.errorState.retry}
            </button>
          </div>
        )}

        {!loadingFeatured && !errorFeatured && featured && (
          <Link to={`/recipes/${featured.id}`} state={{ title: featured.title }} className="wx-home-hero__featured">
            <span className="wk-badge wk-badge--ai">{strings.home.featuredBadge}</span>
            <strong className="wx-home-hero__title">{featured.title}</strong>
            <span className="wk-small wk-muted">
              {strings.recipeCard.timeMinutes(featured.totalTimeMinutes)} · {strings.difficulty[featured.difficulty] ?? featured.difficulty}
            </span>
          </Link>
        )}
      </section>

      <SessionGate>
        <RecipeSections />
      </SessionGate>
    </div>
  );
}

/** The tiles and rows filled by searches, which hide recipes by the dietary profile of the member (020 FR-018). */
function RecipeSections() {
  // The admin-managed categories (020 FR-009); null while loading, [] when they cannot be loaded.
  const [categories, setCategories] = useState<TaxonomyOption[] | null>(null);
  useEffect(() => {
    let active = true;
    searchApi.getSearchOptions().then(
      (options) => active && setCategories(options.categories),
      () => active && setCategories([]),
    );
    return () => {
      active = false;
    };
  }, []);

  const [loadCategory] = useState(categorySearches);
  const loaders = useMemo(() => {
    const bySlug = new Map<string, () => Promise<SearchResponse>>();
    (categories ?? []).forEach((c) => bySlug.set(c.slug, () => loadCategory(c.slug)));
    return bySlug;
  }, [categories, loadCategory]);
  const tiles = (categories ?? []).slice(0, MAX_TILES);
  const rows = CATEGORY_ROWS.filter((row) => loaders.has(row.slug));

  return (
    <>
      {tiles.length > 0 && (
        <section aria-labelledby="categories-heading" className="flex flex-col gap-ds-4">
          <h2 id="categories-heading">Tìm theo loại món</h2>
          <nav className="wx-home-cats" aria-label="Loại món">
            {tiles.map((tile, index) => (
              <CategoryTile
                key={tile.slug}
                slug={tile.slug}
                name={tile.name}
                tone={TONES[index % TONES.length]}
                load={loaders.get(tile.slug)!}
              />
            ))}
          </nav>
        </section>
      )}

      <RecipeRow
        id="newest-heading"
        title={strings.home.newRecipesTitle}
        viewAllTo="/search?sort=NEWEST"
        load={loadNewest}
        errorText={strings.home.newestError}
        skeletonTestId="newest-skeleton"
      />

      {rows.map((row) => (
        <RecipeRow
          key={row.slug}
          id={`row-${row.slug}`}
          title={row.title}
          subtitle={row.subtitle}
          viewAllTo={`/search?category=${row.slug}`}
          load={loaders.get(row.slug)!}
          errorText="Không tải được danh sách món."
        />
      ))}
    </>
  );
}
