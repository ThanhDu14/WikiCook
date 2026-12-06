package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.wikicook.admin.dto.DashboardMetricsDto;
import com.wikicook.admin.dto.PopularRecipeRowDto;
import com.wikicook.admin.repository.AdminDashboardRepository;
import com.wikicook.admin.repository.AdminDashboardRepository.ScalarKpiSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private AdminDashboardRepository repository;

    private AdminDashboardService service;

    @BeforeEach
    void setUp() {
        service = new AdminDashboardService(repository);
    }

    @Test
    @DisplayName("getMetrics aggregates all 8 operational KPIs and top-5 popular recipes with viewCount")
    void getMetricsReturnsFullSnapshotAndPopularRecipes() {
        Instant oldestPending = Instant.parse("2026-11-28T08:30:00Z");
        ScalarKpiSnapshot kpi = new ScalarKpiSnapshot(
                142L,
                9L,
                5L,
                oldestPending,
                520L,
                18L,
                3L,
                87L,
                410L,
                new BigDecimal("4.65"),
                2L);
        List<PopularRecipeRowDto> popular = List.of(
                new PopularRecipeRowDto(101L, "Phở bò tái lăn", 48, new BigDecimal("4.90"), 1250),
                new PopularRecipeRowDto(102L, "Bún chả Hà Nội", 35, new BigDecimal("4.80"), 980));

        when(repository.loadScalarKpis()).thenReturn(kpi);
        when(repository.loadTopPopularRecipes(5)).thenReturn(popular);

        DashboardMetricsDto result = service.getMetrics();

        assertThat(result.publishedRecipes()).isEqualTo(142L);
        assertThat(result.publishedRecipesThisWeek()).isEqualTo(9L);
        assertThat(result.pendingRecipes()).isEqualTo(5L);
        assertThat(result.oldestPendingSubmittedAt()).isEqualTo(oldestPending);
        assertThat(result.totalUsers()).isEqualTo(520L);
        assertThat(result.newUsersThisWeek()).isEqualTo(18L);
        assertThat(result.openReports()).isEqualTo(3L);
        assertThat(result.activeUsers7d()).isEqualTo(87L);
        assertThat(result.totalReviewsAndCooksnaps()).isEqualTo(410L);
        assertThat(result.platformAverageRating()).isEqualByComparingTo("4.65");
        assertThat(result.proposedIngredients()).isEqualTo(2L);
        assertThat(result.popularRecipes()).hasSize(2);
        assertThat(result.popularRecipes().getFirst().viewCount()).isEqualTo(1250);
    }

    @Test
    @DisplayName("getMetrics defaults null platformAverageRating and null popularRecipes safely on empty platform")
    void getMetricsHandlesEmptyPlatformSafely() {
        ScalarKpiSnapshot emptyKpi = new ScalarKpiSnapshot(
                0L, 0L, 0L, null, 0L, 0L, 0L, 0L, 0L, null, 0L);
        when(repository.loadScalarKpis()).thenReturn(emptyKpi);
        when(repository.loadTopPopularRecipes(5)).thenReturn(null);

        DashboardMetricsDto result = service.getMetrics();

        assertThat(result.oldestPendingSubmittedAt()).isNull();
        assertThat(result.platformAverageRating()).isEqualByComparingTo("0.00");
        assertThat(result.popularRecipes()).isEmpty();
    }
}
