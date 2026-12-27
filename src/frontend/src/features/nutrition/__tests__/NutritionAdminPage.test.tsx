import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { NutritionAdminPage } from '../admin/NutritionAdminPage';
import { vi as text } from '../strings.vi';
import type { EstimatePage, EstimateRow } from '../types';

const row = (over: Partial<EstimateRow>): EstimateRow => ({
  recipeId: 1,
  title: 'Phở bò',
  status: 'AVAILABLE',
  kcal: 520,
  lastAttemptAt: '2026-12-05T03:00:00Z',
  lastOutcome: 'SUCCESS',
  lastReason: null,
  hiddenReason: null,
  queued: false,
  ...over,
});

const page = (items: EstimateRow[], totalElements = items.length, p = 0): EstimatePage => ({
  items,
  page: p,
  size: 20,
  totalElements,
});

function serve(rows: EstimateRow[], totalElements?: number) {
  const queries: string[] = [];
  server.use(
    http.get('/api/v1/admin/nutrition', ({ request }) => {
      const url = new URL(request.url);
      queries.push(url.search);
      return HttpResponse.json(page(rows, totalElements, Number(url.searchParams.get('page') ?? 0)));
    }),
  );
  return queries;
}

describe('NutritionAdminPage (T064)', () => {
  it('lists name, status, last attempt and the Vietnamese reason', async () => {
    serve([
      row({}),
      row({ recipeId: 2, title: 'Canh chua', status: 'FAILED', kcal: null, lastOutcome: 'FAILED', lastReason: 'AI_ERROR' }),
    ]);
    render(<NutritionAdminPage />);

    const failed = (await screen.findByText('Canh chua')).closest('tr') as HTMLElement;
    expect(within(failed).getByText(text.admin.status.FAILED)).toBeInTheDocument();
    expect(within(failed).getByText(text.admin.reason.AI_ERROR)).toBeInTheDocument();
    const ok = screen.getByText('Phở bò').closest('tr') as HTMLElement;
    expect(within(ok).getByText(/520 kcal/)).toBeInTheDocument();
  });

  it('filters by status and searches the name after a pause', async () => {
    const queries = serve([row({})]);
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.selectOptions(screen.getByLabelText(text.admin.page.statusFilter), 'FAILED');
    await waitFor(() => expect(queries.at(-1)).toContain('status=FAILED'));
    await userEvent.type(screen.getByLabelText(text.admin.page.search), 'pho');
    await waitFor(() => expect(queries.at(-1)).toContain('q=pho'));
    expect(queries.filter((q) => q.includes('q=p') && !q.includes('q=pho'))).toHaveLength(0);
  });

  it('pages through the results', async () => {
    const queries = serve([row({})], 45);
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.click(screen.getByRole('button', { name: text.admin.page.next }));
    await waitFor(() => expect(queries.at(-1)).toContain('page=1'));
  });

  it('recalculates and shows the row as queued', async () => {
    let queued = false;
    server.use(
      http.get('/api/v1/admin/nutrition', () => HttpResponse.json(page([row({ queued })]))),
      http.post('/api/v1/admin/nutrition/:id/recalculate', () => {
        queued = true;
        return new HttpResponse(null, { status: 202 });
      }),
    );
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.click(screen.getByRole('button', { name: text.admin.page.recalculate }));

    expect(await screen.findByText(text.admin.page.queued)).toBeInTheDocument();
  });

  it('does not show the placeholder outcome of an attempt that is still queued or running', async () => {
    serve([row({ queued: true, lastOutcome: 'FAILED', lastReason: null })]);
    render(<NutritionAdminPage />);

    const cells = within((await screen.findByText('Phở bò')).closest('tr')!);
    expect(cells.getByText(text.admin.page.queued)).toBeInTheDocument();
    expect(cells.queryByText(text.admin.outcome.FAILED)).not.toBeInTheDocument();
  });

  it('refreshes by itself until no row is queued', async () => {
    let calls = 0;
    server.use(
      http.get('/api/v1/admin/nutrition', () => {
        calls += 1;
        return HttpResponse.json(
          page([calls === 1 ? row({ queued: true, lastOutcome: 'FAILED' }) : row({ kcal: 610, queued: false })]),
        );
      }),
    );
    render(<NutritionAdminPage />);
    await screen.findByText(text.admin.page.queued);

    expect(await screen.findByText(text.admin.outcome.SUCCESS, {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByText(text.admin.page.queued)).not.toBeInTheDocument();
  }, 10000);

  it('asks for a reason of 1 to 300 characters before hiding', async () => {
    let body: unknown = null;
    serve([row({})]);
    server.use(
      http.post('/api/v1/admin/nutrition/:id/hide', async ({ request }) => {
        body = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.click(screen.getByRole('button', { name: text.admin.page.hide }));
    const dialog = screen.getByRole('dialog');
    const confirm = within(dialog).getByRole('button', { name: text.admin.page.confirmHide });
    expect(confirm).toBeDisabled();
    const reason = within(dialog).getByLabelText(text.admin.page.hideReason);
    await userEvent.click(reason);
    await userEvent.paste('x'.repeat(301));
    expect(confirm).toBeDisabled();
    await userEvent.clear(reason);
    await userEvent.type(reason, 'Số liệu sai');
    await userEvent.click(confirm);

    await waitFor(() => expect(body).toEqual({ reason: 'Số liệu sai' }));
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
  });

  it('unhides a hidden estimate', async () => {
    let called = false;
    serve([row({ status: 'HIDDEN', hiddenReason: 'sai' })]);
    server.use(
      http.post('/api/v1/admin/nutrition/:id/unhide', () => {
        called = true;
        return new HttpResponse(null, { status: 204 });
      }),
    );
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.click(screen.getByRole('button', { name: text.admin.page.unhide }));
    await waitFor(() => expect(called).toBe(true));
  });

  it('shows the attempt history of a recipe', async () => {
    serve([row({})]);
    server.use(
      http.get('/api/v1/admin/nutrition/:id/attempts', () =>
        HttpResponse.json([
          { createdAt: '2026-12-05T03:00:00Z', trigger: 'ADMIN_RECALC', outcome: 'REJECTED', calledLlm: true, reason: 'MALFORMED', actorName: 'Quản trị A' },
        ]),
      ),
    );
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    await userEvent.click(screen.getByRole('button', { name: text.admin.page.history }));

    const dialog = await screen.findByRole('dialog');
    expect(await within(dialog).findByText(text.admin.reason.MALFORMED)).toBeInTheDocument();
    expect(within(dialog).getByText(text.admin.trigger.ADMIN_RECALC)).toBeInTheDocument();
    expect(within(dialog).getByText('Quản trị A')).toBeInTheDocument();
  });

  it.each([
    ['history', text.admin.page.history],
    ['hide', text.admin.page.hide],
  ])('the %s dialog takes the focus, closes with Escape and gives the focus back', async (_name, opener) => {
    serve([row({})]);
    server.use(http.get('/api/v1/admin/nutrition/:id/attempts', () => HttpResponse.json([])));
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');
    const button = screen.getByRole('button', { name: opener });

    await userEvent.click(button);
    const dialog = screen.getByRole('dialog');
    expect(dialog.contains(document.activeElement)).toBe(true);
    await userEvent.tab();
    await userEvent.tab();
    await userEvent.tab();
    expect(dialog.contains(document.activeElement)).toBe(true);
    await userEvent.keyboard('{Escape}');

    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(button).toHaveFocus();
  });

  it('scrolls the table sideways on a phone instead of squeezing its columns', async () => {
    serve([row({})]);
    render(<NutritionAdminPage />);
    await screen.findByText('Phở bò');

    expect(screen.getByRole('table').parentElement).toHaveClass('admin-table-scroll');
  });

  it('says the page is for administrators on 403', async () => {
    server.use(
      http.get('/api/v1/admin/nutrition', () =>
        HttpResponse.json({ status: 403, code: 'ACCESS_DENIED' }, { status: 403, headers: { 'Content-Type': 'application/problem+json' } }),
      ),
    );
    render(<NutritionAdminPage />);

    expect(await screen.findByText(text.admin.page.forbidden)).toBeInTheDocument();
  });
});
