package com.wikicook.admin.service;

import com.wikicook.admin.domain.ModerationAction;
import com.wikicook.admin.domain.ModerationActionType;
import com.wikicook.admin.domain.ReportResolutionType;
import com.wikicook.admin.domain.ReportTargetType;
import com.wikicook.admin.dto.ReportDetailDto;
import com.wikicook.admin.dto.ReportDetailDto.ReportedTargetContextDto;
import com.wikicook.admin.dto.ReportDetailDto.SubjectViolationSummaryDto;
import com.wikicook.admin.dto.ReportQueueItemDto;
import com.wikicook.admin.dto.ReportQueuePageDto;
import com.wikicook.admin.dto.ReportResolutionResultDto;
import com.wikicook.admin.dto.ResolveReportRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminRecipeModerationRepository;
import com.wikicook.admin.repository.AdminReportQueryRepository;
import com.wikicook.admin.repository.AdminReportQueryRepository.ReportTargetRecord;
import com.wikicook.admin.repository.ModerationActionRepository;
import com.wikicook.auth.api.AccountAdminFacade;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.common.event.RecipeArchivedEvent;
import com.wikicook.common.security.Role;
import com.wikicook.review.api.CommunityModerationFacade;
import com.wikicook.review.api.CommunityModerationFacade.CooksnapSnapshot;
import com.wikicook.review.api.CommunityModerationFacade.ReviewSnapshot;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Community report triage and batch target resolution service ({@code US2}, {@code UC-100-02}, {@code AD05}–{@code AD06}).
 *
 * <p>Enforces Staff conflict-of-interest shielding ({@code Edge Case 8}), target-level concurrency protection
 * ({@code 409 MODERATION_CONFLICT}), review/Cooksnap visibility & lock-free rating recalculation via
 * {@link CommunityModerationFacade} ({@code UC-070-08}), and account suspensions via {@link AccountAdminFacade}.
 */
@Service
public class ReportModerationService {

    private final AdminReportQueryRepository reportQueryRepository;
    private final AdminRecipeModerationRepository recipeModerationRepository;
    private final ModerationActionRepository moderationActionRepository;
    private final CommunityModerationFacade communityModerationFacade;
    private final AccountAdminFacade accountAdminFacade;
    private final AuditWriter auditWriter;
    private final ApplicationEventPublisher eventPublisher;

