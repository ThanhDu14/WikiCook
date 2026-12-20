package com.wikicook.admin.controller;

import com.wikicook.admin.dto.DashboardMetricsDto;
import com.wikicook.admin.service.AdminDashboardService;
import com.wikicook.common.security.CurrentAccount;
import com.wikicook.common.security.ModeratorOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operational dashboard KPI endpoint ({@code US6}, {@code AD01-Dashboard}).
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@ModeratorOnly
@Tag(name = "Dashboard & Audit", description = "Operational KPI metrics for Moderators and Administrators")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;
    private final CurrentAccount currentAccount;

    public AdminDashboardController(
            AdminDashboardService dashboardService,
            CurrentAccount currentAccount) {
        this.dashboardService = dashboardService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy số liệu thống kê tổng quan hệ thống (AD01)")
    @GetMapping
    public DashboardMetricsDto getDashboardMetrics() {
        return dashboardService.getMetrics(currentAccount.role());
    }
}
