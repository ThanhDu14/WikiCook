import { lazy, Suspense, type ComponentType } from 'react';
import { Navigate, type RouteObject } from 'react-router-dom';
import { RedirectAdminToDashboard, RedirectIfAuthenticated, RequireAuth, RequireRole } from '@/features/auth/guards';
import { registerNutritionAdminPage } from '@/features/admin/lib/adminSlotRegistry';
import { ShoppingListImportRedirect } from '@/features/shopping-list/ShoppingListImportRedirect';
import { AppLayout } from './AppLayout';
import { NotFoundPage } from './NotFoundPage';

// Secondary screens load on demand. The main routes below use router.lazy so that
// their modules download in parallel with session restoration.
function deferredPage(load: () => Promise<ComponentType>) {
  const Page = lazy(async () => ({ default: await load() }));
  return function DeferredPage() {
    return (
      <Suspense fallback={<p role="status">Đang tải…</p>}>
        <Page />
      </Suspense>
    );
  };
}

const AccessDeniedPage = deferredPage(() => import('@/features/auth/pages/AccessDeniedPage').then((m) => m.AccessDeniedPage));
const AuthCallbackPage = deferredPage(() => import('@/features/auth/pages/AuthCallbackPage').then((m) => m.AuthCallbackPage));
const AccountStatusPage = deferredPage(() => import('@/features/auth/pages/AccountStatusPage').then((m) => m.AccountStatusPage));
const CheckEmailPage = deferredPage(() => import('@/features/auth/pages/CheckEmailPage').then((m) => m.CheckEmailPage));
const ForgotPasswordPage = deferredPage(() => import('@/features/auth/pages/ForgotPasswordPage').then((m) => m.ForgotPasswordPage));
const LoginPage = deferredPage(() => import('@/features/auth/pages/LoginPage').then((m) => m.LoginPage));
const RegisterPage = deferredPage(() => import('@/features/auth/pages/RegisterPage').then((m) => m.RegisterPage));
const ResetPasswordPage = deferredPage(() => import('@/features/auth/pages/ResetPasswordPage').then((m) => m.ResetPasswordPage));
const ReauthConfirmPage = deferredPage(() => import('@/features/auth/pages/ReauthConfirmPage').then((m) => m.ReauthConfirmPage));
const VerifyEmailPage = deferredPage(() => import('@/features/auth/pages/VerifyEmailPage').then((m) => m.VerifyEmailPage));
const ShoppingHistoryPage = deferredPage(() => import('@/features/shopping-list/ShoppingHistoryPage').then((m) => m.ShoppingHistoryPage));
const CollectionDetailPage = deferredPage(() => import('@/features/collections/pages/CollectionDetailPage').then((m) => m.CollectionDetailPage));
const AdminLayout = deferredPage(() => import('@/features/admin/components/AdminLayout').then((m) => m.AdminLayout));
const AdminAuditLogsPage = deferredPage(() => import('@/features/admin/pages/AdminAuditLogsPage').then((m) => m.AdminAuditLogsPage));
const AdminDashboardPage = deferredPage(() => import('@/features/admin/pages/AdminDashboardPage').then((m) => m.AdminDashboardPage));
const AdminFeaturedPage = deferredPage(() => import('@/features/admin/pages/AdminFeaturedPage').then((m) => m.AdminFeaturedPage));
const AdminNutritionSlotPage = deferredPage(() => import('@/features/admin/pages/AdminNutritionSlotPage').then((m) => m.AdminNutritionSlotPage));
const AdminTaxonomyPage = deferredPage(() => import('@/features/admin/pages/AdminTaxonomyPage').then((m) => m.AdminTaxonomyPage));
const AdminUsersPage = deferredPage(() => import('@/features/admin/pages/AdminUsersPage').then((m) => m.AdminUsersPage));
const IngredientProposalsPage = deferredPage(() => import('@/features/admin/pages/IngredientProposalsPage').then((m) => m.IngredientProposalsPage));
const ModerationDetailPage = deferredPage(() => import('@/features/admin/pages/ModerationDetailPage').then((m) => m.ModerationDetailPage));
const ModerationQueuePage = deferredPage(() => import('@/features/admin/pages/ModerationQueuePage').then((m) => m.ModerationQueuePage));
const ReportDetailPage = deferredPage(() => import('@/features/admin/pages/ReportDetailPage').then((m) => m.ReportDetailPage));
const ReportsQueuePage = deferredPage(() => import('@/features/admin/pages/ReportsQueuePage').then((m) => m.ReportsQueuePage));
const CookingPage = deferredPage(() => import('@/features/cooking-mode/pages/CookingPage').then((m) => m.CookingPage));
const DietaryProfilePage = deferredPage(() => import('@/features/profile/pages/DietaryProfilePage').then((m) => m.DietaryProfilePage));
const AccountClosurePage = deferredPage(() => import('@/features/profile/pages/AccountClosurePage').then((m) => m.AccountClosurePage));
const DeleteAccountPage = deferredPage(() => import('@/features/profile/pages/DeleteAccountPage').then((m) => m.DeleteAccountPage));
const EditProfilePage = deferredPage(() => import('@/features/profile/pages/EditProfilePage').then((m) => m.EditProfilePage));
const GoodbyePage = deferredPage(() => import('@/features/profile/pages/GoodbyePage').then((m) => m.GoodbyePage));
const MyAccountPage = deferredPage(() => import('@/features/profile/pages/MyAccountPage').then((m) => m.MyAccountPage));
const RecipeDetailPage = deferredPage(() => import('@/features/recipe-detail/pages/RecipeDetailPage').then((m) => m.RecipeDetailPage));
const RecipeWizardPage = deferredPage(() => import('@/features/recipe-editor/RecipeWizardPage').then((m) => m.RecipeWizardPage));
const MyRecipesPage = deferredPage(() => import('@/features/recipe-editor/MyRecipesPage').then((m) => m.MyRecipesPage));
const SecurityPage = deferredPage(() => import('@/features/profile/pages/SecurityPage').then((m) => m.SecurityPage));
const PublicProfilePage = deferredPage(() => import('@/features/profile/pages/PublicProfilePage').then((m) => m.PublicProfilePage));
const NutritionAdminPage = deferredPage(() => import('@/features/nutrition/admin/NutritionAdminPage').then((m) => m.NutritionAdminPage));

