import React from 'react';
import { Icon } from '@/shared/ui/Icon';
import type { InstructionStep, IngredientSnapshot, IngredientRowId } from '../domain/sessionModel';
import { COOKING_VI } from '../i18n/vi';
import { CookDialog } from './CookDialog';
import { IngredientChecks } from './IngredientChecks';

export interface IngredientDrawerProps {
  isOpen: boolean;
  onClose: () => void;
  step: InstructionStep;
  allIngredients: IngredientSnapshot[];
  checkedRowIds: IngredientRowId[];
  onToggleIngredient: (rowId: IngredientRowId) => void;
}

export function IngredientDrawer({
  isOpen,
  onClose,
  step,
  allIngredients,
  checkedRowIds,
  onToggleIngredient,
}: IngredientDrawerProps): React.ReactElement | null {
  if (!isOpen) return null;

  const hasStepMapping = step.ingredientRowIds && step.ingredientRowIds.length > 0;
  const displayedIngredients = hasStepMapping
    ? allIngredients.filter((ing) => step.ingredientRowIds?.includes(ing.rowId))
    : allIngredients;

  const drawerTitle = hasStepMapping ? COOKING_VI.stepIngredients : COOKING_VI.allIngredients;

  return (
    <CookDialog title={drawerTitle} onClose={onClose} sheet>
      <button
        type="button"
        onClick={onClose}
        aria-label="Đóng danh sách nguyên liệu"
        className="wk-icon-btn ck-dialog__close"
      >
        <Icon name="close" size={24} />
      </button>
      {displayedIngredients.length === 0 ? (
        <p>{COOKING_VI.noStepIngredients}</p>
      ) : (
        <IngredientChecks ingredients={displayedIngredients} checkedRowIds={checkedRowIds} onToggle={onToggleIngredient} />
      )}
    </CookDialog>
  );
}
