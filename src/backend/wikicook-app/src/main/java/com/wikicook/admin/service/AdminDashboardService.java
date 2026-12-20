package com.wikicook.admin.service;

import com.wikicook.admin.dto.DashboardMetricsDto;
import com.wikicook.admin.dto.PopularRecipeRowDto;
import com.wikicook.admin.repository.AdminDashboardRepository;
import com.wikicook.admin.repository.AdminDashboardRepository.ScalarKpiSnapshot;
import com.wikicook.admin.repository.AdminReportQueryRepository;
import com.wikicook.common.security.Role;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Operational KPI aggregation service for {@code AD01-Dashboard} ({@code US6}, {@code UC-100-06}).
 */
@Service
public class AdminDashboardService {

    private static final int TOP_POPULAR_LIMIT = 5;

    private final AdminDashboardRepository repository;
    private final AdminReportQueryRepository reportQueryRepository;

    public AdminDashboardService(
            AdminDashboardRepository repository,
            AdminReportQueryRepository reportQueryRepository) {
        this.repository = repository;
        this.reportQueryRepository = reportQueryRepository;
    }

    @Transactional(readOnly = true)
    public DashboardMetricsDto getMetrics(Role callerRole) {
        ScalarKpiSnapshot kpis = repository.loadScalarKpis();
        long openReports = reportQueryRepository.countOpenReportQueue(
                null, null, callerRole == Role.ADMINISTRATOR);
        List<PopularRecipeRowDto> popular = repository.loadTopPopularRecipes(TOP_POPULAR_LIMIT);
        BigDecimal avgRating = kpis.platformAverageRating() != null
                ? kpis.platformAverageRating()
                : new BigDecimal("0.00");
        return new DashboardMetricsDto(
                kpis.publishedRecipes(),
                kpis.publishedRecipesThisWeek(),
                kpis.pendingRecipes(),
                kpis.oldestPendingSubmittedAt(),
                kpis.totalUsers(),
                kpis.newUsersThisWeek(),
                openReports,
                kpis.activeUsers7d(),
                kpis.totalReviewsAndCooksnaps(),
                avgRating,
                kpis.proposedIngredients(),
                popular != null ? popular : List.of());
    }
}
