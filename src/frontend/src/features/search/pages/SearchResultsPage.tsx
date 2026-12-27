import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import { searchApi } from '../api/searchApi';
import { ActiveFilterChips } from '../components/ActiveFilterChips';
import { DietaryNotice, DietaryAllHiddenState } from '../components/DietaryNotice';
import { FilterPanel } from '../components/FilterPanel';
import { FilterSheet } from '../components/FilterSheet';
import { Pagination } from '../components/Pagination';
import { EmptyState, ErrorState, LoadingState } from '../components/ResultStates';
import { ResultsList } from '../components/ResultsList';
import { SearchBox } from '../components/SearchBox';
import { SessionGate } from '../components/SessionGate';
import { SortSelect } from '../components/SortSelect';
import { useRecipeSearch } from '../hooks/useRecipeSearch';
import { countFilters, parseSearchState, toSearchParams, updateSearchState } from '../lib/searchState';
import { strings } from '../strings.vi';
import type { SearchOptions, SearchSort, SearchState } from '../types';

export function SearchResultsPage() {
  return (
    <SessionGate>
      <SearchResults />
    </SessionGate>
  );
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

  const filterCount = countFilters(searchState);
  const conflictingCount = data?.items.filter(
    (item) => item.conflicts && item.conflicts.length > 0,
  ).length;

  return (
    <div className="wx-search">
      <header className="wx-search__head">
        <Link to="/" className="wk-icon-btn wk-icon-btn--plain" aria-label={strings.search.backAriaLabel}>
          <Icon name="chevronLeft" />
        </Link>
        <h1 className="wk-h2 max-md:sr-only">{strings.search.title}</h1>
        <SearchBox className="wx-search__box" initialValue={searchState.q ?? ''} onSearch={handleSearch} />
      </header>

      <div className="wx-search__layout">
        {/* Desktop sidebar filter panel (>= 768px) */}
        <div className="wx-search__side">
          {options && <FilterPanel options={options} selected={searchState} onChange={handleApplyFilters} />}
        </div>

        <div className="sx-stack w-full" style={{ gap: '16px', flex: 1, minWidth: 0, overflowWrap: 'anywhere' }}>
          {/* Results count, filters (< 768px) and sort select (T039, US4) */}
          <div className="wx-search__bar">
            {data && (
              <p className="wx-search__count" role="status" aria-live="polite">
                <strong>{strings.search.resultsCount(data.totalItems, data.keyword)}</strong>
                {data.keywordTruncated && <span className="wk-muted wk-small block">{strings.search.keywordTruncated}</span>}
              </p>
            )}
            <button
              className="wk-btn wk-btn--secondary wk-btn--sm md:!hidden"
              type="button"
              aria-haspopup="dialog"
              onClick={() => setIsFilterSheetOpen(true)}
            >
              <Icon name="sliders" />
              {strings.search.filterButton}
              {filterCount > 0 && (
                <span className="wx-count">
                  {filterCount}
                  <span className="sr-only"> {strings.filters.chosen}</span>
                </span>
              )}
            </button>
            {data && data.totalItems > 0 && (
              <SortSelect
                className="wx-search__sort"
                value={data.sort}
                hasKeyword={Boolean(data.keyword && data.keyword.trim())}
                onChange={handleSortChange}
              />
            )}
          </div>

          {/* Active filter chips (T032) */}
          <ActiveFilterChips
            appliedFilters={data?.appliedFilters ?? options}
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
