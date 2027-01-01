import { Link } from 'react-router-dom';
import { fullscreenAdapter, getAudioSynth } from '@/features/cooking-mode/adapters/browserCapabilities';
import { Icon } from '@/shared/ui/Icon';
import { detailText } from '../strings.vi';

/** 050 "Bắt đầu nấu". */
export function CookLink({ recipeId, className }: { recipeId: number; className: string }) {
  return (
    <Link
      className={`wk-btn wk-btn--primary ${className}`}
      to={`/cooking/${recipeId}`}
      onClick={(event) => {
        if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
        // Both requests need the original user gesture, before route loading.
        void getAudioSynth().unlock();
        if (!fullscreenAdapter.isFullscreen()) void fullscreenAdapter.request();
      }}
    >
      <Icon name="play" />
      {detailText.startCooking}
    </Link>
  );
}
