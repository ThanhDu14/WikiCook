import { Banner } from '@/shared/ui/Banner';
import { renderNutritionAdminPage } from '../lib/adminSlotRegistry';
import { strings } from '../strings.vi';

/**
 * Extension point rendered at {@code /admin/nutrition}. Renders the component registered by
 * Spec {@code 090-nutrition-analysis} via {@link renderNutritionAdminPage}, or a neutral placeholder when detached.
 */
export function AdminNutritionSlotPage() {
  const slotContent = renderNutritionAdminPage();
  if (slotContent) {
    return <>{slotContent}</>;
  }
  return (
    <section className="sx-stack">
      <h1>{strings.nutritionSlot.title}</h1>
      <Banner tone="info" title={strings.nutritionSlot.title}>
        <p className="wk-small wk-muted">{strings.nutritionSlot.description}</p>
      </Banner>
    </section>
  );
}
