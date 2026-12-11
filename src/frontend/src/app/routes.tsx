import { Navigate, type RouteObject } from 'react-router-dom';
import { AccessDeniedPage } from '@/features/auth/pages/AccessDeniedPage';
import { AuthCallbackPage } from '@/features/auth/pages/AuthCallbackPage';
import { AccountStatusPage } from '@/features/auth/pages/AccountStatusPage';
import { CheckEmailPage } from '@/features/auth/pages/CheckEmailPage';
import { ForgotPasswordPage } from '@/features/auth/pages/ForgotPasswordPage';
import { LoginPage } from '@/features/auth/pages/LoginPage';
import { RegisterPage } from '@/features/auth/pages/RegisterPage';
import { ResetPasswordPage } from '@/features/auth/pages/ResetPasswordPage';
import { ReauthConfirmPage } from '@/features/auth/pages/ReauthConfirmPage';
import { VerifyEmailPage } from '@/features/auth/pages/VerifyEmailPage';
import { RedirectIfAuthenticated, RequireAuth, RequireRole } from '@/features/auth/guards';
import { AdminLayout } from '@/features/admin/components/AdminLayout';
import { AdminAuditLogsPage } from '@/features/admin/pages/AdminAuditLogsPage';
import { AdminDashboardPage } from '@/features/admin/pages/AdminDashboardPage';
import { AdminFeaturedPage } from '@/features/admin/pages/AdminFeaturedPage';
import { registerNutritionAdminPage } from '@/features/admin/lib/adminSlotRegistry';
import { AdminNutritionSlotPage } from '@/features/admin/pages/AdminNutritionSlotPage';
import { AdminTaxonomyPage } from '@/features/admin/pages/AdminTaxonomyPage';
import { AdminUsersPage } from '@/features/admin/pages/AdminUsersPage';
import { IngredientProposalsPage } from '@/features/admin/pages/IngredientProposalsPage';
import { ModerationDetailPage } from '@/features/admin/pages/ModerationDetailPage';
import { ModerationQueuePage } from '@/features/admin/pages/ModerationQueuePage';
import { ReportDetailPage } from '@/features/admin/pages/ReportDetailPage';
import { ReportsQueuePage } from '@/features/admin/pages/ReportsQueuePage';
import { MealPlannerPage } from '@/features/meal-planner/pages/MealPlannerPage';
import { NutritionPreviewPage } from '@/features/nutrition/pages/NutritionPreviewPage';
import { HomePage } from '@/features/search/pages/HomePage';
import { SearchResultsPage } from '@/features/search/pages/SearchResultsPage';
import { ShoppingHistoryPage } from '@/features/shopping-list/ShoppingHistoryPage';
import { ShoppingListImportRedirect } from '@/features/shopping-list/ShoppingListImportRedirect';
import { ShoppingListPage } from '@/features/shopping-list/ShoppingListPage';
import { CookingPage } from '@/features/cooking-mode/pages/CookingPage';
import { DietaryProfilePage } from '@/features/profile/pages/DietaryProfilePage';
import { AccountClosurePage } from '@/features/profile/pages/AccountClosurePage';
import { DeleteAccountPage } from '@/features/profile/pages/DeleteAccountPage';
import { EditProfilePage } from '@/features/profile/pages/EditProfilePage';
import { GoodbyePage } from '@/features/profile/pages/GoodbyePage';
import { MyAccountPage } from '@/features/profile/pages/MyAccountPage';
import { RecipeDetailPage } from '@/features/recipe-detail/pages/RecipeDetailPage';
import { CollectionDetailPage } from '@/features/collections/pages/CollectionDetailPage';
import { CollectionsPage } from '@/features/collections/pages/CollectionsPage';
import { RecipeWizardPage } from '@/features/recipe-editor/RecipeWizardPage';
import { MyRecipesPage } from '@/features/recipe-editor/MyRecipesPage';
import { SecurityPage } from '@/features/profile/pages/SecurityPage';
import { PublicProfilePage } from '@/features/profile/pages/PublicProfilePage';
import { NutritionAdminPage } from '@/features/nutrition/admin/NutritionAdminPage';
import { AppLayout } from './AppLayout';
import { NotFoundPage } from './NotFoundPage';

// Opt in to v7 behaviour now so the later upgrade is a no-op.

// Spec 090 fills the /admin/nutrition slot that spec 100 left in the admin area.
registerNutritionAdminPage(NutritionAdminPage);

export const routerFuture = {
  v7_relativeSplatPath: true,
  v7_fetcherPersist: true,
  v7_normalizeFormMethod: true,
  v7_partialHydration: true,
  v7_skipActionErrorRevalidation: true,
} as const;

