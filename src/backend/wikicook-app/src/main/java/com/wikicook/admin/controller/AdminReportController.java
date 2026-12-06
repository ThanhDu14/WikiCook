package com.wikicook.admin.controller;

import com.wikicook.admin.domain.ReportTargetType;
import com.wikicook.admin.dto.ReportDetailDto;
import com.wikicook.admin.dto.ReportQueuePageDto;
import com.wikicook.admin.dto.ReportResolutionResultDto;
import com.wikicook.admin.dto.ResolveReportRequest;
import com.wikicook.admin.service.ReportModerationService;
import com.wikicook.common.security.CurrentAccount;
import com.wikicook.common.security.ModeratorOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for open community report queue and target-level resolution ({@code US2}, {@code AD05}–{@code AD06}).
 */
@RestController
@RequestMapping("/api/v1/admin/reports")
@ModeratorOnly
@Tag(name = "Reports", description = "Community report resolution queue")
public class AdminReportController {

    private final ReportModerationService reportModerationService;
    private final CurrentAccount currentAccount;

    public AdminReportController(
            ReportModerationService reportModerationService,
            CurrentAccount currentAccount) {
        this.reportModerationService = reportModerationService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy hàng đợi báo cáo vi phạm đang mở (AD05)")
    @GetMapping
    public ReportQueuePageDto listOpenReports(
            @RequestParam(required = false) ReportTargetType targetType,
            @RequestParam(required = false) @Pattern(regexp = "SPAM|OFFENSIVE|COPYRIGHT|UNSAFE|OTHER") String reason,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return reportModerationService.listOpenReports(
                currentAccount.role(), targetType, reason, page, size);
    }

    @Operation(summary = "Xem hồ sơ chi tiết báo cáo vi phạm (AD06)")
    @GetMapping("/{reportId}")
    public ReportDetailDto getReportDetail(@PathVariable long reportId) {
        return reportModerationService.getReportDetail(reportId, currentAccount.role());
    }

    @Operation(summary = "Xử lý hoặc bỏ qua báo cáo vi phạm theo lô đối tượng đích (AD06)")
    @PostMapping("/{reportId}/resolve")
    public ReportResolutionResultDto resolveReport(
            @PathVariable long reportId,
            @Valid @RequestBody ResolveReportRequest request) {
        return reportModerationService.resolveReport(
                reportId, currentAccount.id(), currentAccount.role(), request);
    }
}
