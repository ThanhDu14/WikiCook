import {
  useCallback,
  useEffect,
  useRef,
  useState,
  useSyncExternalStore,
  type FocusEvent,
  type PointerEvent,
  type RefObject,
} from 'react';

/** Where the cards travel to: `right` = new dishes come in at the left edge. */
export type StripDirection = 'left' | 'right';

/** Slow enough to read a title: a card takes about seven seconds to go by. */
const PIXELS_PER_SECOND = 40;
/** After the user scrolls by hand, the strip waits this long before moving again. */
const HAND_SCROLL_PAUSE_MS = 2000;
/** The longest frame counted, so the strip does not leap after the tab was in the background. */
const MAX_FRAME_MS = 100;

const REDUCED_MOTION = '(prefers-reduced-motion: reduce)';

function subscribeReducedMotion(onChange: () => void) {
  const query = window.matchMedia(REDUCED_MOTION);
  query.addEventListener('change', onChange);
  return () => query.removeEventListener('change', onChange);
}

const reducedMotionSnapshot = () => window.matchMedia(REDUCED_MOTION).matches;

/** Width of a card with its gap: how far the strip goes before it hands a card over to the other end. */
function stepOf(strip: HTMLElement) {
  const card = strip.firstElementChild;
  return card ? card.getBoundingClientRect().width + (parseFloat(getComputedStyle(strip).columnGap) || 0) : 0;
}

/** Lays the cards out from `first` on, round the end. Flex `order` keeps the DOM, so focus and reading order stay. */
function layOutFrom(strip: HTMLElement, first: number) {
  const cards = Array.from(strip.children) as HTMLElement[];
  cards.forEach((card, index) => {
    card.style.order = String((index - first + cards.length) % cards.length);
  });
}

/**
 * Scrolls a horizontal flex list by itself, without end: a card that has left at one side is laid out again at the
 * other, so nothing is duplicated and there is no jump. It holds while the mouse or the keyboard focus is on the list,
 * while the user scrolls it by hand, while it is off screen, and never starts with `prefers-reduced-motion`.
 */
export function useMovingStrip(
  ref: RefObject<HTMLElement>,
  { direction, paused }: { direction: StripDirection; paused: boolean },
) {
  const reducedMotion = useSyncExternalStore(subscribeReducedMotion, reducedMotionSnapshot, () => true);
  const [overflows, setOverflows] = useState(false);
  const [visible, setVisible] = useState(true);
  const [hovered, setHovered] = useState(false);
  const [focused, setFocused] = useState(false);

  /** The card laid out first. */
  const first = useRef(0);
  /** The scroll position this hook set last; any other one comes from the user. */
  const ownPosition = useRef(0);
  const touching = useRef(false);
  const heldUntil = useRef(0);

  useEffect(() => {
    const strip = ref.current;
    if (!strip) return;
    // A whole card must be out of sight to be moved to the other end; 1 px for rounded widths.
    const measure = () => {
      const step = stepOf(strip);
      setOverflows(step > 0 && strip.scrollWidth - strip.clientWidth >= step - 1);
    };
    measure();
    const resize = new ResizeObserver(measure);
    resize.observe(strip);
    const sight = new IntersectionObserver((entries) => setVisible(entries[entries.length - 1].isIntersecting));
    sight.observe(strip);
    return () => {
      resize.disconnect();
      sight.disconnect();
    };
  }, [ref]);

  const movable = overflows && !reducedMotion;

  // Back to the plain list when it stops being a moving strip (wider window, reduced motion switched on).
  useEffect(() => {
    const strip = ref.current;
    if (movable || !strip || first.current === 0) return;
    first.current = 0;
    layOutFrom(strip, 0);
    strip.scrollLeft = 0;
  }, [ref, movable]);

  const moving = movable && visible && !paused && !hovered && !focused;

  useEffect(() => {
    const strip = ref.current;
    if (!moving || !strip) return;
    const count = strip.childElementCount;
    // The browser rounds scrollLeft, so the exact position is kept here.
    let position = strip.scrollLeft;
    let last: number | null = null;
    let frame = requestAnimationFrame(function tick(now) {
      frame = requestAnimationFrame(tick);
      const elapsed = last === null ? 0 : Math.min(now - last, MAX_FRAME_MS);
      last = now;
      if (touching.current || now < heldUntil.current) {
        position = strip.scrollLeft;
        return;
      }
      const step = stepOf(strip);
      const distance = (PIXELS_PER_SECOND * elapsed) / 1000;
      if (direction === 'right') {
        position -= distance;
        if (position < 0) {
          first.current = (first.current - 1 + count) % count;
          layOutFrom(strip, first.current);
          position += step;
        }
      } else {
        position += distance;
        if (position >= step) {
          first.current = (first.current + 1) % count;
          layOutFrom(strip, first.current);
          position -= step;
        }
      }
      strip.scrollLeft = position;
      ownPosition.current = strip.scrollLeft;
    });
    return () => cancelAnimationFrame(frame);
  }, [ref, moving, direction]);

  const onScroll = useCallback(() => {
    const strip = ref.current;
    if (strip && Math.abs(strip.scrollLeft - ownPosition.current) > 1) {
      ownPosition.current = strip.scrollLeft;
      heldUntil.current = performance.now() + HAND_SCROLL_PAUSE_MS;
    }
  }, [ref]);

  const release = () => {
    touching.current = false;
    heldUntil.current = performance.now() + HAND_SCROLL_PAUSE_MS;
  };

  return {
    /** Whether there is a movement to pause at all. */
    movable,
    handlers: {
      onScroll,
      // A tap also "enters" on a touch screen, and nothing would leave again.
      onPointerEnter: (event: PointerEvent) => event.pointerType === 'mouse' && setHovered(true),
      onPointerLeave: () => setHovered(false),
      onTouchStart: () => {
        touching.current = true;
      },
      onTouchEnd: release,
      onTouchCancel: release,
      // `contains`: React also reports the focus of the dialogs a card opens elsewhere in the page.
      onFocus: (event: FocusEvent) =>
        setFocused(event.currentTarget.contains(event.target) && event.target.matches(':focus-visible')),
      onBlur: () => setFocused(false),
    },
  };
}
