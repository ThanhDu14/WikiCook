import { useEffect, useRef, useState } from 'react';
import { Icon } from '@/shared/ui/Icon';
import { strings } from '../strings.vi';
import type { SearchOptions, SearchState } from '../types';
import { FilterPanel } from './FilterPanel';

export interface FilterSheetProps {
  isOpen: boolean;
  onClose: () => void;
  options: SearchOptions;
  currentFilters: SearchState;
  onApply: (applied: SearchState) => void;
  totalResults?: number;
}

export function FilterSheet({
  isOpen,
  onClose,
  options,
  currentFilters,
  onApply,
  totalResults = 0,
}: FilterSheetProps) {
  const [draftFilters, setDraftFilters] = useState<SearchState>(currentFilters);
  const [prevOpen, setPrevOpen] = useState(isOpen);
  const sheetRef = useRef<HTMLDivElement>(null);

  // Sync draft filters when sheet opens
  if (isOpen && !prevOpen) {
    setPrevOpen(true);
    setDraftFilters(currentFilters);
  } else if (!isOpen && prevOpen) {
    setPrevOpen(false);
  }

  // Focus sheet dialog when opened and return focus to trigger when closed (19 Jakob's law)
  useEffect(() => {
    if (!isOpen) return;
    const previous = document.activeElement as HTMLElement | null;
    sheetRef.current?.focus();

    const focusableSelector =
      'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
        return;
      }
      if (e.key !== 'Tab' || !sheetRef.current) return;
      const focusable = Array.from(sheetRef.current.querySelectorAll<HTMLElement>(focusableSelector));
      if (focusable.length === 0) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      const active = document.activeElement;
      if (e.shiftKey && (active === first || active === sheetRef.current)) {
        e.preventDefault();
        last.focus();
      } else if (!e.shiftKey && active === last) {
        e.preventDefault();
        first.focus();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = '';
      window.removeEventListener('keydown', handleKeyDown);
      previous?.focus?.();
    };
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  const handleApply = () => {
    onApply(draftFilters);
    onClose();
  };

  return (
    <div className="wk-scrim wk-scrim--sheet wx-filter-scrim">
      <button
        type="button"
        className="wx-filter-scrim__close"
        data-testid="filter-sheet-backdrop"
        tabIndex={-1}
        aria-hidden="true"
        onClick={onClose}
      />
      <div ref={sheetRef} tabIndex={-1} className="wk-sheet wx-filter-sheet" role="dialog" aria-modal="true" aria-label={strings.filters.title}>
        <div className="sx-between">
          <h2 className="wk-h3">{strings.filters.title}</h2>
          <button type="button" className="wk-icon-btn wk-icon-btn--plain" aria-label={strings.filters.close} onClick={onClose}>
            <Icon name="close" />
          </button>
        </div>

        <div className="wx-filter-sheet__body">
          <FilterPanel options={options} selected={draftFilters} onChange={setDraftFilters} variant="sheet" />
        </div>

        <div className="sx-row wx-filter-sheet__foot">
          <button className="wk-btn wk-btn--secondary" type="button" onClick={() => setDraftFilters({})}>
            {strings.filters.reset}
          </button>
          <button className="wk-btn wk-btn--primary sx-grow" type="button" onClick={handleApply}>
            {strings.filters.applyButton(totalResults)}
          </button>
        </div>
      </div>
    </div>
  );
}
