import { render, screen } from '@testing-library/react';
import { CalorieValue } from '../components/CalorieValue';
import { vi as text } from '../strings.vi';

describe('CalorieValue (T057)', () => {
  it('shows the calories with the full AI disclaimer (FR-016)', () => {
    render(<CalorieValue kcal={520} />);

    expect(screen.getByText('520 kcal')).toBeInTheDocument();
    expect(screen.getByText(text.disclaimer)).toBeInTheDocument();
  });

  it('keeps a short disclaimer in the compact form', () => {
    render(<CalorieValue kcal={520} compact />);

    expect(screen.getByText('520 kcal')).toBeInTheDocument();
    expect(screen.getByText(text.disclaimerShort)).toBeInTheDocument();
  });

  it('renders nothing without a figure', () => {
    const { container } = render(<CalorieValue kcal={null} />);

    expect(container).toBeEmptyDOMElement();
  });
});
