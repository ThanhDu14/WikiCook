import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import type { MealPlanImportPreview } from '../services/types';
import { ImportMealPlanDialog } from './ImportMealPlanDialog';

function previewOf(weekStart: string): MealPlanImportPreview {
  return {
    weekStart,
    skippedUnavailable: 0,
    dishes: [
      {
        mealPlanItemId: 11,
        recipeId: 1,
        recipeTitle: 'Bò kho',
        baseServings: 2,
        servings: 4,
        ingredients: [
          { ingredientId: 100, name: 'Hành tây', quantity: 100, unit: 'g' },
          { ingredientId: 200, name: 'Muối', quantity: null, unit: 'vừa đủ' },
        ],
      },
      {
        mealPlanItemId: 12,
        recipeId: 2,
        recipeTitle: 'Gà xào',
        baseServings: 2,
        servings: 2,
        ingredients: [
          { ingredientId: 100, name: 'Hành tây', quantity: 100, unit: 'g' },
          { ingredientId: 300, name: 'Thịt gà', quantity: 500, unit: 'g' },
        ],
      },
    ],
  };
}

const loadPreview = vi.fn((week: string) => Promise.resolve(previewOf(week)));

describe('ImportMealPlanDialog (US2 FR-004, Q10)', () => {
  it('reviews the week first: dishes, summed ingredients and the staple badge', async () => {
    render(
      <ImportMealPlanDialog initialWeek="2026-11-23" listHasItems={false} onSubmit={vi.fn()} onClose={vi.fn()} loadPreview={loadPreview} />,
    );

    expect(await screen.findByText('2 món trong tuần')).toBeInTheDocument();
    const onion = screen.getByRole('checkbox', { name: 'Hành tây' }).closest('li')!;
    expect(within(onion).getByText('300 g')).toBeInTheDocument(); // 100 g x2 + 100 g
    expect(screen.getByRole('checkbox', { name: /Muối/ }).closest('li')).toHaveTextContent('gia vị cơ bản');
    expect(screen.getByText('Nguyên liệu (3/3)')).toBeInTheDocument();
  });

  it('sends the deselected staples and a changed serving count, which the import then leaves out or scales', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined);
    const onClose = vi.fn();
    render(
      <ImportMealPlanDialog initialWeek="2026-11-23" listHasItems={false} onSubmit={onSubmit} onClose={onClose} loadPreview={loadPreview} />,
    );
    const user = userEvent.setup();

    await user.click(await screen.findByRole('button', { name: 'Bỏ chọn gia vị cơ bản' }));
    expect(screen.getByRole('checkbox', { name: /Muối/ })).not.toBeChecked();
    await user.click(screen.getByRole('button', { name: 'Thêm khẩu phần Gà xào' }));
    expect(screen.getByRole('checkbox', { name: 'Thịt gà' }).closest('li')).toHaveTextContent('625 g');
    await user.click(screen.getByRole('button', { name: 'Nhập nguyên liệu' }));

    expect(onSubmit).toHaveBeenCalledWith(
      {
        weekStart: '2026-11-23',
        mode: 'MERGE',
        excludedIngredientIds: [200],
        servingOverrides: [{ mealPlanItemId: 12, targetServings: 2.5 }],
      },
      expect.any(String),
    );
    expect(onClose).toHaveBeenCalled();
  });

  it('loads the chosen week, and lets the user archive the current list when it has items', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined);
    render(<ImportMealPlanDialog initialWeek="2026-11-23" listHasItems onSubmit={onSubmit} onClose={vi.fn()} loadPreview={loadPreview} />);
    const user = userEvent.setup();

    await user.click(screen.getByRole('button', { name: 'Tuần sau' }));
    expect(screen.getByText('30/11 – 06/12/2026')).toBeInTheDocument();
    await user.click(await screen.findByRole('radio', { name: /bắt đầu danh sách mới/ }));
    await user.click(screen.getByRole('button', { name: 'Nhập nguyên liệu' }));

    expect(loadPreview).toHaveBeenLastCalledWith('2026-11-30');
    expect(onSubmit).toHaveBeenCalledWith(
      expect.objectContaining({ weekStart: '2026-11-30', mode: 'ARCHIVE_AND_NEW', excludedIngredientIds: [] }),
      expect.any(String),
    );
  });

  it('retries a failed import with the same key, and uses a new key once the request changes', async () => {
    const onSubmit = vi.fn().mockRejectedValue(new Error('network'));
    const onClose = vi.fn();
    render(
      <ImportMealPlanDialog
        initialWeek="2026-11-23"
        listHasItems={false}
        onSubmit={onSubmit}
        onClose={onClose}
        error="Không nhập được."
        loadPreview={loadPreview}
      />,
    );
    const user = userEvent.setup();
    const confirm = await screen.findByRole('button', { name: 'Nhập nguyên liệu' });

    await user.click(confirm);
    expect(await screen.findByRole('alert')).toHaveTextContent('Không nhập được.');
    await user.click(confirm);
    await user.click(screen.getByRole('checkbox', { name: 'Thịt gà' }));
    await user.click(confirm);

    const keys = onSubmit.mock.calls.map((call) => call[1]);
    expect(keys[0]).toBe(keys[1]);
    expect(keys[2]).not.toBe(keys[0]);
    expect(onClose).not.toHaveBeenCalled();
  });

  it('says when the week has no dish, and tells about skipped dishes', async () => {
    const empty = Object.assign(new Error('422'), { status: 422 });
    render(
      <ImportMealPlanDialog
        initialWeek="2026-11-23"
        listHasItems={false}
        skippedUnavailable={2}
        onSubmit={vi.fn()}
        onClose={vi.fn()}
        loadPreview={() => Promise.reject(empty)}
      />,
    );

    expect(await screen.findByText('Thực đơn tuần này chưa có món nào để đi chợ.')).toBeInTheDocument();
    expect(screen.getByText(/2 món không còn khả dụng/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Nhập nguyên liệu' })).toBeDisabled();
  });

  it('ignores the preview of a week the user already left', async () => {
    let resolveOld: (p: MealPlanImportPreview) => void = () => {};
    const slow = vi.fn((week: string) =>
      week === '2026-11-23'
        ? new Promise<MealPlanImportPreview>((resolve) => (resolveOld = resolve))
        : Promise.resolve({ ...previewOf(week), dishes: [previewOf(week).dishes[1]] }),
    );
    render(<ImportMealPlanDialog initialWeek="2026-11-23" listHasItems={false} onSubmit={vi.fn()} onClose={vi.fn()} loadPreview={slow} />);
    await userEvent.setup().click(screen.getByRole('button', { name: 'Tuần sau' }));
    expect(await screen.findByText('1 món trong tuần')).toBeInTheDocument();

    resolveOld(previewOf('2026-11-23'));
    await waitFor(() => expect(screen.getByText('1 món trong tuần')).toBeInTheDocument());
    expect(screen.queryByText('2 món trong tuần')).not.toBeInTheDocument();
  });

  it('shows a clear offline notice without calling loadPreview, and reloads automatically when back online', async () => {
    const originalOnline = navigator.onLine;
    Object.defineProperty(navigator, 'onLine', { configurable: true, value: false });
    const fetchPreview = vi.fn((week: string) => Promise.resolve(previewOf(week)));

    try {
      render(
        <ImportMealPlanDialog
          initialWeek="2026-11-23"
          listHasItems={false}
          onSubmit={vi.fn()}
          onClose={vi.fn()}
          loadPreview={fetchPreview}
        />,
      );

      expect(screen.getByText('Cần kết nối mạng để nhập nguyên liệu từ thực đơn tuần.')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: 'Nhập nguyên liệu' })).toBeDisabled();
      expect(fetchPreview).not.toHaveBeenCalled();

      Object.defineProperty(navigator, 'onLine', { configurable: true, value: true });
      window.dispatchEvent(new Event('online'));

      expect(await screen.findByText('2 món trong tuần')).toBeInTheDocument();
      expect(fetchPreview).toHaveBeenCalledWith('2026-11-23');
    } finally {
      Object.defineProperty(navigator, 'onLine', { configurable: true, value: originalOnline });
    }
  });
});
