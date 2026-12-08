import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { AiGenerateDialog } from '../components/AiGenerateDialog';
import { draftResponse, options, WEEK } from './fixtures';

/** Generation that never answers by itself (the test cancels it), and every DELETE it receives. */
function slowGenerationAndCancels() {
  const cancelled: string[] = [];
  const requestIds: string[] = [];
  server.use(
    http.post(`/api/v1/ai-planner/weeks/${WEEK}/generations`, async ({ request }) => {
      requestIds.push(((await request.json()) as { requestId: string }).requestId);
      await new Promise((resolve) => setTimeout(resolve, 30_000));
      return HttpResponse.json(draftResponse());
    }),
    http.delete('/api/v1/ai-planner/generations/:requestId', ({ params }) => {
      cancelled.push(params.requestId as string);
      return new HttpResponse(null, { status: 204 });
    }),
  );
  return { cancelled, requestIds };
}

function renderDialog() {
  const onDraft = vi.fn();
  const view = render(<AiGenerateDialog weekStart={WEEK} options={options()} onDraft={onDraft} onClose={vi.fn()} />);
  return { onDraft, ...view };
}

async function startGenerating() {
  await userEvent.click(screen.getByRole('button', { name: 'Tạo thực đơn' }));
  expect(await screen.findByText('Đang chọn món cho tuần')).toBeInTheDocument();
}

const flush = () => act(() => new Promise((resolve) => setTimeout(resolve, 50)));

describe('cancelling a generation (T078)', () => {
  let setItem: ReturnType<typeof vi.spyOn>;

  beforeEach(() => {
    setItem = vi.spyOn(Storage.prototype, 'setItem');
  });

  afterEach(() => {
    setItem.mockRestore();
  });

  it('"Hủy" aborts the wait, tells the server with the same requestId and goes back to the form (US1-4)', async () => {
    const { cancelled, requestIds } = slowGenerationAndCancels();
    const { onDraft } = renderDialog();
    await startGenerating();

    await userEvent.click(screen.getByRole('button', { name: 'Hủy' }));

    expect(await screen.findByRole('button', { name: 'Tạo thực đơn' })).toBeInTheDocument();
    await flush();
    expect(cancelled).toEqual(requestIds);
    expect(cancelled).toHaveLength(1);
    expect(onDraft).not.toHaveBeenCalled();
  });

  it('offline while generating: keeps the requestId in memory and cancels it once back online (edge case)', async () => {
    const { cancelled, requestIds } = slowGenerationAndCancels();
    const { unmount } = renderDialog();
    await startGenerating();

    act(() => {
      window.dispatchEvent(new Event('offline'));
    });
    // 030 hides the calendar and its actions offline: the dialog goes away with them
    unmount();
    await flush();
    expect(cancelled).toEqual([]);

    act(() => {
      window.dispatchEvent(new Event('online'));
    });
    await flush();
    expect(cancelled).toEqual(requestIds);

    act(() => {
      window.dispatchEvent(new Event('online'));
    });
    await flush();
    expect(cancelled, 'exactly once').toHaveLength(1);
    expect(setItem).not.toHaveBeenCalled();
  });

  it('a lost answer (network error) cancels the generation so it is not counted', async () => {
    const cancelled: string[] = [];
    server.use(
      http.post(`/api/v1/ai-planner/weeks/${WEEK}/generations`, () => HttpResponse.error()),
      http.delete('/api/v1/ai-planner/generations/:requestId', ({ params }) => {
        cancelled.push(params.requestId as string);
        return new HttpResponse(null, { status: 204 });
      }),
    );
    renderDialog();
    await userEvent.click(screen.getByRole('button', { name: 'Tạo thực đơn' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Mất kết nối mạng');
    await flush();
    expect(cancelled).toHaveLength(1);
    expect(setItem).not.toHaveBeenCalled();
  });
});
