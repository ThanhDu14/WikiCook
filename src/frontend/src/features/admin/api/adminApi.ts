import { api } from '@/shared/api/client';
import type { Role } from '@/features/auth/types';
import type {
  AccountAdminDto,
  AdminAccountStatus,
  AdminUserDossierDto,
  AdminUserPageDto,
  ApproveIngredientProposalRequest,
  ApproveRecipeRequest,
  ArchivePublishedRecipeRequest,
  AuditLogFilterParams,
  AuditLogPageDto,
  BulkModerationRequest,
  BulkModerationResultDto,
  CandidateRecipeDto,
  DashboardMetricsDto,
  FeaturedRecipeAdminItemDto,
  IngredientProposalPageDto,
  MergeIngredientProposalRequest,
  ModerationQueuePageDto,
  ModerationResultDto,
  PinFeaturedRecipeRequest,
  PublishedRecipePageDto,
  RecipeModerationDetailDto,
  RejectIngredientProposalRequest,
  RejectRecipeRequest,
  ReorderFeaturedRecipesRequest,
  ReportDetailDto,
  ReportQueuePageDto,
  ReportReason,
  ReportResolutionResultDto,
  ReportTargetType,
  RequestRevisionRequest,
  ResolveReportRequest,
  TaxonomyItemDto,
  TaxonomyLookupsDto,
  TaxonomyPageDto,
  TaxonomyPathType,
  TaxonomyStatusRequest,
  UpsertCategoryOrCuisineRequest,
  UpsertIngredientRequest,
  UpsertTagRequest,
} from '../types';

function toQueryString(params: Record<string, string | number | boolean | undefined | null>): string {
  const search = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') {
      search.set(key, String(value));
    }
  }
  const encoded = search.toString();
  return encoded ? `?${encoded}` : '';
}

