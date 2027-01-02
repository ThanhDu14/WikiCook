package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.wikicook.review.api.CommunityModerationFacade.ReviewSnapshot;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class ReportModerationServiceTest {

    @Mock
    private AdminReportQueryRepository reportQueryRepository;

    @Mock
    private AdminRecipeModerationRepository recipeModerationRepository;

    @Mock
    private ModerationActionRepository moderationActionRepository;

    @Mock
    private CommunityModerationFacade communityModerationFacade;

    @Mock
    private AccountAdminFacade accountAdminFacade;

    @Mock
    private AuditWriter auditWriter;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ReportModerationService service;

    @BeforeEach
    void setUp() {
        service = new ReportModerationService(
                reportQueryRepository,
                recipeModerationRepository,
                moderationActionRepository,
                communityModerationFacade,
                accountAdminFacade,
                auditWriter,
                eventPublisher);
    }

    private static ReportTargetRecord reviewReport(
            long reportId, long reviewId, Long authorId, String subjectRole, String visibility, long openCount) {
        return new ReportTargetRecord(
                reportId,
                ReportTargetType.REVIEW,
                reviewId,
                "OPEN",
                "OFFENSIVE",
                "Chi tiết báo cáo",
                "Người báo cáo",
                Instant.now(),
                openCount,
                openCount >= 10 || "HIDDEN".equals(visibility),
                authorId,
                "Tác giả",
                subjectRole,
                105L,
                "Phở bò",
                (short) 1,
                "Bình luận vi phạm",
                null,
                visibility);
    }

    @Test
    @DisplayName("listOpenReports passes callerIsAdmin flag so Moderator hides Staff targets while Admin sees all")
    void listOpenReportsRespectsCallerRole() {
        ReportQueueItemDto item = new ReportQueueItemDto(
                311L, ReportTargetType.REVIEW, 11L, "Bình luận...", "OFFENSIVE",
                "Thành viên A", Instant.now(), 10L, true);
        when(reportQueryRepository.findOpenReportQueue(ReportTargetType.REVIEW, null, false, 0, 20))
                .thenReturn(List.of(item));
        when(reportQueryRepository.countOpenReportQueue(ReportTargetType.REVIEW, null, false))
                .thenReturn(1L);

        ReportQueuePageDto page = service.listOpenReports(Role.MODERATOR, ReportTargetType.REVIEW, null, 0, 20);
        assertThat(page.items()).containsExactly(item);
        assertThat(page.totalElements()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Edge Case 8: Moderator viewing or resolving report targeting Staff throws 403 STAFF_REPORT_RESTRICTED")
    void staffTargetShieldBlocksModeratorAndAllowsAdministrator() {
        ReportTargetRecord staffTarget = reviewReport(311L, 11L, 50L, "MODERATOR", "VISIBLE", 1L);
        when(reportQueryRepository.findReportRecordById(311L)).thenReturn(Optional.of(staffTarget));

        assertThatThrownBy(() -> service.getReportDetail(311L, Role.MODERATOR))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.STAFF_REPORT_RESTRICTED);

        assertThatThrownBy(() -> service.resolveReport(
                311L, 10L, Role.MODERATOR, new ResolveReportRequest(ReportResolutionType.DISMISS, "OK", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.STAFF_REPORT_RESTRICTED);

        // Administrator CAN view detail of Staff report
        when(reportQueryRepository.loadSubjectViolationSummary(50L))
                .thenReturn(new SubjectViolationSummaryDto(0L, 0L, 1L));
        ReportDetailDto adminDetail = service.getReportDetail(311L, Role.ADMINISTRATOR);
        assertThat(adminDetail.reportId()).isEqualTo(311L);
        assertThat(adminDetail.targetContext()).isInstanceOf(ReportedTargetContextDto.class);
    }

    @Test
    @DisplayName("HIDE_CONTENT on review hides via CommunityModerationFacade, batch-closes OPEN reports and writes ModerationAction")
    void hideContentOnReviewDelegatesToFacadeAndBatchCloses() {
        ReportTargetRecord record = reviewReport(311L, 11L, 200L, "MEMBER", "VISIBLE", 3L);
        when(reportQueryRepository.findReportRecordById(311L)).thenReturn(Optional.of(record));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.REVIEW, 11L, "RESOLVED", 10L))
                .thenReturn(3);

        ReportResolutionResultDto result = service.resolveReport(
                311L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Ngôn từ xúc phạm", null));

        assertThat(result.reportStatus()).isEqualTo("RESOLVED");
        assertThat(result.batchResolvedCount()).isEqualTo(3);
        verify(communityModerationFacade).hideReview(11L);

        ArgumentCaptor<ModerationAction> actionCaptor = ArgumentCaptor.forClass(ModerationAction.class);
        verify(moderationActionRepository).save(actionCaptor.capture());
        assertThat(actionCaptor.getValue().getAction()).isEqualTo(ModerationActionType.HIDE);
        assertThat(actionCaptor.getValue().getReviewId()).isEqualTo(11L);
        assertThat(actionCaptor.getValue().getTargetUserId()).isNull();
        verify(auditWriter).write(eq("REPORT_RESOLVED"), eq(10L), eq("REVIEW"), eq(11L), any());
    }

    @Test
    @DisplayName("DELETE_CONTENT on review records DELETE ModerationAction on targetUserId BEFORE hard-deleting review")
    void deleteContentRecordsUserModerationActionBeforeHardDeletingReview() {
        ReportTargetRecord record = reviewReport(311L, 11L, 200L, "MEMBER", "HIDDEN", 4L);
        when(reportQueryRepository.findReportRecordById(311L)).thenReturn(Optional.of(record));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.REVIEW, 11L, "RESOLVED", 10L))
                .thenReturn(4);

        service.resolveReport(
                311L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.DELETE_CONTENT, "Spam độc hại nghiêm trọng", null));

        InOrder inOrder = inOrder(moderationActionRepository, communityModerationFacade);
        ArgumentCaptor<ModerationAction> actionCaptor = ArgumentCaptor.forClass(ModerationAction.class);
        inOrder.verify(moderationActionRepository).save(actionCaptor.capture());
        inOrder.verify(communityModerationFacade).deleteReviewByModeration(11L);

        assertThat(actionCaptor.getValue().getAction()).isEqualTo(ModerationActionType.DELETE);
        assertThat(actionCaptor.getValue().getTargetUserId()).isEqualTo(200L);
        assertThat(actionCaptor.getValue().getReviewId()).isNull();
    }

    @Test
    @DisplayName("HIDE_CONTENT on recipe transitions PUBLISHED -> ARCHIVED and fires RecipeArchivedEvent")
    void hideContentOnRecipeArchivesAndFiresEvent() {
        ReportTargetRecord recipeRecord = new ReportTargetRecord(
                312L, ReportTargetType.RECIPE, 105L, "OPEN", "COPYRIGHT", "Đạo văn", "Người báo",
                Instant.now(), 2L, false, 200L, "Tác giả", "CONTRIBUTOR",
                105L, "Phở bò", null, "Mô tả", null, "PUBLISHED");
        when(reportQueryRepository.findReportRecordById(312L)).thenReturn(Optional.of(recipeRecord));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.RECIPE, 105L, "RESOLVED", 10L))
                .thenReturn(2);
        when(recipeModerationRepository.archivePublishedRecipe(105L)).thenReturn(true);

        service.resolveReport(
                312L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Vi phạm bản quyền hình ảnh", null));

        verify(recipeModerationRepository).insertStatusHistory(
                105L, null, "PUBLISHED", "ARCHIVED", 10L, "Vi phạm bản quyền hình ảnh");
        verify(eventPublisher).publishEvent(new RecipeArchivedEvent(105L));
        verify(auditWriter).write(eq("RECIPE_ARCHIVED"), eq(10L), eq("RECIPE"), eq(105L), any());
    }

    @Test
    @DisplayName("WARN_USER and SUSPEND_USER record warning or delegate 1..30 day suspension to AccountAdminFacade")
    void warnAndSuspendUserActions() {
        ReportTargetRecord userReport = new ReportTargetRecord(
                313L, ReportTargetType.USER, 200L, "OPEN", "SPAM", "Spam", "Người báo",
                Instant.now(), 1L, false, 200L, "User X", "MEMBER",
                null, null, null, null, null, "ACTIVE");
        when(reportQueryRepository.findReportRecordById(313L)).thenReturn(Optional.of(userReport));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.USER, 200L, "RESOLVED", 10L))
                .thenReturn(1);

        service.resolveReport(
                313L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.WARN_USER, "Cảnh cáo lần 1 vì spam", null));
        verify(moderationActionRepository).save(any(ModerationAction.class));

        service.resolveReport(
                313L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.SUSPEND_USER, "Đình chỉ 7 ngày do tái phạm", 7));
        verify(accountAdminFacade).suspend(eq(10L), eq(200L), eq("Đình chỉ 7 ngày do tái phạm"), any(Instant.class));
    }

    @Test
    @DisplayName("FR-020 / Edge Case 12: DISMISS on auto-quarantined HIDDEN review restores VISIBLE and logs CONTENT_RESTORED")
    void dismissOnHiddenReviewRestoresVisibilityAndWritesContentRestoredAudit() {
        ReportTargetRecord quarantined = reviewReport(315L, 11L, 200L, "MEMBER", "HIDDEN", 10L);
        when(reportQueryRepository.findReportRecordById(315L)).thenReturn(Optional.of(quarantined));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.REVIEW, 11L, "DISMISSED", 10L))
                .thenReturn(10);
        when(communityModerationFacade.findReviewSnapshot(11L)).thenReturn(Optional.of(
                new ReviewSnapshot(11L, 105L, 200L, (short) 5, "Tốt", null, "HIDDEN", Instant.now())));

        ReportResolutionResultDto result = service.resolveReport(
                315L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.DISMISS, "Báo cáo sai sự thật", null));

        assertThat(result.reportStatus()).isEqualTo("DISMISSED");
        assertThat(result.batchResolvedCount()).isEqualTo(10);
        verify(communityModerationFacade).restoreReview(11L);
        verify(auditWriter).write(
                eq("CONTENT_RESTORED"), eq(10L), eq("REVIEW"), eq(11L), eq(Map.of("dismissedReportCount", 10)));
        verify(auditWriter).write(
                eq("REPORT_DISMISSED"), eq(10L), eq("REVIEW"), eq(11L),
                eq(Map.of("dismissedReportCount", 10, "restoredVisibility", true)));
    }

    @Test
    @DisplayName("Returns 409 MODERATION_CONFLICT when report is already handled or concurrent batch update returns 0")
    void conflictWhenAlreadyHandledOrZeroRowsUpdated() {
        ReportTargetRecord closed = new ReportTargetRecord(
                316L, ReportTargetType.REVIEW, 11L, "RESOLVED", "SPAM", null, "A",
                Instant.now(), 0L, false, 200L, "B", "MEMBER",
                105L, "Món", (short) 3, "Text", null, "HIDDEN");
        when(reportQueryRepository.findReportRecordById(316L)).thenReturn(Optional.of(closed));

        assertThatThrownBy(() -> service.resolveReport(
                316L, 10L, Role.MODERATOR, new ResolveReportRequest(ReportResolutionType.DISMISS, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        ReportTargetRecord race = reviewReport(317L, 12L, 200L, "MEMBER", "VISIBLE", 1L);
        when(reportQueryRepository.findReportRecordById(317L)).thenReturn(Optional.of(race));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.REVIEW, 12L, "DISMISSED", 10L))
                .thenReturn(0);

        assertThatThrownBy(() -> service.resolveReport(
                317L, 10L, Role.MODERATOR, new ResolveReportRequest(ReportResolutionType.DISMISS, null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        verify(communityModerationFacade, never()).restoreReview(anyLong());
        verify(auditWriter, never()).write(anyString(), anyLong(), anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("Covers COOKSNAP hide/delete/dismiss restoration and action parameter validations")
    void coversCooksnapBranchesAndValidationGuards() {
        ReportTargetRecord csRecord = new ReportTargetRecord(
                320L, ReportTargetType.COOKSNAP, 55L, "OPEN", "UNSAFE", "Ảnh lỗi", "Người báo",
                Instant.now(), 10L, true, 200L, "User Y", "MEMBER",
                105L, "Phở", null, "Caption", "/api/v1/media/cooksnaps/cs_55.webp", "HIDDEN");
        when(reportQueryRepository.findReportRecordById(320L)).thenReturn(Optional.of(csRecord));
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.COOKSNAP, 55L, "RESOLVED", 10L))
                .thenReturn(10);
        when(reportQueryRepository.batchCloseOpenReportsForTarget(ReportTargetType.COOKSNAP, 55L, "DISMISSED", 10L))
                .thenReturn(10);

        service.resolveReport(
                320L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Ẩn ảnh", null));
        verify(communityModerationFacade).hideCooksnap(55L);

        service.resolveReport(
                320L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.DELETE_CONTENT, "Xóa ảnh", null));
        verify(communityModerationFacade).deleteCooksnapByModeration(55L);

        when(communityModerationFacade.findCooksnapSnapshot(55L)).thenReturn(Optional.of(
                new CommunityModerationFacade.CooksnapSnapshot(
                        55L, 105L, 11L, 200L, "cs_55.webp", "Caption", "HIDDEN", Instant.now())));
        service.resolveReport(
                320L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.DISMISS, "Ảnh hợp lệ", null));
        verify(communityModerationFacade).restoreCooksnap(55L);

        // Validation guards: HIDE_CONTENT on USER, blank WARN reason, invalid SUSPEND days
        ReportTargetRecord userReport = new ReportTargetRecord(
                321L, ReportTargetType.USER, 200L, "OPEN", "SPAM", null, "A",
                Instant.now(), 1L, false, 200L, "User Y", "MEMBER",
                null, null, null, null, null, "ACTIVE");
        when(reportQueryRepository.findReportRecordById(321L)).thenReturn(Optional.of(userReport));

        assertThatThrownBy(() -> service.resolveReport(
                321L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.HIDE_CONTENT, "Sai", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        assertThatThrownBy(() -> service.resolveReport(
                321L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.WARN_USER, "   ", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        assertThatThrownBy(() -> service.resolveReport(
                321L, 10L, Role.MODERATOR,
                new ResolveReportRequest(ReportResolutionType.SUSPEND_USER, "Lý do", 31)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(reportQueryRepository.findReportRecordById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getReportDetail(404L, Role.MODERATOR))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);
    }

    @Test
    @DisplayName("Administrator resolving report targeting own content or own account throws 403 SELF_MODERATION_FORBIDDEN")
    void administratorCannotSelfResolveReportTargetingOwnContentOrAccount() {
        long adminId = 99L;
        ReportTargetRecord ownRecipeReport = new ReportTargetRecord(
                401L, ReportTargetType.RECIPE, 501L, "OPEN", "SPAM", "Báo cáo bài của admin", "Người báo",
                Instant.now(), 1L, false, adminId, "Quản trị viên", "ADMINISTRATOR",
                501L, "Món của Admin", null, "Mô tả", null, "PUBLISHED");
        ReportTargetRecord ownAccountReport = new ReportTargetRecord(
                402L, ReportTargetType.USER, adminId, "OPEN", "OTHER", "Báo cáo tài khoản admin", "Người báo",
                Instant.now(), 1L, false, adminId, "Quản trị viên", "ADMINISTRATOR",
                null, null, null, null, null, "ACTIVE");

        when(reportQueryRepository.findReportRecordById(401L)).thenReturn(Optional.of(ownRecipeReport));
        when(reportQueryRepository.findReportRecordById(402L)).thenReturn(Optional.of(ownAccountReport));

        assertThatThrownBy(() -> service.resolveReport(
                401L, adminId, Role.ADMINISTRATOR,
                new ResolveReportRequest(ReportResolutionType.DISMISS, "Tự bỏ qua", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.SELF_MODERATION_FORBIDDEN);

        assertThatThrownBy(() -> service.resolveReport(
                402L, adminId, Role.ADMINISTRATOR,
                new ResolveReportRequest(ReportResolutionType.DISMISS, "Tự bỏ qua", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.SELF_MODERATION_FORBIDDEN);

        verify(reportQueryRepository, never()).batchCloseOpenReportsForTarget(any(), anyLong(), anyString(), anyLong());
        verify(moderationActionRepository, never()).save(any());
        verify(auditWriter, never()).write(anyString(), any(), anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("Moderator viewing or resolving report filed by Staff throws 403 STAFF_REPORT_RESTRICTED while Administrator can resolve")
    void staffReporterShieldBlocksModeratorAndAllowsAdministrator() {
        ReportTargetRecord staffFiledCooksnapReport = new ReportTargetRecord(
                403L, ReportTargetType.COOKSNAP, 601L, "OPEN", "UNSAFE", "Moderator báo cáo ảnh", "Mod A",
                Instant.now(), 1L, false, 200L, "Member B", "MEMBER",
                105L, "Phở bò", null, "Cooksnap", "/api/v1/media/cooksnaps/x.webp", "VISIBLE", true);
        when(reportQueryRepository.findReportRecordById(403L)).thenReturn(Optional.of(staffFiledCooksnapReport));

        assertThatThrownBy(() -> service.getReportDetail(403L, Role.MODERATOR))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.STAFF_REPORT_RESTRICTED);

        assertThatThrownBy(() -> service.resolveReport(
                403L, 10L, Role.MODERATOR, new ResolveReportRequest(ReportResolutionType.DISMISS, "OK", null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.STAFF_REPORT_RESTRICTED);

        when(reportQueryRepository.loadSubjectViolationSummary(200L))
                .thenReturn(new SubjectViolationSummaryDto(0L, 0L, 1L));
        ReportDetailDto adminDetail = service.getReportDetail(403L, Role.ADMINISTRATOR);
        assertThat(adminDetail.reportId()).isEqualTo(403L);
    }
}
