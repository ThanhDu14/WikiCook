package com.wikicook.review.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.controller.SecurityExceptionAdvice;
import com.wikicook.review.dto.CreateReportRequest;
import com.wikicook.review.dto.ReportReason;
import com.wikicook.review.dto.ReportResponse;
import com.wikicook.review.exception.ReportAlreadyExistsException;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.exception.SelfReportForbiddenException;
import com.wikicook.review.service.ReviewReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReviewReportController.class)
@Import({
        ReviewExceptionHandler.class,
        SecurityExceptionAdvice.class,
        ReviewReportControllerTest.MethodSecurityTestConfig.class
})
@AutoConfigureMockMvc(addFilters = false)
class ReviewReportControllerTest {

    @TestConfiguration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReviewReportService reportService;

    @MockitoBean
    private ReviewCurrentUserId currentUserId;

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/reviews/{reviewId}/reports returns 201")
    void testReportReviewSuccess() throws Exception {
        Long reviewId = 10L;
        Long userId = 300L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReportRequest request = new CreateReportRequest(ReportReason.OFFENSIVE, "Ngôn từ phản cảm");
        ReportResponse response = new ReportResponse(1L, "REVIEW", reviewId, "OPEN", Instant.now());

        when(reportService.reportReview(eq(reviewId), eq(userId), any(CreateReportRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/reports", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value(1))
                .andExpect(jsonPath("$.targetType").value("REVIEW"))
                .andExpect(jsonPath("$.targetId").value(10))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/cooksnaps/{cooksnapId}/reports returns 201")
    void testReportCooksnapSuccess() throws Exception {
        Long cooksnapId = 55L;
        Long userId = 300L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReportRequest request = new CreateReportRequest(ReportReason.UNSAFE, "Hình ảnh nguy hiểm");
        ReportResponse response = new ReportResponse(2L, "COOKSNAP", cooksnapId, "OPEN", Instant.now());

        when(reportService.reportCooksnap(eq(cooksnapId), eq(userId), any(CreateReportRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/cooksnaps/{cooksnapId}/reports", cooksnapId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value(2))
                .andExpect(jsonPath("$.targetType").value("COOKSNAP"))
                .andExpect(jsonPath("$.targetId").value(55));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/reviews/{reviewId}/reports returns 403 on self-report")
    void testSelfReportReturns403() throws Exception {
        Long reviewId = 10L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Tự báo cáo");

        when(reportService.reportReview(eq(reviewId), eq(userId), any(CreateReportRequest.class)))
                .thenThrow(new SelfReportForbiddenException("Bạn không thể tự báo cáo nội dung của chính mình."));

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/reports", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/self-report-forbidden"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/reviews/{reviewId}/reports returns 409 on duplicate report")
    void testDuplicateReportReturns409() throws Exception {
        Long reviewId = 10L;
        Long userId = 300L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Trùng lặp");

        when(reportService.reportReview(eq(reviewId), eq(userId), any(CreateReportRequest.class)))
                .thenThrow(new ReportAlreadyExistsException("Bạn đã báo cáo nội dung này rồi. Vui lòng chờ đội ngũ kiểm duyệt xem xét."));

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/reports", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/report-already-exists"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/reviews/{reviewId}/reports returns 404 when review not found")
    void testReviewNotFoundReturns404() throws Exception {
        Long reviewId = 99999L;
        Long userId = 300L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Không tồn tại");

        when(reportService.reportReview(eq(reviewId), eq(userId), any(CreateReportRequest.class)))
                .thenThrow(new ReviewNotFoundException("Không tìm thấy bài đánh giá"));

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/reports", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/review-not-found"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reports and /users/{userId}/reports return 201")
    void testReportRecipeAndUserSuccess() throws Exception {
        when(currentUserId.requireId()).thenReturn(300L);
        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Nội dung quảng cáo");

        when(reportService.reportRecipe(eq(105L), eq(300L), any(CreateReportRequest.class)))
                .thenReturn(new ReportResponse(10L, "RECIPE", 105L, "OPEN", Instant.now()));
        when(reportService.reportUser(eq(88L), eq(300L), any(CreateReportRequest.class)))
                .thenReturn(new ReportResponse(11L, "USER", 88L, "OPEN", Instant.now()));

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reports", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.targetType").value("RECIPE"))
                .andExpect(jsonPath("$.targetId").value(105));

        mockMvc.perform(post("/api/v1/users/{userId}/reports", 88L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.targetType").value("USER"))
                .andExpect(jsonPath("$.targetId").value(88));
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/reviews/{reviewId}/reports returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testReportReviewUnverifiedEmailReturns403() throws Exception {
        CreateReportRequest request = new CreateReportRequest(ReportReason.OFFENSIVE, "Ngôn từ phản cảm");

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/reports", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reportService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/cooksnaps/{cooksnapId}/reports returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testReportCooksnapUnverifiedEmailReturns403() throws Exception {
        CreateReportRequest request = new CreateReportRequest(ReportReason.UNSAFE, "Hình ảnh nguy hiểm");

        mockMvc.perform(post("/api/v1/cooksnaps/{cooksnapId}/reports", 55L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reportService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/recipes/{recipeId}/reports returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testReportRecipeUnverifiedEmailReturns403() throws Exception {
        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Nội dung quảng cáo");

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reports", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reportService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/users/{userId}/reports returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testReportUserUnverifiedEmailReturns403() throws Exception {
        CreateReportRequest request = new CreateReportRequest(ReportReason.SPAM, "Tài khoản rải link quảng cáo");

        mockMvc.perform(post("/api/v1/users/{userId}/reports", 88L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reportService);
    }
}
