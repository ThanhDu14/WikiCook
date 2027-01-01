import { useEffect, useRef, useState, type ReactNode } from 'react';
import { detailText } from '../strings.vi';

/** Distance from the top of the screen, just below the bar, at which a section counts as being read. */
const READING_LINE = 140;
/** The big action of the hero has left the screen when the bar is this near the top. */
const ACTION_LINE = 120;
/** What ends a jump: the page has arrived, or the reader scrolls on. */
const JUMP_ENDS = ['scrollend', 'wheel', 'touchmove', 'keydown'];

/** The bar that stays at the top: jumps to the sections, marks the one being read, and brings the main action (`children`) along. */
export function SectionNav({ sections, children }: { sections: { id: string; label: string }[]; children?: ReactNode }) {
  const [current, setCurrent] = useState(sections[0].id);
  const [scrolledPast, setScrolledPast] = useState(false);
  const bar = useRef<HTMLDivElement>(null);
  // On a wide screen two sections start at the same height, so the chosen one is kept until the reader scrolls on.
  const jumping = useRef(false);
  const ids = sections.map(({ id }) => id).join(' ');

  useEffect(() => {
    const read = () => {
      setScrolledPast(bar.current!.getBoundingClientRect().top < ACTION_LINE);
      if (jumping.current) return;
      const all = ids.split(' ');
      const atEnd = window.scrollY > 0 && window.innerHeight + window.scrollY >= document.documentElement.scrollHeight - 2;
      const reached = atEnd ? all : all.filter((id) => (document.getElementById(id)?.getBoundingClientRect().top ?? Infinity) < READING_LINE);
      setCurrent(reached[reached.length - 1] ?? all[0]);
    };
    const endJump = () => {
      jumping.current = false;
    };
    read();
    window.addEventListener('scroll', read, { passive: true });
    JUMP_ENDS.forEach((type) => window.addEventListener(type, endJump, { passive: true }));
    return () => {
      window.removeEventListener('scroll', read);
      JUMP_ENDS.forEach((type) => window.removeEventListener(type, endJump));
    };
  }, [ids]);

  function jump(id: string) {
    const target = document.getElementById(id);
    if (!target) return;
    jumping.current = true;
    setCurrent(id);
    target.tabIndex = -1;
    target.focus({ preventScroll: true });
    target.scrollIntoView();
  }

  return (
    <div ref={bar} className="wx-sections wx-print-hide">
      <nav aria-label={detailText.sections}>
        {sections.map(({ id, label }) => (
          <a
            key={id}
            href={`#${id}`}
            aria-current={id === current ? 'location' : undefined}
            // a hash in the address would put each jump in the history, between the reader and the previous page
            onClick={(event) => {
              event.preventDefault();
              jump(id);
            }}
          >
            {label}
          </a>
        ))}
      </nav>
      {children && <div className={`wx-sections__action${scrolledPast ? ' is-shown' : ''}`}>{children}</div>}
    </div>
  );
}
