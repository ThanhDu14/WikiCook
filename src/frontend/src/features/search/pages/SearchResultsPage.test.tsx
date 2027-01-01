import { act, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse, delay } from 'msw';
import { authResponse } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { server } from '@/test/server';
import { searchHandlers } from '../__tests__/handlers';
import { SearchResultsPage } from './SearchResultsPage';

function renderSearchResults(initialUrl = '/search?q=ga') {
  return renderWithAuth([
    { path: '/search', element: <SearchResultsPage /> },
    { path: '/profile/dietary', element: <p>Dietary profile</p> },
  ], initialUrl);
}

describe('SearchResultsPage (T025, US1)', () => {
  beforeEach(() => {
    vi.spyOn(window, 'scrollTo').mockImplementation(() => {});
    server.use(...searchHandlers);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('waits for session restoration before searching a direct URL with dietary exclusions', async () => {
    const identities: (string | null)[] = [];
    server.use(
      http.post('/api/v1/auth/refresh', async () => {
        await delay(50);
        return authResponse({}, 'member');
      }),
      http.get('/api/v1/recipes/search', ({ request }) => {
        identities.push(request.headers.get('Authorization'));
        return HttpResponse.json({
          items: [], totalItems: 0, keyword: 'dau phong',
          dietary: { profileAvailable: true, applied: true, hiddenCount: 1, showingHidden: false },
        });
      }),
    );
    renderSearchResults('/search?q=dau+phong');
    await screen.findByRole('button', { name: 'Hiện cho lần tìm này' });
    expect(identities).toEqual(['Bearer member']);
  });

  it('does not assume a guest session when refresh is unavailable', async () => {
    const search = vi.fn();
    server.use(
      http.post('/api/v1/auth/refresh', () => HttpResponse.json({}, { status: 503 })),
      http.get('/api/v1/recipes/search', () => {
        search();
        return HttpResponse.json({}, { status: 503 });
      }),
    );
    renderSearchResults('/search?q=ga');
    await screen.findByRole('button', { name: 'Thử lại' });
    expect(search).not.toHaveBeenCalled();
  });

  it('clears stale results on a later failure and retries the same keyword, filters, sort and page', async () => {
    const { router } = renderSearchResults();
    await screen.findByText('Gà kho gừng');
    const attempts: string[] = [];
    server.use(
      http.get('/api/v1/recipes/search', ({ request }) => {
        attempts.push(new URL(request.url).search);
        if (attempts.length === 1) return HttpResponse.json({}, { status: 503 });
        return HttpResponse.json({ items: [], totalItems: 0, keyword: 'canh chua' });
      }),
    );
    const query = '?q=canh+chua&time=LE30&sort=NEWEST&page=2';
    await act(async () => { await router.navigate('/search' + query); });
    const retry = await screen.findByRole('button', { name: 'Thử lại' });
    expect(screen.queryByText('Gà kho gừng')).not.toBeInTheDocument();
    expect(screen.queryByText(/Đã ẩn 6 món/)).not.toBeInTheDocument();
    await userEvent.click(retry);
    await screen.findByText('Không tìm thấy “canh chua”');
    expect(router.state.location.search).toBe(query);
    expect(attempts).toEqual([query, query]);
  });

  it('opens the dietary profile from the all-hidden state', async () => {
    const { router } = renderSearchResults('/search?q=goi+ga');
    await userEvent.click(await screen.findByRole('button', { name: 'Sửa hồ sơ ăn uống' }));
    expect(router.state.location.pathname).toBe('/profile/dietary');
  });

  it('announces truncation even for zero matches and clears the notice for exactly 100 characters', async () => {
    const keyword = 'a'.repeat(100);
    server.use(
      http.get('/api/v1/recipes/search', ({ request }) => HttpResponse.json({
        items: [], totalItems: 0, keyword,
        keywordTruncated: new URL(request.url).searchParams.get('q') !== keyword,
      })),
    );
    const { router } = renderSearchResults('/search?q=' + keyword.repeat(3));
    await screen.findByText(/100 ký tự/);
    await act(async () => { await router.navigate('/search?q=' + keyword); });
    await waitFor(() => expect(screen.queryByText(/100 ký tự/)).not.toBeInTheDocument());
  });

  it('preserves the keyword when selecting, removing and resetting time filters', async () => {
    const user = userEvent.setup();
    const { router } = renderSearchResults('/search?q=ga&page=2');
    const time = { name: 'Dưới 30 phút' };
    await user.click(await screen.findByRole('button', { ...time, pressed: false }));
    expect(router.state.location.search).toBe('?q=ga&time=LE30');
    await user.click(await screen.findByRole('button', { ...time, pressed: true }));
    expect(router.state.location.search).toBe('?q=ga');
    await user.click(await screen.findByRole('button', { ...time, pressed: false }));
    await user.click(screen.getByRole('button', { name: 'Đặt lại' }));
    expect(router.state.location.search).toBe('?q=ga');
  });

  it('clears the calorie band on a second click and preserves the query', async () => {
    const user = userEvent.setup();
    const { router } = renderSearchResults('/search?q=ga');
    const band = { name: 'Dưới 300 kcal' };
    await user.click(await screen.findByRole('button', { name: /^Calo mỗi phần/ }));
    await user.click(await screen.findByRole('button', { ...band, pressed: false }));
    expect(router.state.location.search).toContain('calories=UNDER_300');
    await user.click(await screen.findByRole('button', { ...band, pressed: true }));
    expect(router.state.location.search).toBe('?q=ga');
  });

  it('clears a calorie band applied from the URL through the mobile sheet', async () => {
    const user = userEvent.setup();
    const { router } = renderSearchResults('/search?q=ga&calories=UNDER_300');
    await screen.findByRole('button', { name: 'Dưới 300 kcal', pressed: true });
    await user.click(screen.getByRole('button', { name: 'Bộ lọc 1 đang chọn' }));
    const sheet = within(await screen.findByRole('dialog'));
    await user.click(sheet.getByRole('button', { name: 'Dưới 300 kcal', pressed: true }));
    await user.click(sheet.getByRole('button', { name: /Hiện .* kết quả/ }));
    expect(router.state.location.search).toBe('?q=ga');
  });

  it('has the filter button next to the search box (SR02)', async () => {
    renderSearchResults('/search?q=ga&calories=UNDER_300');
    const head = (await screen.findByRole('searchbox')).closest('header')!;
    expect(within(head).getByRole('button', { name: 'Bộ lọc 1 đang chọn' })).toBeInTheDocument();
  });

  it('displays loading skeleton while fetching initial results', async () => {
    server.use(
      http.get('/api/v1/recipes/search', async () => {
        await delay(50);
        return HttpResponse.json({
          items: [],
          page: 1,
          pageSize: 21,
          totalItems: 0,
          totalPages: 0,
          sort: 'RELEVANCE',
          keyword: 'ga',
          keywordTruncated: false,
          appliedFilters: { time: null, cuisines: [], categories: [], difficulties: [], methods: [], diet: null },
          dietary: { profileAvailable: false, applied: false, hiddenCount: 0, showingHidden: false },
        });
      }),
    );

    renderSearchResults('/search?q=ga');

    expect(screen.getByTestId('loading-skeleton')).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.queryByTestId('loading-skeleton')).not.toBeInTheDocument();
    });
  });

  it('renders results with "42 công thức cho “ga”"', async () => {
    renderSearchResults('/search?q=ga');

    expect(await screen.findByText(/42 công thức/i)).toBeInTheDocument();
    expect(screen.getByText('Gà kho gừng')).toBeInTheDocument();
    expect(screen.getByText('Cháo gà hành phi')).toBeInTheDocument();
  });

  it('announces results count in an aria-live region', async () => {
    renderSearchResults('/search?q=ga');

    const liveRegion = await screen.findByRole('status');
    expect(liveRegion).toHaveAttribute('aria-live', 'polite');
    expect(liveRegion).toHaveTextContent(/42 công thức/i);
  });

  it('echoes keyword safely as plain text even when it contains tags or scripts', async () => {
    const dangerousKeyword = 'ga<script>alert("xss")</script>';
    server.use(
      http.get('/api/v1/recipes/search', () => {
        return HttpResponse.json({
          items: [],
          page: 1,
          pageSize: 21,
          totalItems: 0,
          totalPages: 0,
          sort: 'RELEVANCE',
          keyword: dangerousKeyword,
          keywordTruncated: false,
          appliedFilters: { time: null, cuisines: [], categories: [], difficulties: [], methods: [], diet: null },
          dietary: { profileAvailable: false, applied: false, hiddenCount: 0, showingHidden: false },
        });
      }),
    );

    renderSearchResults(`/search?q=${encodeURIComponent(dangerousKeyword)}`);

    expect(
      await screen.findByRole('heading', {
        level: 2,
        name: `Không tìm thấy “${dangerousKeyword}”`,
      }),
    ).toBeInTheDocument();
    expect(document.querySelector('script')).toBeNull();
  });

  it('renders empty state SR-04 with suggestions when no results match', async () => {
    renderSearchResults('/search?q=xyzabc');

    expect(await screen.findByRole('heading', { level: 2, name: 'Không tìm thấy “xyzabc”' })).toBeInTheDocument();
    expect(
      screen.getByText('Thử kiểm tra chính tả, bỏ bộ lọc cuối cùng hoặc dùng từ ngắn hơn.'),
    ).toBeInTheDocument();
  });

  it('renders error state SR-07 with "Thử lại" button and retries keeping search state', async () => {
    let fail = true;
    server.use(
      http.get('/api/v1/recipes/search', () => {
        if (fail) {
          return HttpResponse.json({ status: 500, title: 'Server Error' }, { status: 500 });
        }
        return HttpResponse.json({
          items: [
            {
              id: 101,
              title: 'Gà kho gừng',
              coverImageUrl: null,
              totalTimeMinutes: 25,
              difficulty: 'EASY',
              ratingAvg: 4.7,
              reviewCount: 88,
              cuisine: 'Việt Nam',
              conflicts: [],
            },
          ],
          page: 1,
          pageSize: 21,
          totalItems: 1,
          totalPages: 1,
          sort: 'RELEVANCE',
          keyword: 'ga',
          keywordTruncated: false,
          appliedFilters: { time: null, cuisines: [], categories: [], difficulties: [], methods: [], diet: null },
          dietary: { profileAvailable: false, applied: false, hiddenCount: 0, showingHidden: false },
        });
      }),
    );

    renderSearchResults('/search?q=ga');

    expect(await screen.findByRole('heading', { level: 2, name: 'Không tải được kết quả' })).toBeInTheDocument();
    expect(screen.getByText('Từ khóa và bộ lọc vẫn được giữ nguyên.')).toBeInTheDocument();

    const retryBtn = screen.getByRole('button', { name: /Thử lại/i });
    expect(retryBtn).toBeInTheDocument();

    fail = false;
    await userEvent.click(retryBtn);

    expect(await screen.findByText('Gà kho gừng')).toBeInTheDocument();
  });

  describe('Dietary Profile Integration (US3, T037)', () => {
    it('renders dietary notice SR-02 and reveals hidden results on click', async () => {
      const { router } = renderSearchResults('/search?q=ga');

      // SR-02 banner
      expect(
        await screen.findByText(/Đã ẩn 6 món theo hồ sơ ăn uống/i),
      ).toBeInTheDocument();

      const showBtn = screen.getByRole('button', { name: /Hiện cho lần tìm này/i });
      await userEvent.click(showBtn);

      // URL should have showHidden=true
      await waitFor(() => {
        expect(router.state.location.search).toContain('showHidden=true');
      });

      // SR-06 warning banner
      expect(
        await screen.findByText(/Đang hiện 1 món không hợp hồ sơ/i),
      ).toBeInTheDocument();
    });

    it('renders SR-05 all-hidden empty state when all matches are hidden', async () => {
      const { router } = renderSearchResults('/search?q=goi ga');

      expect(
        await screen.findByRole('heading', { level: 2, name: 'Cả 4 món đều bị ẩn' }),
      ).toBeInTheDocument();

      const showBtn = screen.getByRole('button', { name: /Hiện cho lần tìm này/i });
      await userEvent.click(showBtn);

      await waitFor(() => {
        expect(router.state.location.search).toContain('showHidden=true');
      });
      expect(await screen.findByText('Gỏi gà bắp cải')).toBeInTheDocument();
    });

    it('does not display any dietary banner for guests (profileAvailable=false)', async () => {
      renderSearchResults('/search?q=xyzabc');

      await screen.findByRole('heading', { level: 2, name: 'Không tìm thấy “xyzabc”' });
      expect(screen.queryByText(/hồ sơ ăn uống/i)).not.toBeInTheDocument();
      expect(screen.queryByText(/Hiện cho lần tìm này/i)).not.toBeInTheDocument();
    });
  });

  describe('Sorting and Pagination (US4, T039)', () => {
    it('changes sort order and resets to page 1', async () => {
      const { router } = renderSearchResults('/search?q=ga&page=2');

      const sortSelect = await screen.findByLabelText(/Sắp xếp/i);
      expect(sortSelect).toBeInTheDocument();

      await userEvent.selectOptions(sortSelect, 'TOP_RATED');

      await waitFor(() => {
        expect(router.state.location.search).toContain('sort=TOP_RATED');
        // page 1 is default so page param should be dropped or reset
        expect(router.state.location.search).not.toContain('page=2');
      });
    });

    it('navigates between pages and scrolls to top', async () => {
      const { router } = renderSearchResults('/search?q=ga');

      // Wait for results
      await screen.findByText('Gà kho gừng');

      const page2Btn = screen.getByRole('button', { name: '2' });
      await userEvent.click(page2Btn);

      await waitFor(() => {
        expect(router.state.location.search).toContain('page=2');
      });
      expect(window.scrollTo).toHaveBeenCalledWith({ top: 0, behavior: 'smooth' });
    });

    it('restores previous search state when pressing browser back', async () => {
      const { router } = renderSearchResults('/search?q=ga');

      await screen.findByText('Gà kho gừng');

      const page2Btn = screen.getByRole('button', { name: '2' });
      await userEvent.click(page2Btn);

      await waitFor(() => {
        expect(router.state.location.search).toContain('page=2');
      });

      // User hits back
      await act(async () => {
        router.navigate(-1);
      });

      await waitFor(() => {
        expect(router.state.location.search).not.toContain('page=2');
      });
    });
  });
});
