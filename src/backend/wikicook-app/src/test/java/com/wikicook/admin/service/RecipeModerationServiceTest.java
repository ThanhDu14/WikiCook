package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.admin.domain.RejectionReasonCategory;
import com.wikicook.admin.domain.ReportTargetType;
import com.wikicook.admin.dto.ApproveRecipeRequest;
import com.wikicook.admin.dto.ArchivePublishedRecipeRequest;
import com.wikicook.admin.dto.BulkModerationRequest;
import com.wikicook.admin.dto.BulkModerationRequest.BulkModerationAction;
import com.wikicook.admin.dto.BulkModerationRequest.BulkRecipeVersionItem;
import com.wikicook.admin.dto.BulkModerationResultDto;
import com.wikicook.admin.dto.ModerationQueueItemDto;
import com.wikicook.admin.dto.ModerationQueuePageDto;
import com.wikicook.admin.dto.ModerationResultDto;
import com.wikicook.admin.dto.PublishedRecipeItemDto;
import com.wikicook.admin.dto.PublishedRecipePageDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto;
import com.wikicook.admin.dto.RejectRecipeRequest;
import com.wikicook.admin.dto.RequestRevisionRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminRecipeModerationRepository;
import com.wikicook.admin.repository.AdminRecipeModerationRepository.RecipeModerationTarget;
import com.wikicook.admin.repository.AdminReportQueryRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.common.event.RecipeArchivedEvent;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class RecipeModerationServiceTest {

    @Mock
    private AdminRecipeModerationRepository repository;

    @Mock
    private AdminReportQueryRepository reportQueryRepository;

    @Mock
    private RecipeSearchIndexFacade searchIndexFacade;

    @Mock
    private AuditWriter auditWriter;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private RecipeModerationService service;

    @BeforeEach
    void setUp() {
        service = new RecipeModerationService(
                repository, reportQueryRepository, searchIndexFacade, auditWriter, eventPublisher);
    }

    @Test
    @DisplayName("listQueue returns FIFO paginated items and computes totalPages")
    void listQueueReturnsPaginatedFifoItems() {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        ModerationQueueItemDto item = new ModerationQueueItemDto(
                105L, "Phở bò tái", 200L, "Đầu bếp An", "Việt Nam", "Món chính",
                null, now, 0, null, null, false, false);

        when(repository.findPendingQueue(10L, 0, 20)).thenReturn(List.of(item));
        when(repository.countPendingQueue()).thenReturn(21L);

        ModerationQueuePageDto page = service.listQueue(10L, 0, 20);

        assertThat(page.items()).containsExactly(item);
        assertThat(page.totalElements()).isEqualTo(21L);
        assertThat(page.totalPages()).isEqualTo(2);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(20);
    }

    @Test
    @DisplayName("getDetail returns full moderation detail or throws 404 RESOURCE_NOT_FOUND")
    void getDetailReturnsDetailOrThrowsNotFound() {
        RecipeModerationDetailDto detail = new RecipeModerationDetailDto(
                105L, "Phở bò", "Mô tả", 200L, "An", "Việt Nam", "Món chính", "EASY",
                15, 45, 4, null, null, List.of(), List.of(), List.of("Món nước"),
                0, Instant.now(), 1, null, null, null, List.of(), false);
        when(repository.findModerationDetail(105L, 10L)).thenReturn(Optional.of(detail));
        when(repository.findModerationDetail(999L, 10L)).thenReturn(Optional.empty());

        assertThat(service.getDetail(105L, 10L)).isEqualTo(detail);
        assertThatThrownBy(() -> service.getDetail(999L, 10L))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);
    }

    @Test
    @DisplayName("approveRecipe publishes PENDING recipe, reindexes FTS, writes 0%-PII audit log and fires RecipePublishedEvent")
    void approvePendingRecipePublishesReindexesAuditsAndEmitsEvent() {
        RecipeModerationTarget target = new RecipeModerationTarget(105L, 200L, "PENDING", 0, null, null, null);
        when(repository.findTargetState(105L)).thenReturn(Optional.of(target));
        when(repository.transitionPendingRecipe(105L, 0, "PUBLISHED")).thenReturn(true);

        ModerationResultDto result = service.approveRecipe(105L, 10L, new ApproveRecipeRequest(0, null, null));

        assertThat(result.recipeId()).isEqualTo(105L);
        assertThat(result.newStatus()).isEqualTo("PUBLISHED");
        assertThat(result.newVersion()).isEqualTo(1);
        verify(repository).insertStatusHistory(105L, null, "PENDING", "PUBLISHED", 10L, null);
        verify(searchIndexFacade).reindex(105L);
        verify(eventPublisher).publishEvent(new RecipePublishedEvent(105L));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> detailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditWriter).write(eq("RECIPE_APPROVED"), eq(10L), eq("RECIPE"), eq(105L), detailsCaptor.capture());
        assertThat(detailsCaptor.getValue())
                .containsEntry("beforeStatus", "PENDING")
                .containsEntry("afterStatus", "PUBLISHED")
                .doesNotContainKeys("email", "displayName");
    }

    @Test
    @DisplayName("approveRecipe on pending revision applies snapshot, reindexes FTS and fires RecipeRevisionApprovedEvent")
    void approvePendingRevisionAppliesSnapshotAndFiresRevisionEvent() {
        RecipeModerationTarget target = new RecipeModerationTarget(
                105L, 200L, "PUBLISHED", 3, 55L, 1, "{\"title\":\"Phở bò đặc biệt\",\"servings\":6}");
        when(repository.findTargetState(105L)).thenReturn(Optional.of(target));
        when(repository.approvePendingRevision(105L, 3, 55L, 1, target.pendingRevisionContentJson()))
                .thenReturn(new AdminRecipeModerationRepository.RevisionApprovalOutcome(true, true));

        ModerationResultDto result = service.approveRecipe(105L, 10L, new ApproveRecipeRequest(3, 55L, 1));

        assertThat(result.newStatus()).isEqualTo("PUBLISHED");
        assertThat(result.newVersion()).isEqualTo(4);
        verify(repository).insertStatusHistory(105L, 55L, "PENDING", "APPROVED", 10L, null);
        verify(searchIndexFacade).reindex(105L);
        verify(eventPublisher).publishEvent(new RecipeRevisionApprovedEvent(105L, true));
    }

    @Test
    @DisplayName("FR-006: Moderator or Administrator moderating own recipe throws 403 SELF_MODERATION_FORBIDDEN")
    void selfModerationThrows403() {
        RecipeModerationTarget own = new RecipeModerationTarget(105L, 10L, "PENDING", 0, null, null, null);
        when(repository.findTargetState(105L)).thenReturn(Optional.of(own));

        assertThatThrownBy(() -> service.approveRecipe(105L, 10L, new ApproveRecipeRequest(0, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.SELF_MODERATION_FORBIDDEN);

        assertThatThrownBy(() -> service.rejectRecipe(
                105L, 10L, new RejectRecipeRequest(0, null, null, RejectionReasonCategory.LOW_QUALITY, "Ảnh mờ")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.SELF_MODERATION_FORBIDDEN);

        verify(repository, never()).transitionPendingRecipe(anyLong(), anyInt(), anyString());
    }

    @Test
    @DisplayName("FR-007 & FR-017: Stale version throws 409 MODERATION_CONFLICT while invalid state at current version throws 422")
    void staleVersionThrows409AndInvalidStateThrows422() {
        // Already approved by another moderator (version moved from 0 to 1, status is PUBLISHED)
        RecipeModerationTarget alreadyHandled = new RecipeModerationTarget(105L, 200L, "PUBLISHED", 1, null, null, null);
        when(repository.findTargetState(105L)).thenReturn(Optional.of(alreadyHandled));

        assertThatThrownBy(() -> service.approveRecipe(105L, 10L, new ApproveRecipeRequest(0, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .satisfies(ex -> {
                    AdminDomainException domainEx = (AdminDomainException) ex;
                    assertThat(domainEx.code()).isEqualTo(AdminErrorCode.MODERATION_CONFLICT);
                    assertThat(domainEx.getMessage()).contains("Moderator khác");
                });

        // DRAFT recipe at matching version 0 -> invalid state transition (422)
        RecipeModerationTarget draft = new RecipeModerationTarget(106L, 200L, "DRAFT", 0, null, null, null);
        when(repository.findTargetState(106L)).thenReturn(Optional.of(draft));

        assertThatThrownBy(() -> service.approveRecipe(106L, 10L, new ApproveRecipeRequest(0, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.INVALID_RECIPE_TRANSITION);

        // Concurrent race where DB conditional update returns false -> 409 MODERATION_CONFLICT
        RecipeModerationTarget raceTarget = new RecipeModerationTarget(107L, 200L, "PENDING", 0, null, null, null);
        when(repository.findTargetState(107L)).thenReturn(Optional.of(raceTarget));
        when(repository.transitionPendingRecipe(107L, 0, "PUBLISHED")).thenReturn(false);

        assertThatThrownBy(() -> service.approveRecipe(107L, 10L, new ApproveRecipeRequest(0, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);
    }

    @Test
    @DisplayName("rejectRecipe and requestRevision format mandatory message into recipe_status_history and audit_logs")
    void rejectAndRequestRevisionWriteFormattedHistoryAndAudit() {
        RecipeModerationTarget pending1 = new RecipeModerationTarget(105L, 200L, "PENDING", 0, null, null, null);
        RecipeModerationTarget pending2 = new RecipeModerationTarget(106L, 200L, "PENDING", 1, null, null, null);
        when(repository.findTargetState(105L)).thenReturn(Optional.of(pending1));
        when(repository.findTargetState(106L)).thenReturn(Optional.of(pending2));
        when(repository.transitionPendingRecipe(105L, 0, "REJECTED")).thenReturn(true);
        when(repository.transitionPendingRecipe(106L, 1, "REVISION_REQUESTED")).thenReturn(true);

        ModerationResultDto rejected = service.rejectRecipe(
                105L, 10L, new RejectRecipeRequest(0, null, null, RejectionReasonCategory.LOW_QUALITY, "Ảnh bìa mờ"));
        assertThat(rejected.newStatus()).isEqualTo("REJECTED");
        verify(repository).insertStatusHistory(105L, null, "PENDING", "REJECTED", 10L, "[Chất lượng thấp] Ảnh bìa mờ");
        verify(auditWriter).write(eq("RECIPE_REJECTED"), eq(10L), eq("RECIPE"), eq(105L), any());

        ModerationResultDto revReq = service.requestRevision(
                106L, 10L, new RequestRevisionRequest(1, null, null, "Vui lòng bổ sung định lượng muối và thời gian hầm."));
        assertThat(revReq.newStatus()).isEqualTo("REVISION_REQUESTED");
        verify(repository).insertStatusHistory(
                106L, null, "PENDING", "REVISION_REQUESTED", 10L,
                "Vui lòng bổ sung định lượng muối và thời gian hầm.");
        verify(auditWriter).write(eq("RECIPE_REVISION_REQUESTED"), eq(10L), eq("RECIPE"), eq(106L), any());
    }

    @Test
    @DisplayName("bulkModerate processes up to 20 items atomically and rejects missing reasonCategory on REJECT")
    void bulkModerateProcessesItemsAndValidatesRejectReason() {
        RecipeModerationTarget r1 = new RecipeModerationTarget(101L, 200L, "PENDING", 0, null, null, null);
        RecipeModerationTarget r2 = new RecipeModerationTarget(102L, 201L, "PENDING", 2, null, null, null);
        when(repository.findTargetState(101L)).thenReturn(Optional.of(r1));
        when(repository.findTargetState(102L)).thenReturn(Optional.of(r2));
        when(repository.transitionPendingRecipe(101L, 0, "PUBLISHED")).thenReturn(true);
        when(repository.transitionPendingRecipe(102L, 2, "PUBLISHED")).thenReturn(true);

        BulkModerationRequest approveReq = new BulkModerationRequest(
                List.of(new BulkRecipeVersionItem(101L, 0), new BulkRecipeVersionItem(102L, 2)),
                BulkModerationAction.APPROVE,
                null,
                null);

        BulkModerationResultDto bulkRes = service.bulkModerate(10L, approveReq);
        assertThat(bulkRes.processedCount()).isEqualTo(2);
        assertThat(bulkRes.results()).hasSize(2);

        BulkModerationRequest invalidReject = new BulkModerationRequest(
                List.of(new BulkRecipeVersionItem(101L, 0)),
                BulkModerationAction.REJECT,
                null,
                "Thiếu category");
        assertThatThrownBy(() -> service.bulkModerate(10L, invalidReject))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
        verify(auditWriter, never()).write(eq("RECIPE_REJECTED"), anyLong(), anyString(), anyLong(), isNull());
    }

    @Test
    @DisplayName("Covers pending revision reject/request-revision, bulk reject, and input boundary validations")
    void coversRevisionRejectRequestRevisionAndBulkRejectBoundaries() {
        RecipeModerationTarget revTarget = new RecipeModerationTarget(
                105L, 200L, "PUBLISHED", 3, 55L, 1, "{\"title\":\"Mới\"}");
        when(repository.findTargetState(105L)).thenReturn(Optional.of(revTarget));
        when(repository.transitionPendingRevision(105L, 55L, 1, "REJECTED")).thenReturn(true);
        when(repository.transitionPendingRevision(105L, 55L, 1, "REVISION_REQUESTED")).thenReturn(true);

        ModerationResultDto revRejected = service.rejectRecipe(
                105L, 10L, new RejectRecipeRequest(3, 55L, 1, RejectionReasonCategory.DUPLICATE, null));
        assertThat(revRejected.newStatus()).isEqualTo("REJECTED");

        ModerationResultDto revRevisionReq = service.requestRevision(
                105L, 10L, new RequestRevisionRequest(3, 55L, 1, "Cần ghi rõ nhiệt độ lò nướng ở bước 2."));
        assertThat(revRevisionReq.newStatus()).isEqualTo("REVISION_REQUESTED");

        // Stale revisionId mismatch -> 409 MODERATION_CONFLICT
        assertThatThrownBy(() -> service.approveRecipe(105L, 10L, new ApproveRecipeRequest(3, 999L, 1)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        // Short revision message -> 400 VALIDATION_ERROR
        assertThatThrownBy(() -> service.requestRevision(
                105L, 10L, new RequestRevisionRequest(3, 55L, 1, "Ngắn")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        // Bulk REJECT happy path + empty bulk validation
        RecipeModerationTarget r1 = new RecipeModerationTarget(108L, 200L, "PENDING", 0, null, null, null);
        when(repository.findTargetState(108L)).thenReturn(Optional.of(r1));
        when(repository.transitionPendingRecipe(108L, 0, "REJECTED")).thenReturn(true);

        BulkModerationResultDto bulkRejected = service.bulkModerate(
                10L,
                new BulkModerationRequest(
                        List.of(new BulkRecipeVersionItem(108L, 0)),
                        BulkModerationAction.REJECT,
                        RejectionReasonCategory.INAPPROPRIATE,
                        "Vi phạm tiêu chuẩn"));
        assertThat(bulkRejected.processedCount()).isEqualTo(1);

        assertThatThrownBy(() -> service.bulkModerate(
                10L, new BulkModerationRequest(List.of(), BulkModerationAction.APPROVE, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
    }

    @Test
    @DisplayName("listPublishedRecipes returns paginated PUBLISHED items filtered by query")
    void listPublishedRecipesReturnsPaginatedFilteredItems() {
        Instant publishedAt = Instant.parse("2026-12-01T10:00:00Z");
        PublishedRecipeItemDto item = new PublishedRecipeItemDto(
                105L, "Phở bò tái", 200L, "Đầu bếp An", "Việt Nam", "Món chính",
                new BigDecimal("4.80"), 12, 540, 1, 2, publishedAt);
        when(repository.findPublishedRecipes("Phở", 0, 10)).thenReturn(List.of(item));
        when(repository.countPublishedRecipes("Phở")).thenReturn(11L);

        PublishedRecipePageDto page = service.listPublishedRecipes("Phở", 0, 10);

        assertThat(page.items()).containsExactly(item);
        assertThat(page.totalElements()).isEqualTo(11L);
        assertThat(page.totalPages()).isEqualTo(2);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(10);
    }

    @Test
    @DisplayName("archivePublishedRecipe transitions PUBLISHED -> ARCHIVED, closes pending revisions & open reports, reindexes, audits 0%-PII and emits RecipeArchivedEvent")
    void archivePublishedRecipeArchivesClosesRevisionsReportsReindexesAuditsAndEmitsEvent() {
        RecipeModerationTarget target = new RecipeModerationTarget(
                105L, 200L, "PUBLISHED", 2, 55L, 1, "{\"title\":\"Sửa\"}");
        when(repository.findTargetState(105L)).thenReturn(Optional.of(target));
        when(repository.archivePublishedRecipe(105L, 2)).thenReturn(true);
        when(repository.rejectPendingRevisionsForRecipe(105L)).thenReturn(List.of(55L));

        ModerationResultDto result = service.archivePublishedRecipe(
                105L, 10L, new ArchivePublishedRecipeRequest(2, "Vi phạm bản quyền"));

        assertThat(result.recipeId()).isEqualTo(105L);
        assertThat(result.newStatus()).isEqualTo("ARCHIVED");
        assertThat(result.newVersion()).isEqualTo(3);

        verify(repository).rejectPendingRevisionsForRecipe(105L);
        verify(repository).insertStatusHistory(105L, 55L, "PENDING", "REJECTED", 10L, "Vi phạm bản quyền");
        verify(reportQueryRepository).batchCloseOpenReportsForTarget(ReportTargetType.RECIPE, 105L, "RESOLVED", 10L);
        verify(repository).insertStatusHistory(105L, null, "PUBLISHED", "ARCHIVED", 10L, "Vi phạm bản quyền");
        verify(searchIndexFacade).reindex(105L);
        verify(eventPublisher).publishEvent(new RecipeArchivedEvent(105L));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> detailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditWriter).write(eq("RECIPE_ARCHIVED"), eq(10L), eq("RECIPE"), eq(105L), detailsCaptor.capture());
        assertThat(detailsCaptor.getValue())
                .containsEntry("beforeStatus", "PUBLISHED")
                .containsEntry("afterStatus", "ARCHIVED")
                .containsEntry("reason", "Vi phạm bản quyền")
                .doesNotContainKeys("email", "displayName");
    }

    @Test
    @DisplayName("archivePublishedRecipe throws 404 when missing, 409 on ARCHIVED/stale version/race, and 422 on non-PUBLISHED status")
    void archivePublishedRecipeEnforcesNotFoundConflictAndTransitionGuards() {
        when(repository.findTargetState(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.archivePublishedRecipe(
                999L, 10L, new ArchivePublishedRecipeRequest(0, "Không tồn tại")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);

        RecipeModerationTarget alreadyArchived = new RecipeModerationTarget(
                105L, 200L, "ARCHIVED", 3, null, null, null);
        when(repository.findTargetState(105L)).thenReturn(Optional.of(alreadyArchived));
        assertThatThrownBy(() -> service.archivePublishedRecipe(
                105L, 10L, new ArchivePublishedRecipeRequest(3, "Đã lưu trữ")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        RecipeModerationTarget staleVersion = new RecipeModerationTarget(
                106L, 200L, "PUBLISHED", 2, null, null, null);
        when(repository.findTargetState(106L)).thenReturn(Optional.of(staleVersion));
        assertThatThrownBy(() -> service.archivePublishedRecipe(
                106L, 10L, new ArchivePublishedRecipeRequest(1, "Sai version")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        RecipeModerationTarget draftTarget = new RecipeModerationTarget(
                107L, 200L, "DRAFT", 0, null, null, null);
        when(repository.findTargetState(107L)).thenReturn(Optional.of(draftTarget));
        assertThatThrownBy(() -> service.archivePublishedRecipe(
                107L, 10L, new ArchivePublishedRecipeRequest(0, "Nháp")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.INVALID_RECIPE_TRANSITION);

        RecipeModerationTarget raceTarget = new RecipeModerationTarget(
                108L, 200L, "PUBLISHED", 2, null, null, null);
        when(repository.findTargetState(108L)).thenReturn(Optional.of(raceTarget));
        when(repository.archivePublishedRecipe(108L, 2)).thenReturn(false);
        assertThatThrownBy(() -> service.archivePublishedRecipe(
                108L, 10L, new ArchivePublishedRecipeRequest(2, "Race condition")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        verify(repository, never()).insertStatusHistory(anyLong(), any(), anyString(), eq("ARCHIVED"), anyLong(), any());
        verify(searchIndexFacade, never()).reindex(anyLong());
        verify(eventPublisher, never()).publishEvent(any(RecipeArchivedEvent.class));
    }
}