// Spec 090 fills the /admin/nutrition slot that spec 100 left in the admin area.
registerNutritionAdminPage(NutritionAdminPage);

// Opt in to v7 behaviour now so the later upgrade is a no-op.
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
    element: <RedirectAdminToDashboard />,
    children: [{ path: 'cooking/:recipeId', element: <CookingPage /> }],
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
          { path: '*', element: <Navigate to="/admin" replace /> },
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
    element: <RedirectAdminToDashboard />,
    children: [
      {
        element: <AppLayout />,
        children: [
          { index: true, lazy: async () => ({ Component: (await import('@/features/search/pages/HomePage')).HomePage }) },
          { path: 'search', lazy: async () => ({ Component: (await import('@/features/search/pages/SearchResultsPage')).SearchResultsPage }) },
          { path: 'access-denied', element: <AccessDeniedPage /> },
          // Recipe detail (060), which mounts the reviews & Cooksnap (070), add-to-plan and shopping blocks.
          { path: 'recipes/:id', element: <RecipeDetailPage /> },
          // The public page of a person (011 FR-005): a guest may open it, so it is outside the member routes.
          { path: 'profiles/:id', element: <PublicProfilePage /> },
          // Member pages: a guest is sent to /login?redirect=; an expired session keeps the page (SessionExpiredDialog).
          {
            element: <RequireAuth />,
            children: [
              { path: 'meal-planner', lazy: async () => ({ Component: (await import('./PlannerRoute')).MealPlannerPage }) },
              // Saved recipes and collections (080): "Đã lưu" is /saved/:id like any collection.
              { path: 'saved', lazy: async () => ({ Component: (await import('@/features/collections/pages/CollectionsPage')).CollectionsPage }) },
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
              { path: 'shopping-list', lazy: async () => ({ Component: (await import('@/features/shopping-list/ShoppingListPage')).ShoppingListPage }) },
              { path: 'shopping-list/history', element: <ShoppingHistoryPage /> },
            ],
          },
          // The import of a week (030 "Đi chợ", 031 "Lưu thực đơn"): the list opens its import dialog for ?weekStart=.
          { path: 'shopping-list/import', element: <ShoppingListImportRedirect /> },
          { path: '*', element: <NotFoundPage /> },
        ],
      },
    ],
  },
];

