import { act, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { SectionNav } from './SectionNav';

const SECTIONS = [
  { id: 'a', label: 'Nguyên liệu' },
  { id: 'b', label: 'Các bước' },
  { id: 'c', label: 'Đánh giá' },
];
/** Distance from the top of the screen of the bar and of each section; jsdom has no layout. */
let tops: Record<string, number>;
const scrolled = (next: Record<string, number>) => act(() => {
  tops = next;
  window.dispatchEvent(new Event('scroll'));
});
const current = () => screen.getAllByRole('link').filter((link) => link.hasAttribute('aria-current')).map((link) => link.textContent);

beforeEach(() => {
  tops = { bar: 600, a: 700, b: 700, c: 2000 };
  vi.spyOn(Element.prototype, 'getBoundingClientRect').mockImplementation(function (this: Element) {
    return { top: tops[this.id || 'bar'] } as DOMRect;
  });
  Element.prototype.scrollIntoView = vi.fn();
  render(
    <>
      <SectionNav sections={SECTIONS}><button type="button">Nấu</button></SectionNav>
      {SECTIONS.map(({ id, label }) => <h2 key={id} id={id}>{label}</h2>)}
    </>,
  );
});
afterEach(() => {
  vi.restoreAllMocks();
  delete (Element.prototype as Partial<Element>).scrollIntoView;
});

it('marks the section being read while the page scrolls', () => {
  expect(current()).toEqual(['Nguyên liệu']);
  scrolled({ bar: 0, a: -300, b: 100, c: 900 });
  expect(current()).toEqual(['Các bước']);
  scrolled({ bar: 0, a: -1500, b: -1000, c: 80 });
  expect(current()).toEqual(['Đánh giá']);
});

it('shows the action once the top of the page is scrolled away, and hides it again', () => {
  const action = screen.getByRole('button', { name: 'Nấu' }).parentElement!;
  expect(action).not.toHaveClass('is-shown');
  scrolled({ bar: 0, a: 80, b: 80, c: 900 });
  expect(action).toHaveClass('is-shown');
  scrolled({ bar: 600, a: 700, b: 700, c: 2000 });
  expect(action).not.toHaveClass('is-shown');
});

it('moves to the chosen section and keeps it marked beside a section at the same height', async () => {
  await userEvent.click(screen.getByRole('link', { name: 'Nguyên liệu' }));
  const heading = screen.getByRole('heading', { name: 'Nguyên liệu' });
  expect(heading.scrollIntoView).toHaveBeenCalled();
  expect(heading).toHaveFocus();
  scrolled({ bar: 0, a: 80, b: 80, c: 900 });
  expect(current()).toEqual(['Nguyên liệu']);

  // the reader scrolls on
  act(() => void window.dispatchEvent(new Event('wheel')));
  scrolled({ bar: 0, a: 20, b: 20, c: 840 });
  expect(current()).toEqual(['Các bước']);
});
