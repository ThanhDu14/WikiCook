import type { Role } from '@/features/auth/types';

export type RejectionReasonCategory = 'COPYRIGHT' | 'INAPPROPRIATE' | 'LOW_QUALITY' | 'DUPLICATE' | 'OTHER';
export type BulkModerationAction = 'APPROVE' | 'REJECT';

export type ReportTargetType = 'RECIPE' | 'REVIEW' | 'COOKSNAP' | 'USER';
export type ReportReason = 'SPAM' | 'OFFENSIVE' | 'COPYRIGHT' | 'UNSAFE' | 'OTHER';
export type ReportResolutionType = 'HIDE_CONTENT' | 'DELETE_CONTENT' | 'WARN_USER' | 'SUSPEND_USER' | 'DISMISS';

export type AdminAccountStatus = 'ACTIVE' | 'SUSPENDED' | 'BANNED';

export type TaxonomyKind = 'CATEGORY' | 'CUISINE' | 'TAG' | 'INGREDIENT';
export type TaxonomyPathType = 'categories' | 'cuisines' | 'tags' | 'ingredients';
export type TagSubKind = 'TAG' | 'EQUIPMENT' | 'METHOD';
export type IngredientSubKind = 'MEAT' | 'SEAFOOD' | 'EGG' | 'DAIRY' | 'HONEY' | 'PLANT' | 'OTHER';

export interface ModerationQueueItemDto {
  id: number;
  title: string;
  authorId: number | null;
  authorDisplayName: string;
  cuisineName: string;
  categoryName: string;
  coverImageUrl: string | null;
  submittedAt: string;
  version: number;
  pendingRevisionId: number | null;
  pendingRevisionVersion: number | null;
  resubmitted: boolean;
  ownSubmission: boolean;
}

