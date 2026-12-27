import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { mockSearchOptions } from '../__tests__/handlers';
import { FilterPanel } from './FilterPanel';

/** Opens a closed group of the panel. */
const openGroup = (name: RegExp) => userEvent.click(screen.getByRole('button', { name, expanded: false }));

describe('FilterPanel (T031, US2)', () => {
  it('renders filter groups dynamically from options without hardcoding taxonomy', () => {
    render(
      <FilterPanel
        options={mockSearchOptions}
        selected={{}}
        onChange={vi.fn()}
      />,
    );

    expect(screen.getByText('Việt Nam')).toBeInTheDocument();
    expect(screen.getByText('Nhật Bản')).toBeInTheDocument();
    expect(screen.getByText('Món chính')).toBeInTheDocument();
    expect(screen.getByText('Canh / Súp')).toBeInTheDocument();
    expect(screen.getByText('Chiên')).toBeInTheDocument();
    expect(screen.getByText('Luộc')).toBeInTheDocument();
    expect(screen.getByText('Dưới 30 phút')).toBeInTheDocument();
    expect(screen.getByText('Dễ')).toBeInTheDocument();

  });

  it('offers the calorie bands of 090 as a single choice, marked as an AI estimate (US6-1, FR-016)', async () => {
    const handleChange = vi.fn();
    const { rerender } = render(<FilterPanel options={mockSearchOptions} selected={{}} onChange={handleChange} />);

    await openGroup(/^Calo mỗi phần · AI ước tính/);
    for (const label of ['Dưới 300 kcal', '300–500 kcal', '500–800 kcal', 'Trên 800 kcal']) {
      expect(screen.getByRole('button', { name: label })).toBeInTheDocument();
    }

    await userEvent.click(screen.getByRole('button', { name: '300–500 kcal' }));
    expect(handleChange).toHaveBeenCalledWith(expect.objectContaining({ calories: 'FROM_300_TO_500' }));

    rerender(
      <FilterPanel options={mockSearchOptions} selected={{ calories: 'FROM_300_TO_500' }} onChange={handleChange} />,
    );
    expect(screen.getByRole('button', { name: '300–500 kcal' })).toHaveAttribute('aria-pressed', 'true');
    await userEvent.click(screen.getByRole('button', { name: '300–500 kcal' }));
    expect(handleChange).toHaveBeenLastCalledWith({});
  });

  it('handles the diet as a single choice toggle', async () => {
    const handleChange = vi.fn();
    const diet = mockSearchOptions.diets![0];
    const { rerender } = render(<FilterPanel options={mockSearchOptions} selected={{}} onChange={handleChange} />);
    const chip = () => screen.getByRole('button', { name: 'Món chay' });
    await openGroup(/^Chế độ ăn/);

    await userEvent.click(chip());
    expect(handleChange).toHaveBeenCalledWith(expect.objectContaining({ diet }));

    rerender(<FilterPanel options={mockSearchOptions} selected={{ diet }} onChange={handleChange} />);
    await userEvent.click(chip());
    expect(handleChange).toHaveBeenLastCalledWith({});
  });

  it('handles cuisine as multi-choice', async () => {
    const handleChange = vi.fn();
    const { rerender } = render(
      <FilterPanel
        options={mockSearchOptions}
        selected={{ cuisine: ['viet-nam'] }}
        onChange={handleChange}
      />,
    );

    // Add Nhật Bản
    await userEvent.click(screen.getByRole('button', { name: 'Nhật Bản' }));
    expect(handleChange).toHaveBeenCalledWith(
      expect.objectContaining({ cuisine: ['viet-nam', 'nhat-ban'] }),
    );

    // Toggle off Việt Nam
    rerender(
      <FilterPanel
        options={mockSearchOptions}
        selected={{ cuisine: ['viet-nam', 'nhat-ban'] }}
        onChange={handleChange}
      />,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Việt Nam' }));
    expect(handleChange).toHaveBeenCalledWith(
      expect.objectContaining({ cuisine: ['nhat-ban'] }),
    );
  });

  it('resets filters when "Đặt lại" is clicked', async () => {
    const handleChange = vi.fn();
    render(
      <FilterPanel
        options={mockSearchOptions}
        selected={{ time: 'LE30', cuisine: ['viet-nam'], difficulty: ['EASY'] }}
        onChange={handleChange}
      />,
    );

    await userEvent.click(screen.getByRole('button', { name: 'Đặt lại' }));
    expect(handleChange).toHaveBeenCalledWith({});
  });

  it('keeps long groups closed and names what is chosen in them', async () => {
    render(<FilterPanel options={mockSearchOptions} selected={{ cuisine: ['viet-nam'] }} onChange={vi.fn()} />);

    expect(screen.queryByRole('button', { name: 'Chiên' })).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Ẩm thực', expanded: true }));
    expect(screen.queryByRole('button', { name: 'Nhật Bản' })).not.toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Ẩm thực Việt Nam', expanded: false })).toBeInTheDocument();
  });

  it('offers "Đặt lại" only when something is chosen', () => {
    render(<FilterPanel options={mockSearchOptions} selected={{ q: 'ga' }} onChange={vi.fn()} />);

    expect(screen.queryByRole('button', { name: 'Đặt lại' })).not.toBeInTheDocument();
  });

  it('ensures chips have at least 44px touch targets for accessibility (NFR-002)', () => {
    render(
      <FilterPanel
        options={mockSearchOptions}
        selected={{}}
        onChange={vi.fn()}
      />,
    );

    const chip = screen.getByRole('button', { name: 'Dễ' });
    expect(chip).toHaveStyle({ minHeight: '44px' });
  });

  it('shows six choices of a long group and the rest behind "Xem thêm"', async () => {
    const categories = Array.from({ length: 10 }, (_, i) => ({ slug: `c${i}`, name: `Loại ${i}` }));
    render(
      <FilterPanel options={{ ...mockSearchOptions, categories }} selected={{ category: ['c8'] }} onChange={vi.fn()} />,
    );

    expect(screen.getByRole('button', { name: 'Loại 5' })).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Loại 6' })).not.toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Loại 8' })).toBeInTheDocument(); // a chosen one stays visible

    await userEvent.click(screen.getByRole('button', { name: 'Xem thêm 3' }));

    expect(screen.getByRole('button', { name: 'Loại 9' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Thu gọn' })).toBeInTheDocument();
  });
});