// One route per feature; each feature owns its page under src/features/<feature>/.
export const routes: RouteObject[] = [
  {
    path: 'cooking/:recipeId',
    element: <CookingPage />,
  },
  // Admin Dashboard & Content Moderation (spec 100): RequireRole defense-in-depth at both /admin and Admin-only sections.
  {
    path: 'admin',
    element: <RequireRole minRole="MODERATOR" />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { index: true, element: <AdminDashboardPage /> },
          { path: 'moderation', element: <ModerationQueuePage /> },
          { path: 'moderation/:id', element: <ModerationDetailPage /> },
          { path: 'reports', element: <ReportsQueuePage /> },
          { path: 'reports/:id', element: <ReportDetailPage /> },
          { path: 'ingredient-proposals', element: <IngredientProposalsPage /> },
          { path: 'users', element: <AdminUsersPage /> },
          {
            element: <RequireRole minRole="ADMINISTRATOR" />,
            children: [
              { path: 'taxonomy', element: <AdminTaxonomyPage /> },
              { path: 'featured', element: <AdminFeaturedPage /> },
              { path: 'nutrition', element: <AdminNutritionSlotPage /> },
              { path: 'audit-logs', element: <AdminAuditLogsPage /> },
              { path: 'audit', element: <Navigate to="/admin/audit-logs" replace /> },
            ],
          },
        ],
      },
    ],
  },
  // Sign-in screens (spec 010): outside the app shell, with their own two-column layout. A signed-in user is sent on.
  {
    element: <RedirectIfAuthenticated />,
    children: [
      { path: 'login', element: <LoginPage /> },
      { path: 'register', element: <RegisterPage /> },
    ],
  },
  { path: 'forgot-password', element: <ForgotPasswordPage /> },
  { path: 'reset-password', element: <ResetPasswordPage /> },
  { path: 'auth/callback', element: <AuthCallbackPage /> },
  { path: 'check-email', element: <CheckEmailPage /> },
  { path: 'verify-email', element: <VerifyEmailPage /> },
  // 010 FR-022b: the link of the e-mail re-authentication of a Google-only account; public, it may be opened in another browser.
  { path: 'reauth/confirm', element: <ReauthConfirmPage /> },
  { path: 'account-status', element: <AccountStatusPage /> },
  // 011 US4: a banned user closes the account with the closure token of the link (no session), and everyone lands on /goodbye.
  { path: 'account-closure', element: <AccountClosurePage /> },
  { path: 'goodbye', element: <GoodbyePage /> },
  {
    element: <AppLayout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: 'search', element: <SearchResultsPage /> },
      { path: 'access-denied', element: <AccessDeniedPage /> },
      // Recipe detail (060), which mounts the reviews & Cooksnap (070), add-to-plan and shopping blocks.
      { path: 'recipes/:id', element: <RecipeDetailPage /> },
      // The public page of a person (011 FR-005): a guest may open it, so it is outside the member routes.
      { path: 'profiles/:id', element: <PublicProfilePage /> },
      // Member pages: a guest is sent to /login?redirect=; an expired session keeps the page (SessionExpiredDialog).
      {
        element: <RequireAuth />,
        children: [
          { path: 'meal-planner', element: <MealPlannerPage /> },
          // Saved recipes and collections (080): "Đã lưu" is /saved/:id like any collection.
          { path: 'saved', element: <CollectionsPage /> },
          { path: 'saved/:id', element: <CollectionDetailPage /> },
          { path: 'profile', element: <MyAccountPage /> },
          { path: 'profile/edit', element: <EditProfilePage /> },
          { path: 'profile/dietary', element: <DietaryProfilePage /> },
          { path: 'me/recipes', element: <MyRecipesPage /> },
          { path: 'recipes/new', element: <RecipeWizardPage /> },
          { path: 'recipes/:id/edit', element: <RecipeWizardPage /> },
          { path: 'profile/security', element: <SecurityPage /> },
          { path: 'profile/delete', element: <DeleteAccountPage /> },
        ],
      },
      // Offline-first pages (040): the list stays usable without a session, so no dialog covers it.
      {
        element: <RequireAuth />,
        handle: { offlineFirst: true },
        children: [
          { path: 'shopping-list', element: <ShoppingListPage /> },
          { path: 'shopping-list/history', element: <ShoppingHistoryPage /> },
        ],
      },
      // The import of a week (030 "Đi chợ", 031 "Lưu thực đơn"): the list opens its import dialog for ?weekStart=.
      { path: 'shopping-list/import', element: <ShoppingListImportRedirect /> },
      // 090 T043: preview of the nutrition and allergen blocks until the recipe page of 060 embeds them (T088).
      // Dev builds only: not routed in production.
      ...(import.meta.env.DEV ? [{ path: 'dev/nutrition/:recipeId', element: <NutritionPreviewPage /> }] : []),
      { path: '*', element: <NotFoundPage /> },
    ],
  },
];

