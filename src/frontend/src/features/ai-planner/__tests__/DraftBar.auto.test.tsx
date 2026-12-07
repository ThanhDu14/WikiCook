import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { AiGenerateDialog } from '../components/AiGenerateDialog';
import { DraftBar } from '../components/DraftBar';
import { toDraftItems } from '../hooks/useAiDraft';
import { draftResponse, options, WEEK } from './fixtures';

const autoDraft = (notice: 'AUTO_NO_AI' | 'AI_DAILY_CAP') =>
  draftResponse({ mode: 'AUTO', notice, items: draftResponse().items.map((i) => ({ ...i, source: 'AUTO' as const })) });

describe('backup draft without AI (T079)', () => {
  it('says "Tạo tự động, không dùng AI" and labels the draft and its dishes "Auto" (US6-3)', () => {
    const draft = autoDraft('AUTO_NO_AI');
    render(<DraftBar draft={draft} />);

    expect(screen.getByText('Tạo tự động, không dùng AI')).toBeInTheDocument();
    expect(screen.getByText('Auto')).toBeInTheDocument();
    expect(toDraftItems(draft).filter((i) => i.recipeId !== null).every((i) => i.source === 'AUTO')).toBe(true);
  });

  it('says "AI đã hết lượt hôm nay" when the daily cap made it (FR-025a)', () => {
    render(<DraftBar draft={autoDraft('AI_DAILY_CAP')} />);

    expect(screen.getByText('AI đã hết lượt hôm nay')).toBeInTheDocument();
    expect(screen.queryByText('Tạo tự động, không dùng AI')).not.toBeInTheDocument();
  });

  it('503 BACKUP_UNAVAILABLE: suggests trying later or planning by hand, and leaves the week as it was (US6-6)', async () => {
    server.use(
      http.post(`/api/v1/ai-planner/weeks/${WEEK}/generations`, () =>
        HttpResponse.json({ status: 503, code: 'BACKUP_UNAVAILABLE' }, { status: 503 }),
      ),
    );
    const onDraft = vi.fn();
    render(<AiGenerateDialog weekStart={WEEK} options={options()} onDraft={onDraft} onClose={vi.fn()} />);
    await userEvent.click(screen.getByRole('button', { name: 'Tạo thực đơn' }));

    const alert = await screen.findByRole('alert');
    expect(alert).toHaveTextContent('tự chọn món');
    expect(alert).toHaveTextContent('thử lại sau');
    expect(onDraft).not.toHaveBeenCalled();
    expect(screen.getByRole('button', { name: 'Tạo thực đơn' })).toBeEnabled();
  });
});
