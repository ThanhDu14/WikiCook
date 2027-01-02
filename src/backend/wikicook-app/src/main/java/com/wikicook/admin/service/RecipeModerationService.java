package com.wikicook.admin.service;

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
import com.wikicook.admin.repository.AdminRecipeModerationRepository;
import com.wikicook.admin.repository.AdminRecipeModerationRepository.RecipeModerationTarget;
import com.wikicook.admin.repository.AdminRecipeModerationRepository.RevisionApprovalOutcome;
import com.wikicook.admin.repository.AdminReportQueryRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.common.event.RecipeArchivedEvent;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core recipe moderation workflow service ({@code US1}, {@code UC-100-01}, {@code AD02}–{@code AD04}).
 *
 * <p>Enforces self-moderation prohibition ({@code 403}), Optimistic Concurrency Control ({@code 409}),
 * state transition rules ({@code 422}), atomic bulk processing ({@code <= 20} items), mandatory
 * {@code recipe_status_history.message}, in-transaction FTS reindexing ({@code 020}), 0%-PII forensic
 * {@code audit_logs}, and post-commit AI event dispatch ({@code 031}/{@code 090}).
 */
@Service
public class RecipeModerationService {

    private static final String TARGET_RECIPE = "RECIPE";
    private static final int MAX_HISTORY_MESSAGE_LENGTH = 1000;
    private static final String DEFAULT_ARCHIVE_REASON = "Quản trị viên lưu trữ công thức";

    private final AdminRecipeModerationRepository repository;
    private final AdminReportQueryRepository reportQueryRepository;
    private final RecipeSearchIndexFacade searchIndexFacade;
    private final AuditWriter auditWriter;
    private final ApplicationEventPublisher eventPublisher;

