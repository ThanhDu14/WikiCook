export interface PaginationProps {
  currentPage: number;
  totalPages: number;
  onPageChange: (page: number) => void;
  className?: string;
}

/** Pages on each side of the current one, next to the first and the last: none on a phone, to stay on one line. */
const siblingsHere = () => (window.matchMedia('(max-width: 600px)').matches ? 0 : 2);

/** `1 … 5 6 [7] 8 9 … 292`: a short run around the current page instead of a button for every page. */
function pageItems(current: number, total: number, siblings: number): Array<number | 'gap'> {
  const first = Math.max(2, current - siblings);
  const last = Math.min(total - 1, current + siblings);
  const items: Array<number | 'gap'> = [1];
  if (first > 2) items.push(first === 3 ? 2 : 'gap');
  for (let p = first; p <= last; p += 1) items.push(p);
  if (last < total - 1) items.push(last === total - 2 ? total - 1 : 'gap');
  if (total > 1) items.push(total);
  return items;
}

/** Search results pagination (W-SR02): `.wk-pagination` of the design system, touch targets of 44 px (NFR-002). */
export function Pagination({ currentPage, totalPages, onPageChange, className = '' }: PaginationProps) {
  if (totalPages <= 1) {
    return null;
  }

  const go = (page: number) => {
    if (page === currentPage || page < 1 || page > totalPages) return;
    onPageChange(page);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const target = { minHeight: '44px', minWidth: '44px' };

  return (
    <nav className={`wk-pagination wx-pagination ${className}`} aria-label="Phân trang">
      <button
        type="button"
        aria-label="Trang trước"
        disabled={currentPage <= 1}
        onClick={() => go(currentPage - 1)}
        style={target}
      >
        ‹
      </button>
      {pageItems(currentPage, totalPages, siblingsHere()).map((item, index) =>
        item === 'gap' ? (
          <span key={`gap-${index}`} className="wx-pagination__gap" aria-hidden="true">
            …
          </span>
        ) : (
          <button
            key={item}
            type="button"
            aria-current={item === currentPage ? 'page' : undefined}
            onClick={() => go(item)}
            style={target}
          >
            {item}
          </button>
        ),
      )}
      <button
        type="button"
        aria-label="Trang sau"
        disabled={currentPage >= totalPages}
        onClick={() => go(currentPage + 1)}
        style={target}
      >
        ›
      </button>
    </nav>
  );
}