    public ReportModerationService(
            AdminReportQueryRepository reportQueryRepository,
            AdminRecipeModerationRepository recipeModerationRepository,
            ModerationActionRepository moderationActionRepository,
            CommunityModerationFacade communityModerationFacade,
            AccountAdminFacade accountAdminFacade,
            AuditWriter auditWriter,
            ApplicationEventPublisher eventPublisher) {
        this.reportQueryRepository = reportQueryRepository;
        this.recipeModerationRepository = recipeModerationRepository;
        this.moderationActionRepository = moderationActionRepository;
        this.communityModerationFacade = communityModerationFacade;
        this.accountAdminFacade = accountAdminFacade;
        this.auditWriter = auditWriter;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public ReportQueuePageDto listOpenReports(
            Role callerRole, ReportTargetType targetType, String reason, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        boolean callerIsAdmin = callerRole == Role.ADMINISTRATOR;
        List<ReportQueueItemDto> items = reportQueryRepository.findOpenReportQueue(
                targetType, reason, callerIsAdmin, safePage, safeSize);
        long total = reportQueryRepository.countOpenReportQueue(targetType, reason, callerIsAdmin);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new ReportQueuePageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional(readOnly = true)
    public ReportDetailDto getReportDetail(long reportId, Role callerRole) {
        ReportTargetRecord record = loadAndVerifyStaffShield(reportId, callerRole);
        SubjectViolationSummaryDto subjectHistory =
                reportQueryRepository.loadSubjectViolationSummary(record.subjectUserId());

        ReportedTargetContextDto context = new ReportedTargetContextDto(
                record.subjectUserId(),
                record.subjectDisplayName(),
                record.contextRecipeId(),
                record.contextRecipeTitle(),
                record.rating(),
                record.contentText(),
                record.mediaUrl(),
                record.currentVisibility());

        return new ReportDetailDto(
                record.reportId(),
                record.targetType(),
                record.targetId(),
                record.reportStatus(),
                record.reason(),
                record.reporterDetails(),
                record.reporterDisplayName(),
                record.createdAt(),
                record.openReportCount(),
                record.autoQuarantined(),
                context,
                subjectHistory);
    }

    @Transactional
    public ReportResolutionResultDto resolveReport(
            long reportId, long actorId, Role callerRole, ResolveReportRequest request) {
        if (request == null || request.action() == null) {
            throw AdminDomainException.validationError("Vui lòng chọn hành động xử lý báo cáo.");
        }

        ReportTargetRecord record = loadAndVerifyStaffShield(reportId, callerRole);
        if (record.subjectUserId() != null && record.subjectUserId().equals(actorId)) {
            throw new AdminDomainException(
                    AdminErrorCode.SELF_MODERATION_FORBIDDEN,
                    "Không được phép tự xử lý báo cáo vi phạm nhắm vào nội dung hoặc tài khoản của chính mình.");
        }
        if (!"OPEN".equals(record.reportStatus())) {
            throw AdminDomainException.moderationConflict();
        }

        validateActionParameters(record, request);

        String targetReportStatus = request.action() == ReportResolutionType.DISMISS ? "DISMISSED" : "RESOLVED";
        int batchResolved = reportQueryRepository.batchCloseOpenReportsForTarget(
                record.targetType(), record.targetId(), targetReportStatus, actorId);
        if (batchResolved == 0) {
            throw AdminDomainException.moderationConflict();
        }

        String cleanReason = normalizeReason(request.reason());
        switch (request.action()) {
            case HIDE_CONTENT -> executeHideContent(record, actorId, cleanReason, batchResolved);
            case DELETE_CONTENT -> executeDeleteContent(record, actorId, cleanReason, batchResolved);
            case WARN_USER -> executeWarnUser(record, actorId, cleanReason, batchResolved);
            case SUSPEND_USER -> executeSuspendUser(record, actorId, cleanReason, request.suspensionDays(), batchResolved);
            case DISMISS -> executeDismiss(record, actorId, cleanReason, batchResolved);
        }

        return new ReportResolutionResultDto(
                reportId,
                record.targetType(),
                record.targetId(),
                targetReportStatus,
                batchResolved,
                Instant.now());
    }

    private void executeHideContent(
            ReportTargetRecord record, long actorId, String reason, int batchResolvedCount) {
        switch (record.targetType()) {
            case REVIEW -> {
                communityModerationFacade.hideReview(record.targetId());
                moderationActionRepository.save(ModerationAction.forReview(
                        actorId, record.reportId(), record.targetId(), ModerationActionType.HIDE, reason));
            }
            case COOKSNAP -> {
                communityModerationFacade.hideCooksnap(record.targetId());
                moderationActionRepository.save(ModerationAction.forCooksnap(
                        actorId, record.reportId(), record.targetId(), ModerationActionType.HIDE, reason));
            }
            case RECIPE -> archiveReportedRecipe(record.targetId(), actorId, reason);
            case USER -> throw AdminDomainException.validationError(
                    "Không hỗ trợ hành động ẩn nội dung đối với báo cáo tài khoản.");
        }
        writeReportResolvedAudit(record, actorId, ReportResolutionType.HIDE_CONTENT, batchResolvedCount, reason);
    }

    private void executeDeleteContent(
            ReportTargetRecord record, long actorId, String reason, int batchResolvedCount) {
        switch (record.targetType()) {
            case REVIEW -> {
                // Record user-targeted DELETE action first so infraction history survives ON DELETE CASCADE on reviews
                if (record.subjectUserId() != null) {
                    moderationActionRepository.save(ModerationAction.forTargetUser(
                            actorId, record.reportId(), record.subjectUserId(), ModerationActionType.DELETE, reason));
                }
                communityModerationFacade.deleteReviewByModeration(record.targetId());
            }
            case COOKSNAP -> {
                if (record.subjectUserId() != null) {
                    moderationActionRepository.save(ModerationAction.forTargetUser(
                            actorId, record.reportId(), record.subjectUserId(), ModerationActionType.DELETE, reason));
                }
                communityModerationFacade.deleteCooksnapByModeration(record.targetId());
            }
            case RECIPE -> archiveReportedRecipe(record.targetId(), actorId, reason);
            case USER -> throw AdminDomainException.validationError(
                    "Không hỗ trợ hành động xóa nội dung đối với báo cáo tài khoản.");
        }
        writeReportResolvedAudit(record, actorId, ReportResolutionType.DELETE_CONTENT, batchResolvedCount, reason);
    }

    private void executeWarnUser(
            ReportTargetRecord record, long actorId, String reason, int batchResolvedCount) {
        moderationActionRepository.save(ModerationAction.forTargetUser(
                actorId, record.reportId(), record.subjectUserId(), ModerationActionType.WARN, reason));
        writeReportResolvedAudit(record, actorId, ReportResolutionType.WARN_USER, batchResolvedCount, reason);
    }

    private void executeSuspendUser(
            ReportTargetRecord record, long actorId, String reason, int suspensionDays, int batchResolvedCount) {
        Instant endsAt = Instant.now().plus(Duration.ofDays(suspensionDays));
        accountAdminFacade.suspend(actorId, record.subjectUserId(), reason, endsAt);
        writeReportResolvedAudit(record, actorId, ReportResolutionType.SUSPEND_USER, batchResolvedCount, reason);
    }

    private void executeDismiss(
            ReportTargetRecord record, long actorId, String reason, int batchResolvedCount) {
        boolean restored = false;
        if (record.targetType() == ReportTargetType.REVIEW) {
            boolean isHidden = communityModerationFacade.findReviewSnapshot(record.targetId())
                    .map(ReviewSnapshot::status)
                    .map("HIDDEN"::equals)
                    .orElse("HIDDEN".equals(record.currentVisibility()));
            if (isHidden) {
                communityModerationFacade.restoreReview(record.targetId());
                moderationActionRepository.save(ModerationAction.forReview(
                        actorId, record.reportId(), record.targetId(), ModerationActionType.UNHIDE, reason));
                auditWriter.write(
                        "CONTENT_RESTORED",
                        actorId,
                        "REVIEW",
                        record.targetId(),
                        Map.of("dismissedReportCount", batchResolvedCount));
                restored = true;
            }
        } else if (record.targetType() == ReportTargetType.COOKSNAP) {
            boolean isHidden = communityModerationFacade.findCooksnapSnapshot(record.targetId())
                    .map(CooksnapSnapshot::status)
                    .map("HIDDEN"::equals)
                    .orElse("HIDDEN".equals(record.currentVisibility()));
            if (isHidden) {
                communityModerationFacade.restoreCooksnap(record.targetId());
                moderationActionRepository.save(ModerationAction.forCooksnap(
                        actorId, record.reportId(), record.targetId(), ModerationActionType.UNHIDE, reason));
                auditWriter.write(
                        "CONTENT_RESTORED",
                        actorId,
                        "COOKSNAP",
                        record.targetId(),
                        Map.of("dismissedReportCount", batchResolvedCount));
                restored = true;
            }
        }

        auditWriter.write(
                "REPORT_DISMISSED",
                actorId,
                record.targetType().name(),
                record.targetId(),
                Map.of("dismissedReportCount", batchResolvedCount, "restoredVisibility", restored));
    }

    private void archiveReportedRecipe(long recipeId, long actorId, String reason) {
        if (recipeModerationRepository.archivePublishedRecipe(recipeId)) {
            String msg = reason != null ? reason : "Gỡ bỏ do vi phạm báo cáo cộng đồng";
            recipeModerationRepository.insertStatusHistory(
                    recipeId, null, "PUBLISHED", "ARCHIVED", actorId, msg);
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("beforeStatus", "PUBLISHED");
            details.put("afterStatus", "ARCHIVED");
            details.put("reason", msg);
            auditWriter.write("RECIPE_ARCHIVED", actorId, "RECIPE", recipeId, details);
            eventPublisher.publishEvent(new RecipeArchivedEvent(recipeId));
        }
    }

    private void writeReportResolvedAudit(
            ReportTargetRecord record,
            long actorId,
            ReportResolutionType action,
            int batchResolvedCount,
            String reason) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("resolution", action.name());
        details.put("resolvedReportCount", batchResolvedCount);
        if (reason != null) {
            details.put("reason", reason);
        }
        auditWriter.write("REPORT_RESOLVED", actorId, record.targetType().name(), record.targetId(), details);
    }

    private ReportTargetRecord loadAndVerifyStaffShield(long reportId, Role callerRole) {
        ReportTargetRecord record = reportQueryRepository.findReportRecordById(reportId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy báo cáo với ID: " + reportId));
        if (callerRole != Role.ADMINISTRATOR
                && (isStaffRole(record.subjectRole()) || record.hasStaffReporter())) {
            throw AdminDomainException.staffReportRestricted();
        }
        return record;
    }

    private static void validateActionParameters(ReportTargetRecord record, ResolveReportRequest request) {
        ReportResolutionType action = request.action();
        if ((action == ReportResolutionType.HIDE_CONTENT || action == ReportResolutionType.DELETE_CONTENT)
                && record.targetType() == ReportTargetType.USER) {
            throw AdminDomainException.validationError(
                    "Đối với báo cáo tài khoản người dùng, vui lòng chọn Cảnh cáo, Đình chỉ hoặc Bỏ qua.");
        }
        if (action == ReportResolutionType.WARN_USER) {
            if (record.subjectUserId() == null) {
                throw AdminDomainException.validationError("Tài khoản chủ thể không còn tồn tại để gửi cảnh cáo.");
            }
            if (request.reason() == null || request.reason().isBlank()) {
                throw AdminDomainException.validationError("Vui lòng nhập nội dung nhắc nhở khi cảnh cáo người dùng.");
            }
        }
        if (action == ReportResolutionType.SUSPEND_USER) {
            if (record.subjectUserId() == null) {
                throw AdminDomainException.validationError("Tài khoản chủ thể không còn tồn tại để đình chỉ.");
            }
            if (request.suspensionDays() == null || request.suspensionDays() < 1 || request.suspensionDays() > 30) {
                throw AdminDomainException.validationError("Thời hạn đình chỉ phải từ 1 đến 30 ngày.");
            }
            if (request.reason() == null || request.reason().isBlank()) {
                throw AdminDomainException.validationError("Vui lòng nhập lý do khi đình chỉ tài khoản.");
            }
        }
    }

    private static boolean isStaffRole(String role) {
        return "MODERATOR".equals(role) || "ADMINISTRATOR".equals(role);
    }

    private static String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }
        String trimmed = reason.trim();
        return trimmed.length() <= 500 ? trimmed : trimmed.substring(0, 500);
    }
}
