import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import { defaultRecipeReader, type RecipeReadResult } from '../adapters/recipeReader';
import { fullscreenAdapter } from '../adapters/browserCapabilities';
import { COOKING_VI } from '../i18n/vi';
import { CookingView } from '../components/CookingView';
import type { RecipeSnapshot } from '../domain/sessionModel';

export function CookingPage(): React.ReactElement {
  const { recipeId } = useParams<{ recipeId: string }>();
  const navigate = useNavigate();
  const [snapshot, setSnapshot] = useState<RecipeSnapshot | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [canRetry, setCanRetry] = useState(false);
  const [attempt, setAttempt] = useState(0);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  useEffect(() => {
    // The launch gesture targets the document, which survives SPA navigation.
    const path = window.location.pathname;
    return () => {
      if (window.location.pathname !== path && fullscreenAdapter.isFullscreen()) void fullscreenAdapter.exit();
    };
  }, []);

  useEffect(() => {
    let isCancelled = false;

    if (!recipeId) {
      // Keep route-load state synchronized when no recipe id is supplied.
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setError('Thiếu mã công thức.');
      setIsLoading(false);
      return;
    }

    setIsLoading(true);
    setError(null);
    setCanRetry(false);
    setSnapshot(null);
    defaultRecipeReader.loadPublished(recipeId).then((res: RecipeReadResult) => {
      if (isCancelled) return;
      setIsLoading(false);

      if (res.kind === 'READY') {
        setSnapshot(res.snapshot);
      } else if (res.kind === 'UNAVAILABLE') {
        setError('Công thức không tồn tại hoặc chưa xuất bản.');
      } else if (res.kind === 'INVALID_DATA') {
        setError(COOKING_VI.invalidRecipe);
      } else {
        setCanRetry(true);
        setError('Không thể tải công thức nấu ăn. Vui lòng thử lại.');
      }
    });

    return () => {
      isCancelled = true;
    };
  }, [recipeId, attempt]);

  if (isLoading) {
    return (
      <div className="ck" data-theme="cook-light" aria-busy="true">
        <p role="status" className="sr-only">
          {COOKING_VI.loading}
        </p>
        <div className="ck-main ck-loading" aria-hidden="true">
          <div className="wk-skel" />
          <div className="wk-skel" />
          <div className="wk-skel" />
        </div>
      </div>
    );
  }

  if (error || !snapshot) {
    return (
      <div className="ck" data-theme="cook-light">
        <div className="wk-state wk-state--error ck-error">
          <div className="wk-state__art">
            <Icon name="bowl" size={32} />
          </div>
          <p role="alert" className="wk-h3">
            {error || 'Đã có lỗi xảy ra.'}
          </p>
          <div className="wk-dialog__actions">
            <button type="button" onClick={() => navigate(-1)} className="wk-btn wk-btn--secondary">
              {COOKING_VI.back}
            </button>
            {canRetry && (
              <button type="button" onClick={() => setAttempt((n) => n + 1)} className="wk-btn wk-btn--primary">
                {COOKING_VI.retry}
              </button>
            )}
          </div>
        </div>
      </div>
    );
  }

  return (
    <CookingView
      key={snapshot.recipeId}
      initialSnapshot={snapshot}
      onClose={() => navigate(`/recipes/${snapshot.recipeId}`, { replace: true })}
      onHandoffToReview={(id) => navigate(`/recipes/${id}`, { replace: true, state: { cookedRecipeId: id } })}
    />
  );
}