export const adminApi = {
  // Dashboard & Audit (US6)
  getDashboardMetrics: () => api.get<DashboardMetricsDto>('/admin/dashboard'),

  listAuditLogs: (filters: AuditLogFilterParams = {}) =>
    api.get<AuditLogPageDto>(
      `/admin/audit-logs${toQueryString({
        actorId: filters.actorId,
        action: filters.action,
        targetType: filters.targetType,
        targetId: filters.targetId,
        from: filters.from,
        to: filters.to,
        page: filters.page ?? 0,
        size: filters.size ?? 20,
      })}`,
    ),

  lookupAuditActorNames: (ids: number[]) =>
    api.get<Record<string, string>>(`/admin/users/actors${toQueryString({ ids: ids.join(',') })}`),

  // Recipe Moderation Queue (US1 — AD02, AD03, AD04)
  listModerationQueue: (page = 0, size = 20) =>
    api.get<ModerationQueuePageDto>(`/admin/moderation/recipes${toQueryString({ page, size })}`),

  getRecipeModerationDetail: (recipeId: number) =>
    api.get<RecipeModerationDetailDto>(`/admin/moderation/recipes/${recipeId}`),

  approveRecipe: (recipeId: number, body: ApproveRecipeRequest) =>
    api.post<ModerationResultDto>(`/admin/moderation/recipes/${recipeId}/approve`, body),

  rejectRecipe: (recipeId: number, body: RejectRecipeRequest) =>
    api.post<ModerationResultDto>(`/admin/moderation/recipes/${recipeId}/reject`, body),

  requestRecipeRevision: (recipeId: number, body: RequestRevisionRequest) =>
    api.post<ModerationResultDto>(`/admin/moderation/recipes/${recipeId}/request-revision`, body),

  bulkModerateRecipes: (body: BulkModerationRequest) =>
    api.post<BulkModerationResultDto>('/admin/moderation/recipes/bulk', body),

  // Published Recipe Takedown (Administrator only — AD01)
  listPublishedRecipes: (params: { q?: string; page?: number; size?: number } = {}) =>
    api.get<PublishedRecipePageDto>(
      `/admin/moderation/recipes/published${toQueryString({
        q: params.q?.trim() || undefined,
        page: params.page ?? 0,
        size: params.size ?? 10,
      })}`,
    ),

  archivePublishedRecipe: (recipeId: number, body: ArchivePublishedRecipeRequest) =>
    api.post<ModerationResultDto>(`/admin/moderation/recipes/${recipeId}/archive`, body),

  // Ingredient Proposals (060 FR-007 — AD11)
  listIngredientProposals: (page = 0, size = 20) =>
    api.get<IngredientProposalPageDto>(`/admin/ingredient-proposals${toQueryString({ page, size })}`),

  approveIngredientProposal: (proposalId: number, body: ApproveIngredientProposalRequest) =>
    api.post<TaxonomyItemDto>(`/admin/ingredient-proposals/${proposalId}/approve`, body),

  mergeIngredientProposal: (proposalId: number, body: MergeIngredientProposalRequest) =>
    api.post<TaxonomyItemDto>(`/admin/ingredient-proposals/${proposalId}/merge`, body),

  rejectIngredientProposal: (proposalId: number, body: RejectIngredientProposalRequest) =>
    api.post<void>(`/admin/ingredient-proposals/${proposalId}/reject`, body),

  suggestApprovedIngredients: (q: string) =>
    api.get<Array<{ id: number; name: string }>>(`/ingredients/suggestions${toQueryString({ q })}`),

  // Reports Processing Queue (US2 — AD05, AD06)
  listOpenReports: (params: {
    targetType?: ReportTargetType | '';
    reason?: ReportReason | '';
    page?: number;
    size?: number;
  }) =>
    api.get<ReportQueuePageDto>(
      `/admin/reports${toQueryString({
        targetType: params.targetType || undefined,
        reason: params.reason || undefined,
        page: params.page ?? 0,
        size: params.size ?? 20,
      })}`,
    ),

  getReportDetail: (reportId: number) => api.get<ReportDetailDto>(`/admin/reports/${reportId}`),

  resolveReport: (reportId: number, body: ResolveReportRequest) =>
    api.post<ReportResolutionResultDto>(`/admin/reports/${reportId}/resolve`, body),

  // User Governance (US3 — AD07, read model 100 + actions 010)
  searchUsers: (params: {
    query?: string;
    role?: Role | '';
    status?: AdminAccountStatus | '';
    page?: number;
    size?: number;
  }) =>
    api.get<AdminUserPageDto>(
      `/admin/users${toQueryString({
        query: params.query?.trim() || undefined,
        role: params.role || undefined,
        status: params.status || undefined,
        page: params.page ?? 0,
        size: params.size ?? 20,
      })}`,
    ),

  getUserDossier: (userId: number) => api.get<AdminUserDossierDto>(`/admin/users/${userId}/dossier`),

  changeUserRole: (userId: number, role: Role) =>
    api.patch<AccountAdminDto>(`/admin/users/${userId}/role`, { role }),

  suspendUser: (userId: number, body: { reason: string; endsAt: string }) =>
    api.post<AccountAdminDto>(`/admin/users/${userId}/suspension`, body),

  banUser: (userId: number, body: { reason: string }) =>
    api.post<AccountAdminDto>(`/admin/users/${userId}/ban`, body),

  reinstateUser: (userId: number, body?: { reason?: string }) =>
    api.post<AccountAdminDto>(`/admin/users/${userId}/reinstatement`, body ?? {}),

  reauthenticate: (password: string) => api.post<void>('/auth/reauthenticate', { password }),

  // Master Taxonomy (US4 — AD08)
  getTaxonomyLookups: () => api.get<TaxonomyLookupsDto>('/admin/taxonomies/lookups'),

  listTaxonomyItems: (
    taxonomyType: TaxonomyPathType,
    params: { query?: string; active?: boolean | null; kind?: string; page?: number; size?: number } = {},
  ) =>
    api.get<TaxonomyPageDto>(
      `/admin/taxonomies/${taxonomyType}${toQueryString({
        query: params.query?.trim() || undefined,
        active: params.active === null || params.active === undefined ? undefined : params.active,
        kind: params.kind || undefined,
        page: params.page ?? 0,
        size: params.size ?? 20,
      })}`,
    ),

  createCategory: (body: UpsertCategoryOrCuisineRequest) =>
    api.post<TaxonomyItemDto>('/admin/taxonomies/categories', body),

  updateCategory: (id: number, body: UpsertCategoryOrCuisineRequest) =>
    api.put<TaxonomyItemDto>(`/admin/taxonomies/categories/${id}`, body),

  createCuisine: (body: UpsertCategoryOrCuisineRequest) =>
    api.post<TaxonomyItemDto>('/admin/taxonomies/cuisines', body),

  updateCuisine: (id: number, body: UpsertCategoryOrCuisineRequest) =>
    api.put<TaxonomyItemDto>(`/admin/taxonomies/cuisines/${id}`, body),

  createTag: (body: UpsertTagRequest) => api.post<TaxonomyItemDto>('/admin/taxonomies/tags', body),

  updateTag: (id: number, body: UpsertTagRequest) => api.put<TaxonomyItemDto>(`/admin/taxonomies/tags/${id}`, body),

  createIngredient: (body: UpsertIngredientRequest) =>
    api.post<TaxonomyItemDto>('/admin/taxonomies/ingredients', body),

  updateIngredient: (id: number, body: UpsertIngredientRequest) =>
    api.put<TaxonomyItemDto>(`/admin/taxonomies/ingredients/${id}`, body),

  changeTaxonomyStatus: (taxonomyType: TaxonomyPathType, id: number, body: TaxonomyStatusRequest) =>
    api.patch<TaxonomyItemDto>(`/admin/taxonomies/${taxonomyType}/${id}/status`, body),

  deleteUnusedTaxonomyItem: (taxonomyType: TaxonomyPathType, id: number) =>
    api.delete<void>(`/admin/taxonomies/${taxonomyType}/${id}`),

  // Featured Recipe Curation (US5 — AD09)
  listFeaturedRecipes: () => api.get<FeaturedRecipeAdminItemDto[]>('/admin/featured-recipes'),

  searchFeaturedCandidates: (query?: string, limit = 10) =>
    api.get<CandidateRecipeDto[]>(
      `/admin/featured-recipes/candidates${toQueryString({ query: query?.trim() || undefined, limit })}`,
    ),

  pinFeaturedRecipe: (body: PinFeaturedRecipeRequest) =>
    api.post<FeaturedRecipeAdminItemDto[]>('/admin/featured-recipes', body),

  reorderFeaturedRecipes: (body: ReorderFeaturedRecipesRequest) =>
    api.put<FeaturedRecipeAdminItemDto[]>('/admin/featured-recipes/order', body),

  unpinFeaturedRecipe: (recipeId: number) => api.delete<void>(`/admin/featured-recipes/${recipeId}`),
};
