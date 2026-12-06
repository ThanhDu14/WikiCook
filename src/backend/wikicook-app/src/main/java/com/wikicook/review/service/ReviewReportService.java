package com.wikicook.review.service;

import com.wikicook.auth.api.AuditWriter;
import com.wikicook.review.domain.Cooksnap;
import com.wikicook.review.domain.Report;
import com.wikicook.review.domain.Review;
import com.wikicook.review.domain.ReviewStatus;
import com.wikicook.review.dto.CreateReportRequest;
import com.wikicook.review.dto.ReportResponse;
import com.wikicook.review.exception.ReportAlreadyExistsException;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.exception.SelfReportForbiddenException;
import com.wikicook.review.repository.CooksnapRepository;
import com.wikicook.review.repository.ReportRepository;
import com.wikicook.review.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class ReviewReportService {

    private static final Logger log = LoggerFactory.getLogger(ReviewReportService.class);

    private final ReportRepository reportRepository;
    private final ReviewRepository reviewRepository;
    private final CooksnapRepository cooksnapRepository;
    private final JdbcTemplate jdbcTemplate;
    private final AuditWriter auditWriter;

    public ReviewReportService(
            ReportRepository reportRepository,
            ReviewRepository reviewRepository,
            CooksnapRepository cooksnapRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this(reportRepository, reviewRepository, cooksnapRepository, jdbcTemplate,
                (action, actorId, targetType, targetId, details) -> {
                });
    }

    @Autowired
    public ReviewReportService(
            ReportRepository reportRepository,
            ReviewRepository reviewRepository,
            CooksnapRepository cooksnapRepository,
            JdbcTemplate jdbcTemplate,
            AuditWriter auditWriter
    ) {
        this.reportRepository = reportRepository;
        this.reviewRepository = reviewRepository;
        this.cooksnapRepository = cooksnapRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.auditWriter = auditWriter;
    }

    @Transactional
    public ReportResponse reportReview(Long reviewId, Long reporterId, CreateReportRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy bài đánh giá"));

        if (review.getUserId() != null && review.getUserId().equals(reporterId)) {
            throw new SelfReportForbiddenException("Bạn không thể tự báo cáo nội dung của chính mình.");
        }

        if (reportRepository.existsByReviewIdAndReporterId(reviewId, reporterId)) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        Report report = Report.builder()
                .reviewId(reviewId)
                .reporterId(reporterId)
                .reason(request.reason())
                .details(request.details())
                .status("OPEN")
                .createdAt(Instant.now())
                .build();

        Report savedReport;
        try {
            savedReport = reportRepository.save(report);
        } catch (DataIntegrityViolationException e) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        // Auto-quarantine check at >= 10 open reports
        long openCount = reportRepository.countByReviewIdAndStatus(reviewId, "OPEN");
        if (openCount >= 10 && review.getStatus() == ReviewStatus.VISIBLE) {
            lockRecipe(review.getRecipeId());
            review.hide();
            reviewRepository.saveAndFlush(review);
            reviewRepository.updateRecipeRatingStats(review.getRecipeId());
            auditWriter.write("CONTENT_AUTO_QUARANTINED", null, "REVIEW", reviewId, Map.of("reportCount", openCount));
            log.info("Review {} auto-quarantined due to {} open reports", reviewId, openCount);
        }

        return new ReportResponse(savedReport.getId(), "REVIEW", reviewId, savedReport.getStatus(), savedReport.getCreatedAt());
    }

    @Transactional
    public ReportResponse reportCooksnap(Long cooksnapId, Long reporterId, CreateReportRequest request) {
        Cooksnap cooksnap = cooksnapRepository.findById(cooksnapId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));

        if (cooksnap.getUserId() != null && cooksnap.getUserId().equals(reporterId)) {
            throw new SelfReportForbiddenException("Bạn không thể tự báo cáo nội dung của chính mình.");
        }

        if (reportRepository.existsByCooksnapIdAndReporterId(cooksnapId, reporterId)) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        Report report = Report.builder()
                .cooksnapId(cooksnapId)
                .reporterId(reporterId)
                .reason(request.reason())
                .details(request.details())
                .status("OPEN")
                .createdAt(Instant.now())
                .build();

        Report savedReport;
        try {
            savedReport = reportRepository.save(report);
        } catch (DataIntegrityViolationException e) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        // Auto-quarantine check at >= 10 open reports
        long openCount = reportRepository.countByCooksnapIdAndStatus(cooksnapId, "OPEN");
        if (openCount >= 10 && cooksnap.getStatus() == ReviewStatus.VISIBLE) {
            cooksnap.hide();
            cooksnapRepository.saveAndFlush(cooksnap);
            auditWriter.write("CONTENT_AUTO_QUARANTINED", null, "COOKSNAP", cooksnapId,
                    Map.of("reportCount", openCount));
            log.info("Cooksnap {} auto-quarantined due to {} open reports", cooksnapId, openCount);
        }

        return new ReportResponse(savedReport.getId(), "COOKSNAP", cooksnapId, savedReport.getStatus(), savedReport.getCreatedAt());
    }

    @Transactional
    public ReportResponse reportRecipe(Long recipeId, Long reporterId, CreateReportRequest request) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, author_id, status FROM recipes WHERE id = ?", recipeId);
        if (rows.isEmpty() || !"PUBLISHED".equals(rows.get(0).get("status"))) {
            throw new ReviewNotFoundException("Không tìm thấy công thức nấu ăn đã xuất bản");
        }

        Map<String, Object> recipe = rows.get(0);
        Long authorId = recipe.get("author_id") != null ? ((Number) recipe.get("author_id")).longValue() : null;
        if (authorId != null && authorId.equals(reporterId)) {
            throw new SelfReportForbiddenException("Bạn không thể tự báo cáo nội dung của chính mình.");
        }

        if (reportRepository.existsByRecipeIdAndReporterId(recipeId, reporterId)) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        Report report = Report.builder()
                .recipeId(recipeId)
                .reporterId(reporterId)
                .reason(request.reason())
                .details(request.details())
                .status("OPEN")
                .createdAt(Instant.now())
                .build();

        Report savedReport;
        try {
            savedReport = reportRepository.save(report);
        } catch (DataIntegrityViolationException e) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        return new ReportResponse(savedReport.getId(), "RECIPE", recipeId, savedReport.getStatus(), savedReport.getCreatedAt());
    }

    @Transactional
    public ReportResponse reportUser(Long reportedUserId, Long reporterId, CreateReportRequest request) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, is_system FROM users WHERE id = ?", reportedUserId);
        if (rows.isEmpty() || Boolean.TRUE.equals(rows.get(0).get("is_system"))) {
            throw new ReviewNotFoundException("Không tìm thấy người dùng");
        }

        if (reportedUserId.equals(reporterId)) {
            throw new SelfReportForbiddenException("Bạn không thể tự báo cáo tài khoản của chính mình.");
        }

        if (reportRepository.existsByReportedUserIdAndReporterId(reportedUserId, reporterId)) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        Report report = Report.builder()
                .reportedUserId(reportedUserId)
                .reporterId(reporterId)
                .reason(request.reason())
                .details(request.details())
                .status("OPEN")
                .createdAt(Instant.now())
                .build();

        Report savedReport;
        try {
            savedReport = reportRepository.save(report);
        } catch (DataIntegrityViolationException e) {
            throw new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét.");
        }

        return new ReportResponse(savedReport.getId(), "USER", reportedUserId, savedReport.getStatus(), savedReport.getCreatedAt());
    }

    private void lockRecipe(Long recipeId) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT id, author_id, status FROM recipes WHERE id = ? FOR UPDATE", recipeId
            );
            if (rows.isEmpty()) {
                throw new ReviewNotFoundException("Không tìm thấy công thức nấu ăn với ID: " + recipeId);
            }
        } catch (Exception e) {
            log.warn("Recipe lock query warning: {}", e.getMessage());
        }
    }
}
