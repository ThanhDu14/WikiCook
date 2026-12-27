import { act, fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import type { RecipeCard as RecipeCardType } from '../types';
import { RecipeRow } from './RecipeRow';

const CARD = 280;
const GAP = 20;
const STEP = CARD + GAP;
const VIEW = 4 * CARD + 3 * GAP;

function recipes(count: number): RecipeCardType[] {
  return Array.from({ length: count }, (_, i) => ({
    id: i + 1,
    title: `Món ${i + 1}`,
    coverImageUrl: `https://cdn.example.com/${i + 1}.jpg`,
    totalTimeMinutes: 30,
    difficulty: 'EASY',
    ratingAvg: null,
    reviewCount: 0,
    cuisine: 'Việt Nam',
    conflicts: [],
  }));
}

/** The test DOM has no layout: four cards of 280 px fit in the strip. */
function fakeLayout() {
  vi.spyOn(HTMLElement.prototype, 'clientWidth', 'get').mockReturnValue(VIEW);
  vi.spyOn(HTMLElement.prototype, 'scrollWidth', 'get').mockImplementation(function (this: Element) {
    return Math.max(VIEW, this.childElementCount * STEP - GAP);
  });
  vi.spyOn(Element.prototype, 'getBoundingClientRect').mockReturnValue({ width: CARD } as DOMRect);
  const style = window.getComputedStyle.bind(window);
  vi.spyOn(window, 'getComputedStyle').mockImplementation(
    (el) =>
      new Proxy(style(el), {
        get(target, key) {
          if (key === 'columnGap') return `${GAP}px`;
          const value: unknown = Reflect.get(target, key, target);
          return typeof value === 'function' ? (value.bind(target) as unknown) : value;
        },
      }),
  );
}

function reduceMotion(reduce: boolean) {
  vi.spyOn(window, 'matchMedia').mockImplementation(
    (query: string) =>
      ({
        matches: reduce && query.includes('prefers-reduced-motion'),
        media: query,
        addEventListener: () => undefined,
        removeEventListener: () => undefined,
      }) as unknown as MediaQueryList,
  );
}

async function renderRow(count: number, direction: 'left' | 'right' = 'right') {
  const items = recipes(count);
  const load = () => Promise.resolve({ items });
  render(
    <MemoryRouter>
      <RecipeRow id="row" title="Mới đăng" viewAllTo="/search?sort=NEWEST" load={load} errorText="Lỗi" direction={direction} />
    </MemoryRouter>,
  );
  await act(async () => {
    await vi.advanceTimersByTimeAsync(0);
  });
  return screen.getByRole('list');
}

const run = (ms: number) => act(() => void vi.advanceTimersByTime(ms));

/** Titles as laid out: flex `order`, not the DOM. */
function shown(list: HTMLElement) {
  return (Array.from(list.children) as HTMLElement[])
    .sort((a, b) => Number(a.style.order) - Number(b.style.order))
    .map((li) => li.querySelector('h3')!.textContent);
}

/** Where a card is in the strip's window; growing means it travels to the right. */
const left = (list: HTMLElement, title: string) => shown(list).indexOf(title) * STEP - list.scrollLeft;

const pauseButton = () => screen.queryByRole('button', { name: 'Tạm dừng dãy món Mới đăng' });

describe('RecipeRow: the strip that moves by itself', () => {
  beforeEach(() => {
    vi.useFakeTimers({
      toFake: ['requestAnimationFrame', 'cancelAnimationFrame', 'performance', 'setTimeout', 'clearTimeout', 'Date'],
    });
    fakeLayout();
    reduceMotion(false);
  });

  afterEach(() => {
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it('shows at most 12 dishes, each once, with lazy images', async () => {
    const list = await renderRow(21);

    expect(screen.getAllByRole('listitem')).toHaveLength(12);
    expect(new Set(shown(list)).size).toBe(12);
    list.querySelectorAll('img').forEach((img) => expect(img).toHaveAttribute('loading', 'lazy'));
    expect(screen.getByRole('link', { name: 'Xem tất cả' })).toHaveAttribute('href', '/search?sort=NEWEST');
  });

  it('moves the cards to the right with direction="right", with the last dish entering at the left edge without a jump', async () => {
    const list = await renderRow(12);
    const before = left(list, 'Món 1');

    run(1000);
    const after = left(list, 'Món 1');
    expect(after).toBeGreaterThan(before + 20);
    expect(after).toBeLessThan(before + 80);
    expect(shown(list)[0]).toBe('Món 12');

    // through several hand-overs, a card never moves by more than a few pixels per step
    let previous = after;
    for (let i = 0; i < 150; i += 1) {
      run(100);
      const now = left(list, 'Món 1');
      expect(now - previous).toBeGreaterThanOrEqual(0);
      expect(now - previous).toBeLessThan(10);
      previous = now;
    }
    expect(shown(list)[0]).toBe('Món 10');
  });

  it('moves the other way with direction="left"', async () => {
    const list = await renderRow(12, 'left');
    const before = left(list, 'Món 3');
    run(1000);
    expect(left(list, 'Món 3')).toBeLessThan(before - 20);
  });

  it('stops while a mouse is over it, and goes on after', async () => {
    const list = await renderRow(12);
    run(500);
    fireEvent.pointerEnter(list, { pointerType: 'mouse' });
    const held = left(list, 'Món 1');
    run(3000);
    expect(left(list, 'Món 1')).toBe(held);

    fireEvent.pointerLeave(list, { pointerType: 'mouse' });
    run(1000);
    expect(left(list, 'Món 1')).toBeGreaterThan(held);
  });

  it('stops while the keyboard focus is in it', async () => {
    const list = await renderRow(12);
    const link = screen.getByRole('link', { name: 'Món 2' });
    const matches = link.matches.bind(link);
    link.matches = (selector: string) => selector === ':focus-visible' || matches(selector);
    act(() => link.focus());
    const held = left(list, 'Món 1');
    run(3000);
    expect(left(list, 'Món 1')).toBe(held);

    act(() => link.blur());
    run(1000);
    expect(left(list, 'Món 1')).toBeGreaterThan(held);
  });

  it('has a pause button that turns into a play button', async () => {
    const list = await renderRow(12);
    fireEvent.click(pauseButton()!);
    const held = left(list, 'Món 1');
    run(3000);
    expect(left(list, 'Món 1')).toBe(held);

    fireEvent.click(screen.getByRole('button', { name: 'Chạy tiếp dãy món Mới đăng' }));
    run(1000);
    expect(left(list, 'Món 1')).toBeGreaterThan(held);
    expect(pauseButton()).toBeInTheDocument();
  });

  it('waits after the user scrolls by hand, then goes on from there', async () => {
    const list = await renderRow(12);
    run(500);
    list.scrollLeft = 700;
    fireEvent.scroll(list);
    const held = left(list, 'Món 1');
    run(1500);
    expect(left(list, 'Món 1')).toBe(held);
    run(1500);
    expect(left(list, 'Món 1')).toBeGreaterThan(held);
    expect(left(list, 'Món 1')).toBeLessThan(held + 100);
  });

  it('does not move and has no pause button when the dishes fit in the row', async () => {
    const list = await renderRow(4);
    run(3000);
    expect(list.scrollLeft).toBe(0);
    expect(shown(list)).toEqual(['Món 1', 'Món 2', 'Món 3', 'Món 4']);
    expect(pauseButton()).not.toBeInTheDocument();
  });

  it('does not move with prefers-reduced-motion, and keeps every dish reachable', async () => {
    reduceMotion(true);
    const list = await renderRow(12);
    run(3000);
    expect(list.scrollLeft).toBe(0);
    expect(shown(list)[0]).toBe('Món 1');
    expect(screen.getAllByRole('listitem')).toHaveLength(12);
    expect(pauseButton()).not.toBeInTheDocument();
  });
});
