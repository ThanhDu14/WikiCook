import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '@/features/auth/useAuth';
import { searchApi } from '../api/searchApi';
import { ActiveFilterChips } from '../components/ActiveFilterChips';
import { DietaryNotice, DietaryAllHiddenState } from '../components/DietaryNotice';
import { FilterPanel } from '../components/FilterPanel';
import { FilterSheet } from '../components/FilterSheet';
import { Pagination } from '../components/Pagination';
import { EmptyState, ErrorState, LoadingState } from '../components/ResultStates';
import { ResultsList } from '../components/ResultsList';
import { SearchBox } from '../components/SearchBox';
import { SortSelect } from '../components/SortSelect';
import { useRecipeSearch } from '../hooks/useRecipeSearch';
import { parseSearchState, toSearchParams, updateSearchState } from '../lib/searchState';
import { strings } from '../strings.vi';
import type { SearchOptions, SearchSort, SearchState } from '../types';

export function SearchResultsPage() {
  const { status, account } = useAuth();
  // A reload restores the member asynchronously. Never issue a guest search in the meantime.
  if (status === 'loading') return <LoadingState />;
  if (status === 'expired' || (status === 'offline' && !account)) {
    // Retry session restoration on the same URL before loading personalized results.
    return <ErrorState onRetry={() => window.location.reload()} />;
  }

  // Discard the previous account's results even if the query string hasn't changed.
  return <SearchResults key={account?.id ?? 'guest'} />;
}

