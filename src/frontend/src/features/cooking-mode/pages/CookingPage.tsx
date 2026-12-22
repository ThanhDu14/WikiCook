import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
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
        setError('Không thể tải công thức nấu ăn. Vui lòng thử lại.');
      }
    });

    return () => {
      isCancelled = true;
    };
  }, [recipeId]);

  if (isLoading) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center gap-4 p-6 text-center" aria-busy="true">
        <div className="wk-skel w-full max-w-md" style={{ height: 32 }} />
        <div className="wk-skel w-full max-w-xl" style={{ height: 140 }} />
        <p className="text-base font-semibold text-stone-500">
          Đang tải chế độ nấu...
        </p>
      </div>
    );
  }

  if (error || !snapshot) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center p-6 text-center">
        <p role="alert" className="text-lg font-bold text-red-600 mb-4">{error || 'Đã có lỗi xảy ra.'}</p>
        <button
          type="button"
          onClick={() => navigate(-1)}
          className="min-h-[44px] rounded-xl bg-stone-200 px-5 py-2.5 font-semibold text-stone-700 hover:bg-stone-300 active:scale-[0.97] transition"
        >
          Quay lại
        </button>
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
