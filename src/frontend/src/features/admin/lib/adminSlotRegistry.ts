import { createElement, type ComponentType, type ReactNode } from 'react';

let registeredNutritionAdminPage: ComponentType | null = null;

/**
 * Extension point allowing Spec {@code 090-nutrition-analysis} to mount its admin page
 * under {@code /admin/nutrition} without introducing a reverse import from {@code features/admin}.
 */
export function registerNutritionAdminPage(component: ComponentType | null): void {
  registeredNutritionAdminPage = component;
}

export function getNutritionAdminPage(): ComponentType | null {
  return registeredNutritionAdminPage;
}

export function renderNutritionAdminPage(): ReactNode {
  return registeredNutritionAdminPage ? createElement(registeredNutritionAdminPage) : null;
}