function SearchResults() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const searchState = parseSearchState(searchParams);
  const { data, loading, error, retry } = useRecipeSearch(searchState);

  const [options, setOptions] = useState<SearchOptions | null>(null);
  const [isFilterSheetOpen, setIsFilterSheetOpen] = useState(false);

  useEffect(() => {
    let cancelled = false;
    searchApi
      .getSearchOptions()
      .then((res) => {
        if (!cancelled) setOptions(res);
      })
      .catch(() => {});

    return () => {
      cancelled = true;
    };
  }, []);

  const handleSearch = (newKeyword: string) => {
    const next = updateSearchState(searchState, { q: newKeyword });
    setSearchParams(toSearchParams(next));
  };

  const handleApplyFilters = (appliedFilters: SearchState) => {
    const next = updateSearchState(searchState, {
      // Both panels emit a complete selection. Missing keys clear old URL filters.
      time: appliedFilters.time,
      cuisine: appliedFilters.cuisine,
      category: appliedFilters.category,
      difficulty: appliedFilters.difficulty,
      method: appliedFilters.method,
      diet: appliedFilters.diet,
      calories: appliedFilters.calories,
    });
    setSearchParams(toSearchParams(next));
  };

  const handleRemoveFilter = (key: keyof SearchState, value?: string) => {
    if (key === 'time' || key === 'diet' || key === 'calories') {
      const next = updateSearchState(searchState, { [key]: undefined });
      setSearchParams(toSearchParams(next));
    } else if (key === 'cuisine' || key === 'category' || key === 'difficulty' || key === 'method') {
      const current = (searchState[key] as string[] | undefined) ?? [];
      const nextArray = current.filter((item) => item !== value);
      const next = updateSearchState(searchState, {
        [key]: nextArray.length > 0 ? nextArray : undefined,
      } as Partial<SearchState>);
      setSearchParams(toSearchParams(next));
    }
  };

  const handleClearFilters = () => {
    const next = updateSearchState(
      { q: searchState.q, showHidden: searchState.showHidden },
      {
        time: undefined,
        cuisine: undefined,
        category: undefined,
        difficulty: undefined,
        method: undefined,
        diet: undefined,
        calories: undefined,
      },
    );
    setSearchParams(toSearchParams(next));
  };

  const handleShowHidden = () => {
    const next = updateSearchState(searchState, { showHidden: true });
    setSearchParams(toSearchParams(next));
  };

  const handleSortChange = (newSort: SearchSort) => {
    const next = updateSearchState(searchState, {
      sort: newSort,
      page: undefined,
    });
    setSearchParams(toSearchParams(next));
  };

  const handlePageChange = (newPage: number) => {
    const next = updateSearchState(searchState, {
      page: newPage === 1 ? undefined : newPage,
    });
    setSearchParams(toSearchParams(next));
  };

  const conflictingCount = data?.items.filter(
    (item) => item.conflicts && item.conflicts.length > 0,
  ).length;

  return (
    <div className="sx-stack" style={{ gap: '20px', maxWidth: '1080px', margin: '0 auto' }}>
      <header className="sx-top" style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
        <Link
          to="/"
          className="wk-icon-btn wk-icon-btn--plain"
          aria-label={strings.search.backAriaLabel}
        >
          <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="m15 18-6-6 6-6" />
          </svg>
        </Link>
        <h1 className="wk-h2" style={{ margin: 0 }}>
          {strings.search.title}
        </h1>
      </header>

      <div className="sx-row" style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
        <div className="sx-grow" style={{ flex: 1 }}>
          <SearchBox initialValue={searchState.q ?? ''} onSearch={handleSearch} />
        </div>
        <button
          className="wk-icon-btn"
          type="button"
          aria-label={strings.search.filterButtonAriaLabel}
          onClick={() => setIsFilterSheetOpen(true)}
        >
          <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M21 4h-7" />
            <path d="M10 4H3" />
            <path d="M21 12h-9" />
            <path d="M8 12H3" />
            <path d="M21 20h-5" />
            <path d="M12 20H3" />
            <path d="M14 2v4" />
            <path d="M8 10v4" />
            <path d="M16 18v4" />
          </svg>
        </button>
      </div>

      <div className="flex flex-col md:flex-row gap-ds-5 items-start">
        {/* Desktop sidebar filter panel (>= 768px) */}
        {options && (
          <div className="hidden md:block w-[280px] shrink-0">
            <FilterPanel
              options={options}
              selected={searchState}
              onChange={handleApplyFilters}
            />
          </div>
        )}

        <div className="sx-stack w-full" style={{ gap: '16px', flex: 1, minWidth: 0, overflowWrap: 'anywhere' }}>
          {/* Active filter chips (T032) */}
          <ActiveFilterChips
            appliedFilters={data?.appliedFilters}
            state={searchState}
            onRemove={handleRemoveFilter}
            onClearAll={handleClearFilters}
          />

          {/* Dietary notice / warning banner (T037, US3, SR-02, SR-06) */}
          {data && (data.totalItems > 0 || data.dietary?.showingHidden) && (
            <DietaryNotice
              notice={data.dietary}
              conflictingCount={conflictingCount}
              onShowHidden={handleShowHidden}
            />
          )}

          {/* Results count & sort select (T039, US4) */}
          {data && (
            <div
              className="sx-between"
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: '8px',
              }}
            >
              <p className="wk-small" role="status" aria-live="polite" style={{ margin: 0 }}>
                <strong>{strings.search.resultsCount(data.totalItems, data.keyword)}</strong>
                {data.keywordTruncated && <span className="wk-muted block">{strings.search.keywordTruncated}</span>}
              </p>
              {data.totalItems > 0 && (
                <SortSelect
                  value={data.sort}
                  hasKeyword={Boolean(data.keyword && data.keyword.trim())}
                  onChange={handleSortChange}
                />
              )}
            </div>
          )}

          {/* Content area: loading skeleton, error state, empty state or results list */}
          {loading && !data && <LoadingState />}

          {error && !data && <ErrorState onRetry={retry} />}

          {data &&
            data.totalItems === 0 &&
            data.dietary?.profileAvailable &&
            data.dietary?.applied &&
            data.dietary?.hiddenCount > 0 && (
              <DietaryAllHiddenState
                hiddenCount={data.dietary.hiddenCount}
                keyword={data.keyword || searchState.q || ''}
                onShowHidden={handleShowHidden}
                onEditProfile={() => navigate('/profile/dietary')}
              />
            )}

          {data &&
            data.totalItems === 0 &&
            !(
              data.dietary?.profileAvailable &&
              data.dietary?.applied &&
              data.dietary?.hiddenCount > 0
            ) && (
              <EmptyState
                keyword={data.keyword || searchState.q || ''}
                onClearFilters={handleClearFilters}
              />
            )}

          {data && data.totalItems > 0 && (
            <div
              aria-busy={loading || undefined}
              style={{
                opacity: loading ? 0.6 : 1,
                transition: 'opacity var(--motion-fast) var(--ease-out)',
              }}
            >
              <ResultsList items={data.items} />
              <Pagination
                currentPage={data.page}
                totalPages={data.totalPages}
                onPageChange={handlePageChange}
              />
            </div>
          )}
        </div>
      </div>

      {/* Mobile filter sheet (< 768px) */}
      {options && (
        <FilterSheet
          isOpen={isFilterSheetOpen}
          onClose={() => setIsFilterSheetOpen(false)}
          options={options}
          currentFilters={searchState}
          onApply={handleApplyFilters}
          totalResults={data?.totalItems ?? 0}
        />
      )}
    </div>
  );
}