export interface ModerationQueuePageDto {
  items: ModerationQueueItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface IngredientLineDto {
  ingredientId: number;
  ingredientName: string;
  ingredientStatus: string;
  groupName: string | null;
  quantityText: string | null;
  unitName: string;
  note: string | null;
  optional: boolean;
}

export interface StepDetailDto {
  position: number;
  title: string | null;
  content: string | null;
  timerSeconds: number | null;
  imageUrls: string[];
}

export interface RevisionDiffItemDto {
  changeType: 'ADD' | 'MODIFY' | 'REMOVE';
  summary: string;
}

export interface RecipeModerationDetailDto {
  id: number;
  title: string;
  description: string | null;
  authorId: number | null;
  authorDisplayName: string;
  cuisineName: string | null;
  categoryName: string | null;
  difficulty: string | null;
  prepTimeMinutes: number | null;
  cookTimeMinutes: number | null;
  servings: number | null;
  videoUrl: string | null;
  coverImageUrl: string | null;
  ingredients: IngredientLineDto[];
  steps: StepDetailDto[];
  tags: string[];
  version: number;
  submittedAt: string;
  submissionCount: number;
  previousModeratorMessage: string | null;
  pendingRevisionId: number | null;
  pendingRevisionVersion: number | null;
  revisionDiffs: RevisionDiffItemDto[];
  ownSubmission: boolean;
}

export interface ApproveRecipeRequest {
  expectedVersion: number;
  revisionId?: number | null;
  expectedRevisionVersion?: number | null;
}

export interface RejectRecipeRequest {
  expectedVersion: number;
  revisionId?: number | null;
  expectedRevisionVersion?: number | null;
  reasonCategory: RejectionReasonCategory;
  notes?: string | null;
}

export interface RequestRevisionRequest {
  expectedVersion: number;
  revisionId?: number | null;
  expectedRevisionVersion?: number | null;
  message: string;
}

export interface BulkModerationRequest {
  items: Array<{ recipeId: number; expectedVersion: number }>;
  action: BulkModerationAction;
  reasonCategory?: RejectionReasonCategory;
  notes?: string | null;
}

export interface ModerationResultDto {
  recipeId: number;
  newStatus: string;
  newVersion: number;
  decidedAt: string;
}

export interface BulkModerationResultDto {
  processedCount: number;
  results: ModerationResultDto[];
}

export interface ReportQueueItemDto {
  reportId: number;
  targetType: ReportTargetType;
  targetId: number;
  targetSnippet: string;
  reason: ReportReason;
  reporterDisplayName: string;
  createdAt: string;
  openReportCount: number;
  autoQuarantined: boolean;
}

export interface ReportQueuePageDto {
  items: ReportQueueItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface ReportedTargetContextDto {
  authorId: number | null;
  authorDisplayName: string;
  recipeId: number | null;
  recipeTitle: string | null;
  rating: number | null;
  contentText: string | null;
  mediaUrl: string | null;
  currentVisibility: string;
}

export interface SubjectViolationSummaryDto {
  warningCount: number;
  suspensionCount: number;
  openReportCount: number;
}

export interface ReportDetailDto {
  reportId: number;
  targetType: ReportTargetType;
  targetId: number;
  status: string;
  reason: ReportReason;
  reporterDetails: string | null;
  reporterDisplayName: string;
  createdAt: string;
  openReportCount: number;
  autoQuarantined: boolean;
  targetContext: ReportedTargetContextDto;
  subjectHistory: SubjectViolationSummaryDto;
}

export interface ResolveReportRequest {
  action: ReportResolutionType;
  reason?: string | null;
  suspensionDays?: number | null;
}

export interface ReportResolutionResultDto {
  reportId: number;
  targetType: ReportTargetType;
  targetId: number;
  reportStatus: 'RESOLVED' | 'DISMISSED';
  batchResolvedCount: number;
  handledAt: string;
}

export interface NearestIngredientMatchDto {
  id: number;
  name: string;
  similarity: number;
}

export interface ReferencingRecipeDto {
  id: number;
  title: string;
  status: string;
}

export interface IngredientProposalItemDto {
  id: number;
  proposedName: string;
  nearestMatch: NearestIngredientMatchDto | null;
  recipes: ReferencingRecipeDto[];
  proposerId: number | null;
  proposerDisplayName: string;
  createdAt: string;
}

export interface IngredientProposalPageDto {
  items: IngredientProposalItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface ApproveIngredientProposalRequest {
  canonicalName?: string | null;
  kind: IngredientSubKind;
  aisleCategoryId?: number | null;
  allergenIds: number[];
}

export interface MergeIngredientProposalRequest {
  targetIngredientId: number;
}

export interface RejectIngredientProposalRequest {
  reason: string;
}

export interface AdminUserListItemDto {
  id: number;
  displayName: string;
  maskedEmail: string;
  role: Role;
  status: AdminAccountStatus;
  activeSanctionEndsAt: string | null;
  createdAt: string;
  publishedRecipeCount: number;
}

export interface AdminUserPageDto {
  items: AdminUserListItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface InfractionHistoryItemDto {
  entryType: 'MODERATION_ACTION' | 'SANCTION';
  kindOrAction: string;
  reason: string | null;
  occurredAt: string;
  endsAt: string | null;
  liftedAt: string | null;
  liftReason: string | null;
}

export interface AdminUserDossierDto {
  id: number;
  displayName: string;
  maskedEmail: string;
  role: Role;
  status: AdminAccountStatus;
  emailVerified: boolean;
  createdAt: string;
  publishedRecipeCount: number;
  reviewCount: number;
  openReportCount: number;
  warningCount: number;
  history: InfractionHistoryItemDto[];
}

export interface AccountAdminDto {
  id: number;
  displayName: string;
  email?: string;
  role: Role;
  status: AdminAccountStatus;
  emailVerified: boolean;
  activeSanction?: {
    kind: string;
    reason: string;
    startsAt: string;
    endsAt: string | null;
  } | null;
}

export interface AllergenChipDto {
  id: number;
  code: string;
  nameVi: string;
}

export interface AisleCategoryOptionDto {
  id: number;
  code: string;
  nameVi: string;
}

export interface TaxonomyLookupsDto {
  allergens: AllergenChipDto[];
  aisleCategories: AisleCategoryOptionDto[];
}

export interface TaxonomyItemDto {
  id: number;
  taxonomyKind: TaxonomyKind;
  name: string;
  slug: string | null;
  subKind: string | null;
  aisleCategoryId: number | null;
  aisleCategoryName: string | null;
  allergens: AllergenChipDto[];
  publishedRecipeCount: number;
  totalReferenceCount: number;
  active: boolean;
  position: number;
  updatedAt: string;
}

export interface TaxonomyPageDto {
  items: TaxonomyItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface UpsertCategoryOrCuisineRequest {
  name: string;
  position?: number;
  active?: boolean;
}

export interface UpsertTagRequest {
  name: string;
  kind: TagSubKind;
  position?: number;
  active?: boolean;
}

export interface UpsertIngredientRequest {
  name: string;
  kind: IngredientSubKind;
  aisleCategoryId?: number | null;
  allergenIds: number[];
  active?: boolean;
}

export interface TaxonomyStatusRequest {
  active: boolean;
}

export interface FeaturedRecipeAdminItemDto {
  recipeId: number;
  position: number;
  title: string;
  authorDisplayName: string;
  coverImageUrl: string | null;
  ratingAvg: number;
  reviewCount: number;
  publishedAt: string;
}

export interface CandidateRecipeDto {
  recipeId: number;
  title: string;
  authorDisplayName: string;
  ratingAvg: number;
  reviewCount: number;
  publishedAt: string;
}

export interface PinFeaturedRecipeRequest {
  recipeId: number;
  position: number;
}

export interface ReorderFeaturedRecipesRequest {
  orderedRecipeIds: number[];
}

export interface PopularRecipeRowDto {
  recipeId: number;
  title: string;
  reviewCount: number;
  ratingAvg: number;
  viewCount: number;
}

export interface PublishedRecipeItemDto {
  recipeId: number;
  title: string;
  authorId: number | null;
  authorDisplayName: string;
  cuisineName: string;
  categoryName: string;
  ratingAvg: number;
  reviewCount: number;
  viewCount: number;
  featuredPosition: number | null;
  version: number;
  publishedAt: string;
}

export interface PublishedRecipePageDto {
  items: PublishedRecipeItemDto[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface ArchivePublishedRecipeRequest {
  expectedVersion: number;
  reason?: string | null;
}

export interface DashboardMetricsDto {
  publishedRecipes: number;
  publishedRecipesThisWeek: number;
  pendingRecipes: number;
  oldestPendingSubmittedAt: string | null;
  totalUsers: number;
  newUsersThisWeek: number;
  openReports: number;
  activeUsers7d: number;
  totalReviewsAndCooksnaps: number;
  platformAverageRating: number;
  proposedIngredients: number;
  popularRecipes: PopularRecipeRowDto[];
}

export interface AuditLogDto {
  id: number;
  actorId: number | null;
  action: string;
  targetType: string | null;
  targetId: number | null;
  details: Record<string, unknown> | null;
  ipAddress: string | null;
  createdAt: string;
}

export interface AuditLogPageDto {
  content: AuditLogDto[];
  page: number;
  size: number;
  hasNext: boolean;
}

export interface AuditLogFilterParams {
  actorId?: number;
  action?: string;
  targetType?: string;
  targetId?: number;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}
