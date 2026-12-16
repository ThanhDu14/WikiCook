package com.wikicook.review.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.controller.SecurityExceptionAdvice;
import com.wikicook.review.dto.CreateReviewRequest;
import com.wikicook.review.dto.HelpfulVoteResponse;
import com.wikicook.review.dto.RatingSummaryDto;
import com.wikicook.review.dto.ReviewAuthorDto;
import com.wikicook.review.dto.ReviewListResponse;
import com.wikicook.review.dto.ReviewResponse;
import com.wikicook.review.dto.UpdateReviewRequest;
import com.wikicook.review.exception.CooksnapProcessingException;
import com.wikicook.review.exception.RateLimitExceededException;
import com.wikicook.review.exception.ReviewAlreadyExistsException;
import com.wikicook.review.exception.SelfReviewForbiddenException;
import com.wikicook.review.service.ReviewService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReviewController.class)
@Import({
        ReviewExceptionHandler.class,
        SecurityExceptionAdvice.class,
        ReviewControllerTest.MethodSecurityTestConfig.class
})
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @TestConfiguration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReviewService reviewService;

    @MockitoBean
    private ReviewCurrentUserId currentUserId;

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reviews JSON creates review and returns 201")
    void testCreateReviewJson() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5,
                "Món phở bò thơm ngon đậm đà, nước dùng rất trong!",
                "Có thể dùng mực khô thay sá sùng"
        );

        ReviewResponse response = new ReviewResponse(
                1L, recipeId,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 5, request.comment(), request.substitutionTip(),
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );

        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value(request.comment()))
                .andExpect(jsonPath("$.substitutionTip").value(request.substitutionTip()));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reviews Multipart creates review with images and returns 201")
    void testCreateReviewMultipart() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        MockMultipartFile imageFile = new MockMultipartFile(
                "cooksnapFiles", "test.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );

        ReviewResponse response = new ReviewResponse(
                1L, recipeId,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 5, "Món phở bò thơm ngon đậm đà!", null,
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );

        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), anyList()))
                .thenReturn(response);

        mockMvc.perform(multipart("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .file(imageFile)
                        .param("rating", "5")
                        .param("comment", "Món phở bò thơm ngon đậm đà!"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating").value(5));
    }

    @Test
    @DisplayName("GET /api/v1/recipes/{recipeId}/reviews returns paginated list and rating summary")
    void testGetRecipeReviews() throws Exception {
        Long recipeId = 105L;
        when(currentUserId.getOptionalId()).thenReturn(null);

        RatingSummaryDto summary = new RatingSummaryDto(
                BigDecimal.valueOf(4.5), 10, Map.of(5, 6L, 4, 3L, 3, 1L)
        );
        ReviewListResponse response = new ReviewListResponse(List.of(), 10L, 1, 0, 10, summary);

        when(reviewService.getRecipeReviews(eq(recipeId), isNull(), eq(0), eq(10), eq("NEWEST"), isNull(), eq(false)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/recipes/{recipeId}/reviews", recipeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(10))
                .andExpect(jsonPath("$.ratingSummary.averageRating").value(4.5));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reviews returns 403 when author reviews own recipe")
    void testAuthorSelfReviewReturns403() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5, "Tự nấu tự khen ngon tuyệt vời!", null
        );

        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenThrow(new SelfReviewForbiddenException("Bạn là tác giả công thức này — bạn có thể xem đánh giá, nhưng không thể tự chấm điểm."));

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/self-review-forbidden"))
                .andExpect(jsonPath("$.detail").value("Bạn là tác giả công thức này — bạn có thể xem đánh giá, nhưng không thể tự chấm điểm."));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reviews returns 409 when user already reviewed")
    void testDuplicateReviewReturns409() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5, "Đánh giá lần 2 vẫn khen ngon!", null
        );

        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenThrow(new ReviewAlreadyExistsException("Bạn đã đánh giá công thức này rồi. Vui lòng chỉnh sửa đánh giá hiện có."));

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/review-already-exists"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/recipes/{recipeId}/reviews returns 429 when rate limit exceeded")
    void testRateLimitReturns429() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5, "Gửi liên tục nhiều lần thử nghiệm!", null
        );

        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenThrow(new RateLimitExceededException("Bạn gửi đánh giá quá nhanh. Vui lòng thử lại sau 10 phút."));

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/rate-limit-exceeded"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("POST /api/v1/reviews/{reviewId}/helpful toggles helpful vote")
    void testToggleHelpfulVote() throws Exception {
        Long reviewId = 10L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);
        when(reviewService.toggleHelpfulVote(reviewId, userId))
                .thenReturn(new HelpfulVoteResponse(reviewId, 1, true));

        mockMvc.perform(post("/api/v1/reviews/{reviewId}/helpful", reviewId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewId").value(10))
                .andExpect(jsonPath("$.helpfulCount").value(1))
                .andExpect(jsonPath("$.hasVoted").value(true));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("DELETE /api/v1/reviews/{reviewId} returns 204 No Content")
    void testDeleteReview() throws Exception {
        Long reviewId = 10L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        mockMvc.perform(delete("/api/v1/reviews/{reviewId}", reviewId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/recipes/{recipeId}/reviews JSON returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testCreateReviewJsonUnverifiedEmailReturns403() throws Exception {
        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5,
                "Món phở bò thơm ngon đậm đà, nước dùng rất trong!",
                null
        );

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/recipes/{recipeId}/reviews Multipart returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testCreateReviewMultipartUnverifiedEmailReturns403() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile(
                "cooksnapFiles", "test.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .file(imageFile)
                        .param("rating", "5")
                        .param("comment", "Món phở bò thơm ngon đậm đà!"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: PUT /api/v1/reviews/{reviewId} JSON returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testUpdateReviewJsonUnverifiedEmailReturns403() throws Exception {
        UpdateReviewRequest request = new UpdateReviewRequest(
                (short) 4,
                "Sửa lại đánh giá chi tiết hơn một chút",
                null,
                null
        );

        mockMvc.perform(put("/api/v1/reviews/{reviewId}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: PUT /api/v1/reviews/{reviewId} Multipart returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testUpdateReviewMultipartUnverifiedEmailReturns403() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile(
                "cooksnapFiles", "updated.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/v1/reviews/{reviewId}", 10L)
                        .file(imageFile)
                        .param("rating", "4")
                        .param("comment", "Sửa lại đánh giá kèm ảnh mới!"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: DELETE /api/v1/reviews/{reviewId} returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testDeleteReviewUnverifiedEmailReturns403() throws Exception {
        mockMvc.perform(delete("/api/v1/reviews/{reviewId}", 10L))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: POST /api/v1/reviews/{reviewId}/helpful returns 403 EMAIL_NOT_VERIFIED for unverified account")
    void testToggleHelpfulVoteUnverifiedEmailReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/reviews/{reviewId}/helpful", 10L))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = "ROLE_MEMBER")
    @DisplayName("SCRUM-130: GET /api/v1/recipes/{recipeId}/reviews remains open for unverified account")
    void testGetRecipeReviewsAllowsUnverifiedAccount() throws Exception {
        Long recipeId = 105L;
        when(currentUserId.getOptionalId()).thenReturn(200L);

        RatingSummaryDto summary = new RatingSummaryDto(
                BigDecimal.valueOf(4.5), 10, Map.of(5, 6L, 4, 3L, 3, 1L)
        );
        ReviewListResponse response = new ReviewListResponse(List.of(), 10L, 1, 0, 10, summary);

        when(reviewService.getRecipeReviews(eq(recipeId), eq(200L), eq(0), eq(10), eq("NEWEST"), isNull(), eq(false)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/recipes/{recipeId}/reviews", recipeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(10))
                .andExpect(jsonPath("$.ratingSummary.averageRating").value(4.5));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-01: POST JSON rejects padded short comment (<10 chars after trim) with 400")
    void testCreateReviewJsonPaddedShortCommentReturns400() throws Exception {
        String rawJson = """
                {
                  "rating": 5,
                  "comment": "   Ngon lắm   ",
                  "substitutionTip": null
                }
                """;

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-01: PUT JSON rejects padded short comment (<10 chars after trim) with 400")
    void testUpdateReviewJsonPaddedShortCommentReturns400() throws Exception {
        String rawJson = """
                {
                  "rating": 4,
                  "comment": "   Ngon lắm   ",
                  "substitutionTip": null,
                  "removeCooksnapIds": null
                }
                """;

        mockMvc.perform(put("/api/v1/reviews/{reviewId}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-01: POST JSON trims leading/trailing whitespace from comment and substitutionTip")
    void testCreateReviewJsonTrimsCommentAndSubstitutionTip() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        ReviewResponse response = new ReviewResponse(
                1L, recipeId,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 5, "Món phở bò thơm ngon đậm đà!", "Thêm chút chanh tươi",
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );
        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenReturn(response);

        String rawJson = """
                {
                  "rating": 5,
                  "comment": "   Món phở bò thơm ngon đậm đà!   ",
                  "substitutionTip": "   Thêm chút chanh tươi   "
                }
                """;

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isCreated());

        ArgumentCaptor<CreateReviewRequest> captor = ArgumentCaptor.forClass(CreateReviewRequest.class);
        verify(reviewService).createReview(eq(recipeId), eq(userId), anyString(), captor.capture(), isNull());
        assertThat(captor.getValue().comment()).isEqualTo("Món phở bò thơm ngon đậm đà!");
        assertThat(captor.getValue().substitutionTip()).isEqualTo("Thêm chút chanh tươi");
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-01: PUT JSON trims comment and normalizes blank substitutionTip to null")
    void testUpdateReviewJsonTrimsCommentAndNormalizesBlankTip() throws Exception {
        Long reviewId = 10L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        ReviewResponse response = new ReviewResponse(
                reviewId, 105L,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 4, "Sửa lại đánh giá ngon lắm!", null,
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );
        when(reviewService.updateReview(eq(reviewId), eq(userId), any(UpdateReviewRequest.class), isNull()))
                .thenReturn(response);

        String rawJson = """
                {
                  "rating": 4,
                  "comment": "   Sửa lại đánh giá ngon lắm!   ",
                  "substitutionTip": "   ",
                  "removeCooksnapIds": null
                }
                """;

        mockMvc.perform(put("/api/v1/reviews/{reviewId}", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isOk());

        ArgumentCaptor<UpdateReviewRequest> captor = ArgumentCaptor.forClass(UpdateReviewRequest.class);
        verify(reviewService).updateReview(eq(reviewId), eq(userId), captor.capture(), isNull());
        assertThat(captor.getValue().comment()).isEqualTo("Sửa lại đánh giá ngon lắm!");
        assertThat(captor.getValue().substitutionTip()).isNull();
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-01: POST Multipart trims comment and substitutionTip before forwarding to service")
    void testCreateReviewMultipartTrimsCommentAndSubstitutionTip() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        MockMultipartFile imageFile = new MockMultipartFile(
                "cooksnapFiles", "test.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );

        ReviewResponse response = new ReviewResponse(
                1L, recipeId,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 5, "Món phở bò thơm ngon đậm đà!", "Thêm chút hành phi",
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );
        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), anyList()))
                .thenReturn(response);

        mockMvc.perform(multipart("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .file(imageFile)
                        .param("rating", "5")
                        .param("comment", "   Món phở bò thơm ngon đậm đà!   ")
                        .param("substitutionTip", "   Thêm chút hành phi   "))
                .andExpect(status().isCreated());

        ArgumentCaptor<CreateReviewRequest> captor = ArgumentCaptor.forClass(CreateReviewRequest.class);
        verify(reviewService).createReview(eq(recipeId), eq(userId), anyString(), captor.capture(), anyList());
        assertThat(captor.getValue().comment()).isEqualTo("Món phở bò thơm ngon đậm đà!");
        assertThat(captor.getValue().substitutionTip()).isEqualTo("Thêm chút hành phi");
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-03: POST JSON ignores client-forged X-Forwarded-For header when resolving client IP")
    void testCreateReviewJsonIgnoresSpoofedXForwardedForHeader() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);

        CreateReviewRequest request = new CreateReviewRequest(
                (short) 5,
                "Món phở bò thơm ngon đậm đà, nước dùng rất trong!",
                null
        );
        ReviewResponse response = new ReviewResponse(
                1L, recipeId,
                new ReviewAuthorDto(userId, "Chung Tran", null, "MEMBER", false),
                (short) 5, request.comment(), null,
                List.of(), 0, false, Instant.now(), Instant.now(), true
        );
        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), isNull()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .header("X-Forwarded-For", "203.0.113.7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> ipCaptor = ArgumentCaptor.forClass(String.class);
        verify(reviewService).createReview(eq(recipeId), eq(userId), ipCaptor.capture(), any(CreateReviewRequest.class), isNull());
        assertThat(ipCaptor.getValue()).isEqualTo("127.0.0.1");
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-04 (SCRUM-137): POST JSON invalid fields returns RFC 7807 validation-error with invalidParams")
    void testCreateReviewJsonInvalidFieldsReturnsContractBadRequest() throws Exception {
        String tipTooLong = "a".repeat(501);
        String rawJson = """
                {
                  "rating": 0,
                  "comment": "Ngắn",
                  "substitutionTip": "%s"
                }
                """.formatted(tipTooLong);

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/validation-error"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin."))
                .andExpect(jsonPath("$.invalidParams", hasSize(3)))
                .andExpect(jsonPath("$.invalidParams[*].name", containsInAnyOrder("rating", "comment", "substitutionTip")))
                .andExpect(jsonPath("$.invalidParams[?(@.name == 'rating')].reason").isNotEmpty())
                .andExpect(jsonPath("$.invalidParams[?(@.name == 'comment')].reason").isNotEmpty())
                .andExpect(jsonPath("$.invalidParams[?(@.name == 'substitutionTip')].reason").isNotEmpty());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-04 (SCRUM-137): POST JSON padded short comment returns validation-error with comment invalidParam")
    void testCreateReviewJsonPaddedShortCommentReturnsValidationErrorContract() throws Exception {
        String rawJson = """
                {
                  "rating": 5,
                  "comment": "   Ngon lắm   ",
                  "substitutionTip": null
                }
                """;

        mockMvc.perform(post("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/validation-error"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin."))
                .andExpect(jsonPath("$.invalidParams[0].name").value("comment"))
                .andExpect(jsonPath("$.invalidParams[0].reason", not(blankOrNullString())));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-04 (SCRUM-137): PUT JSON invalid fields returns RFC 7807 validation-error with invalidParams")
    void testUpdateReviewJsonInvalidFieldsReturnsContractBadRequest() throws Exception {
        String tipTooLong = "b".repeat(501);
        String rawJson = """
                {
                  "rating": 6,
                  "comment": "Ngắn",
                  "substitutionTip": "%s",
                  "removeCooksnapIds": null
                }
                """.formatted(tipTooLong);

        mockMvc.perform(put("/api/v1/reviews/{reviewId}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/validation-error"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin."))
                .andExpect(jsonPath("$.invalidParams", hasSize(3)))
                .andExpect(jsonPath("$.invalidParams[*].name", containsInAnyOrder("rating", "comment", "substitutionTip")));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-04 (SCRUM-137): POST Multipart invalid fields returns RFC 7807 validation-error with invalidParams")
    void testCreateReviewMultipartInvalidFieldsReturnsContractBadRequest() throws Exception {
        when(currentUserId.requireId()).thenReturn(200L);
        String tipTooLong = "c".repeat(501);

        mockMvc.perform(multipart("/api/v1/recipes/{recipeId}/reviews", 105L)
                        .param("rating", "0")
                        .param("comment", "   Ngon lắm   ")
                        .param("substitutionTip", tipTooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/validation-error"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin."))
                .andExpect(jsonPath("$.invalidParams", hasSize(3)))
                .andExpect(jsonPath("$.invalidParams[*].name", containsInAnyOrder("rating", "comment", "substitutionTip")));

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})
    @DisplayName("G-070-01-04 (SCRUM-137): Cooksnap file errors keep cooksnap-processing-error type (TC-UC-070-01-17)")
    void testCreateReviewMultipartFileErrorKeepsCooksnapProcessingErrorType() throws Exception {
        Long recipeId = 105L;
        Long userId = 200L;
        when(currentUserId.requireId()).thenReturn(userId);
        when(reviewService.createReview(eq(recipeId), eq(userId), anyString(), any(CreateReviewRequest.class), anyList()))
                .thenThrow(new CooksnapProcessingException("Tối đa 3 ảnh Cooksnap cho mỗi bài đánh giá."));

        MockMultipartFile imageFile = new MockMultipartFile(
                "cooksnapFiles", "test.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/api/v1/recipes/{recipeId}/reviews", recipeId)
                        .file(imageFile)
                        .param("rating", "5")
                        .param("comment", "Món phở bò thơm ngon đậm đà!"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://wikicook.com/errors/cooksnap-processing-error"))
                .andExpect(jsonPath("$.detail").value("Tối đa 3 ảnh Cooksnap cho mỗi bài đánh giá."));
    }
}

