import { useEffect, useState } from 'react';
import { reviewApi } from '../services/reviewApi';
import type { Review, ReviewListResponse } from '../types';
import { Modal } from './Modal';

interface Props {
  recipeId: number;
  title?: string;
  page: ReviewListResponse;
  onClose: () => void;
  onAccept: (review?: Review) => void;
}

export function CookingReviewPrompt({ recipeId, title, page, onClose, onAccept }: Props) {
  const [lookup, setLookup] = useState<'idle' | 'loading' | 'error'>('idle');
  const own = page.items.find(item => item.isOwner);
  const needsLookup = !own && page.totalPages > 1;

  // The API only exposes ownership on individual rows. Look beyond the initial
  // page only on explicit acceptance, stopping if the cook closes the prompt.
  useEffect(() => {
    if (lookup !== 'loading') return;
    let cancelled = false;
    async function findReview() {
      for (let index = 1; index < page.totalPages; index++) {
        const result = await reviewApi.list(recipeId, {
          page: index, size: page.pageSize, sort: 'NEWEST', rating: null, hasCooksnapOnly: false,
        });
        if (cancelled) return;
        const previous = result.items.find(item => item.isOwner);
        if (previous) return onAccept(previous);
        if (index + 1 >= result.totalPages) break;
      }
      onAccept();
    }
    void findReview().catch(() => { if (!cancelled) setLookup('error'); });
    return () => { cancelled = true; };
  }, [lookup, onAccept, page, recipeId]);

  return (
    <Modal label="Chia sẻ trải nghiệm" title={`Bạn vừa nấu xong ${title ?? 'món ăn'}! Hãy chia sẻ trải nghiệm của bạn.`} onClose={onClose}>
      {lookup === 'error' && <p role="alert">Không thể kiểm tra đánh giá cũ. Vui lòng thử lại.</p>}
      <div className="wk-dialog__actions">
        <button className="wk-btn wk-btn--ghost" type="button" onClick={onClose}>Để sau</button>
        <button
          className="wk-btn wk-btn--primary"
          type="button"
          disabled={lookup === 'loading'}
          onClick={() => needsLookup ? setLookup('loading') : onAccept(own)}
        >
          {lookup === 'loading' ? 'Đang kiểm tra…' : own ? 'Cập nhật đánh giá' : 'Viết đánh giá & Chụp Cooksnap'}
        </button>
      </div>
    </Modal>
  );
}
