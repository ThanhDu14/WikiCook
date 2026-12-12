import { useParams } from 'react-router-dom';
import { AiDietLabels } from '../components/AiDietLabels';
import { AllergenArea } from '../components/AllergenArea';
import { NutritionBlock } from '../components/NutritionBlock';
import { vi } from '../strings.vi';

/**
 * Dev-only preview at `/dev/nutrition/:recipeId` (T043): the three blocks in the order of screen NU-02, until the
 * recipe detail page of 060 embeds them (T088). Not routed in a production build.
 */
export function NutritionPreviewPage() {
  const { recipeId } = useParams();
  const id = Number(recipeId);
  if (!Number.isInteger(id) || id < 1) {
    return <p className="wk-small">{vi.devPreviewInvalid}</p>;
  }
  return (
    <div style={{ display: 'grid', gap: 'var(--space-5)', maxWidth: 720, margin: '0 auto', padding: 'var(--space-5)' }}>
      <h1 className="wk-h2">{vi.devPreviewTitle(id)}</h1>
      <AllergenArea recipeId={id} />
      <NutritionBlock recipeId={id} />
      <AiDietLabels recipeId={id} />
    </div>
  );
}