    public RecipeModerationService(
            AdminRecipeModerationRepository repository,
            AdminReportQueryRepository reportQueryRepository,
            RecipeSearchIndexFacade searchIndexFacade,
            AuditWriter auditWriter,
            ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.reportQueryRepository = reportQueryRepository;
        this.searchIndexFacade = searchIndexFacade;
        this.auditWriter = auditWriter;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public ModerationQueuePageDto listQueue(long actorId, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        List<ModerationQueueItemDto> items = repository.findPendingQueue(actorId, safePage, safeSize);
        long total = repository.countPendingQueue();
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new ModerationQueuePageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional(readOnly = true)
    public PublishedRecipePageDto listPublishedRecipes(String query, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        String normalizedQuery = (query == null || query.isBlank()) ? null : query.trim();
        List<PublishedRecipeItemDto> items = repository.findPublishedRecipes(normalizedQuery, safePage, safeSize);
        long total = repository.countPublishedRecipes(normalizedQuery);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new PublishedRecipePageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional
    public ModerationResultDto archivePublishedRecipe(long recipeId, long actorId, ArchivePublishedRecipeRequest request) {
        RecipeModerationTarget target = repository.findTargetState(recipeId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy công thức với ID: " + recipeId));

        if ("ARCHIVED".equals(target.status()) || target.version() != request.expectedVersion()) {
            throw AdminDomainException.moderationConflict();
        }
        if (!"PUBLISHED".equals(target.status())) {
            throw AdminDomainException.invalidRecipeTransition(
                    "Công thức đang ở trạng thái " + target.status() + ", chỉ có thể lưu trữ công thức PUBLISHED.");
        }
        if (!repository.archivePublishedRecipe(recipeId, request.expectedVersion())) {
            throw AdminDomainException.moderationConflict();
        }

        String cleanReason = normalizeArchiveReason(request.reason());
        List<Long> rejectedRevisionIds = repository.rejectPendingRevisionsForRecipe(recipeId);
        for (Long revId : rejectedRevisionIds) {
            repository.insertStatusHistory(recipeId, revId, "PENDING", "REJECTED", actorId, cleanReason);
        }
        reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.RECIPE, recipeId, "RESOLVED", actorId);
        repository.insertStatusHistory(recipeId, null, "PUBLISHED", "ARCHIVED", actorId, cleanReason);
        searchIndexFacade.reindex(recipeId);

        Map<String, Object> auditDetails = new LinkedHashMap<>();
        auditDetails.put("beforeStatus", "PUBLISHED");
        auditDetails.put("afterStatus", "ARCHIVED");
        auditDetails.put("reason", cleanReason);
        auditWriter.write("RECIPE_ARCHIVED", actorId, TARGET_RECIPE, recipeId, auditDetails);

        eventPublisher.publishEvent(new RecipeArchivedEvent(recipeId));
        return new ModerationResultDto(recipeId, "ARCHIVED", target.version() + 1, Instant.now());
    }

    @Transactional(readOnly = true)
    public RecipeModerationDetailDto getDetail(long recipeId, long actorId) {
        return repository.findModerationDetail(recipeId, actorId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy công thức với ID: " + recipeId));
    }

    @Transactional
    public ModerationResultDto approveRecipe(long recipeId, long actorId, ApproveRecipeRequest request) {
        RecipeModerationTarget target = loadAndVerifyAuthorNotSelf(recipeId, actorId);

        if (isModeratingPendingRevision(target, request.revisionId())) {
            long revId = target.pendingRevisionId();
            int expectedRevVer = request.expectedRevisionVersion() != null
                    ? request.expectedRevisionVersion()
                    : target.pendingRevisionVersion();
            if (target.version() != request.expectedVersion()
                    || target.pendingRevisionVersion() != expectedRevVer) {
                throw AdminDomainException.moderationConflict();
            }
            RevisionApprovalOutcome outcome = repository.approvePendingRevision(
                    recipeId, request.expectedVersion(), revId, expectedRevVer, target.pendingRevisionContentJson());
            if (!outcome.updated()) {
                throw AdminDomainException.moderationConflict();
            }
            repository.insertStatusHistory(recipeId, revId, "PENDING", "APPROVED", actorId, null);
            searchIndexFacade.reindex(recipeId);

            Map<String, Object> auditDetails = new LinkedHashMap<>();
            auditDetails.put("beforeStatus", "PENDING");
            auditDetails.put("afterStatus", "PUBLISHED");
            auditDetails.put("revisionId", revId);
            auditWriter.write("RECIPE_APPROVED", actorId, TARGET_RECIPE, recipeId, auditDetails);

            eventPublisher.publishEvent(new RecipeRevisionApprovedEvent(recipeId, outcome.ingredientsOrServingsChanged()));
            return new ModerationResultDto(recipeId, "PUBLISHED", target.version() + 1, Instant.now());
        }

        verifyPendingRecipeStateAndVersion(target, request.expectedVersion());
        if (!repository.transitionPendingRecipe(recipeId, request.expectedVersion(), "PUBLISHED")) {
            throw AdminDomainException.moderationConflict();
        }
        repository.insertStatusHistory(recipeId, null, "PENDING", "PUBLISHED", actorId, null);
        searchIndexFacade.reindex(recipeId);

        Map<String, Object> auditDetails = new LinkedHashMap<>();
        auditDetails.put("beforeStatus", "PENDING");
        auditDetails.put("afterStatus", "PUBLISHED");
        auditDetails.put("revisionId", null);
        auditWriter.write("RECIPE_APPROVED", actorId, TARGET_RECIPE, recipeId, auditDetails);

        eventPublisher.publishEvent(new RecipePublishedEvent(recipeId));
        return new ModerationResultDto(recipeId, "PUBLISHED", target.version() + 1, Instant.now());
    }

    @Transactional
    public ModerationResultDto rejectRecipe(long recipeId, long actorId, RejectRecipeRequest request) {
        if (request.reasonCategory() == null) {
            throw AdminDomainException.validationError("Vui lòng chọn lý do từ chối công thức.");
        }
        RecipeModerationTarget target = loadAndVerifyAuthorNotSelf(recipeId, actorId);
        String formattedMessage = formatRejectionMessage(request.reasonCategory(), request.notes());

        if (isModeratingPendingRevision(target, request.revisionId())) {
            long revId = target.pendingRevisionId();
            int expectedRevVer = request.expectedRevisionVersion() != null
                    ? request.expectedRevisionVersion()
                    : target.pendingRevisionVersion();
            if (target.version() != request.expectedVersion()
                    || target.pendingRevisionVersion() != expectedRevVer
                    || !repository.transitionPendingRevision(recipeId, revId, expectedRevVer, "REJECTED")) {
                throw AdminDomainException.moderationConflict();
            }
            repository.insertStatusHistory(recipeId, revId, "PENDING", "REJECTED", actorId, formattedMessage);
            writeRejectionAudit(recipeId, actorId, request.reasonCategory(), formattedMessage, revId);
            return new ModerationResultDto(recipeId, "REJECTED", target.version(), Instant.now());
        }

        verifyPendingRecipeStateAndVersion(target, request.expectedVersion());
        if (!repository.transitionPendingRecipe(recipeId, request.expectedVersion(), "REJECTED")) {
            throw AdminDomainException.moderationConflict();
        }
        repository.insertStatusHistory(recipeId, null, "PENDING", "REJECTED", actorId, formattedMessage);
        writeRejectionAudit(recipeId, actorId, request.reasonCategory(), formattedMessage, null);
        return new ModerationResultDto(recipeId, "REJECTED", target.version() + 1, Instant.now());
    }

    @Transactional
    public ModerationResultDto requestRevision(long recipeId, long actorId, RequestRevisionRequest request) {
        if (request.message() == null || request.message().trim().length() < 10) {
            throw AdminDomainException.validationError("Hướng dẫn chỉnh sửa phải có ít nhất 10 ký tự.");
        }
        String cleanMessage = truncate(request.message().trim(), MAX_HISTORY_MESSAGE_LENGTH);
        RecipeModerationTarget target = loadAndVerifyAuthorNotSelf(recipeId, actorId);

        if (isModeratingPendingRevision(target, request.revisionId())) {
            long revId = target.pendingRevisionId();
            int expectedRevVer = request.expectedRevisionVersion() != null
                    ? request.expectedRevisionVersion()
                    : target.pendingRevisionVersion();
            if (target.version() != request.expectedVersion()
                    || target.pendingRevisionVersion() != expectedRevVer
                    || !repository.transitionPendingRevision(recipeId, revId, expectedRevVer, "REVISION_REQUESTED")) {
                throw AdminDomainException.moderationConflict();
            }
            repository.insertStatusHistory(recipeId, revId, "PENDING", "REVISION_REQUESTED", actorId, cleanMessage);
            writeRevisionRequestedAudit(recipeId, actorId, cleanMessage, revId);
            return new ModerationResultDto(recipeId, "REVISION_REQUESTED", target.version(), Instant.now());
        }

        verifyPendingRecipeStateAndVersion(target, request.expectedVersion());
        if (!repository.transitionPendingRecipe(recipeId, request.expectedVersion(), "REVISION_REQUESTED")) {
            throw AdminDomainException.moderationConflict();
        }
        repository.insertStatusHistory(recipeId, null, "PENDING", "REVISION_REQUESTED", actorId, cleanMessage);
        writeRevisionRequestedAudit(recipeId, actorId, cleanMessage, null);
        return new ModerationResultDto(recipeId, "REVISION_REQUESTED", target.version() + 1, Instant.now());
    }

    @Transactional
    public BulkModerationResultDto bulkModerate(long actorId, BulkModerationRequest request) {
        if (request.items() == null || request.items().isEmpty() || request.items().size() > 20) {
            throw AdminDomainException.validationError("Chỉ hỗ trợ xử lý hàng loạt từ 1 đến tối đa 20 công thức.");
        }
        if (request.action() == BulkModerationAction.REJECT && request.reasonCategory() == null) {
            throw AdminDomainException.validationError("Vui lòng chọn lý do từ chối khi từ chối hàng loạt.");
        }

        List<ModerationResultDto> results = new ArrayList<>(request.items().size());
        for (BulkRecipeVersionItem item : request.items()) {
            if (request.action() == BulkModerationAction.APPROVE) {
                results.add(approveRecipe(
                        item.recipeId(), actorId, new ApproveRecipeRequest(item.expectedVersion(), null, null)));
            } else {
                results.add(rejectRecipe(
                        item.recipeId(),
                        actorId,
                        new RejectRecipeRequest(
                                item.expectedVersion(), null, null, request.reasonCategory(), request.notes())));
            }
        }
        return new BulkModerationResultDto(results.size(), results);
    }

    private RecipeModerationTarget loadAndVerifyAuthorNotSelf(long recipeId, long actorId) {
        RecipeModerationTarget target = repository.findTargetState(recipeId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy công thức với ID: " + recipeId));
        if (target.authorId() != null && target.authorId().equals(actorId)) {
            throw AdminDomainException.selfModerationForbidden();
        }
        return target;
    }

    private static boolean isModeratingPendingRevision(RecipeModerationTarget target, Long requestedRevisionId) {
        if (target.pendingRevisionId() != null && "PUBLISHED".equals(target.status())) {
            if (requestedRevisionId != null && !requestedRevisionId.equals(target.pendingRevisionId())) {
                throw AdminDomainException.moderationConflict();
            }
            return true;
        }
        if (requestedRevisionId != null) {
            throw AdminDomainException.moderationConflict();
        }
        return false;
    }

    private static void verifyPendingRecipeStateAndVersion(RecipeModerationTarget target, int expectedVersion) {
        if (!"PENDING".equals(target.status())) {
            if (target.version() != expectedVersion) {
                throw AdminDomainException.moderationConflict();
            }
            throw AdminDomainException.invalidRecipeTransition(
                    "Công thức đang ở trạng thái " + target.status() + ", chỉ có thể kiểm duyệt công thức PENDING.");
        }
        if (target.version() != expectedVersion) {
            throw AdminDomainException.moderationConflict();
        }
    }

    private void writeRejectionAudit(
            long recipeId, long actorId, RejectionReasonCategory category, String message, Long revisionId) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("beforeStatus", "PENDING");
        details.put("afterStatus", "REJECTED");
        details.put("reasonCategory", category.name());
        details.put("message", message);
        if (revisionId != null) {
            details.put("revisionId", revisionId);
        }
        auditWriter.write("RECIPE_REJECTED", actorId, TARGET_RECIPE, recipeId, details);
    }

    private void writeRevisionRequestedAudit(long recipeId, long actorId, String message, Long revisionId) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("beforeStatus", "PENDING");
        details.put("afterStatus", "REVISION_REQUESTED");
        details.put("message", message);
        if (revisionId != null) {
            details.put("revisionId", revisionId);
        }
        auditWriter.write("RECIPE_REVISION_REQUESTED", actorId, TARGET_RECIPE, recipeId, details);
    }

    private static String formatRejectionMessage(RejectionReasonCategory category, String notes) {
        String prefix = "[" + category.labelVi() + "]";
        if (notes == null || notes.isBlank()) {
            return prefix;
        }
        return truncate(prefix + " " + notes.trim(), MAX_HISTORY_MESSAGE_LENGTH);
    }

    private static String normalizeArchiveReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return DEFAULT_ARCHIVE_REASON;
        }
        return truncate(reason.trim(), 500);
    }

    private static String truncate(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
