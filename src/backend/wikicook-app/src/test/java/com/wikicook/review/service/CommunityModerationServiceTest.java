package com.wikicook.review.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.review.api.CommunityModerationFacade.CooksnapSnapshot;
import com.wikicook.review.api.CommunityModerationFacade.ReviewSnapshot;
import com.wikicook.review.domain.Cooksnap;
import com.wikicook.review.domain.Review;
import com.wikicook.review.domain.ReviewStatus;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.repository.CooksnapRepository;
import com.wikicook.review.repository.ReviewRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class CommunityModerationServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private CooksnapRepository cooksnapRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private CommunityModerationService service;

    @BeforeEach
    void setUp() {
        service = new CommunityModerationService(reviewRepository, cooksnapRepository, storageService, jdbcTemplate);
    }

    @Test
    @DisplayName("findReviewSnapshot and findCooksnapSnapshot map domain entities without exposing JPA types")
    void snapshotsMapFieldsCleanly() {
        Instant now = Instant.parse("2026-11-28T10:00:00Z");
        Review review = Review.builder()
                .id(11L)
                .recipeId(105L)
                .userId(200L)
                .rating((short) 5)
                .comment("Món rất ngon và dễ nấu")
                .substitutionTip("Thay đường phèn")
                .status(ReviewStatus.VISIBLE)
                .createdAt(now)
                .build();
        Cooksnap cooksnap = Cooksnap.builder()
                .id(22L)
                .recipeId(105L)
                .review(review)
                .userId(200L)
                .storageKey("cs_105_1.webp")
                .caption("Thành phẩm cuối tuần")
                .status(ReviewStatus.VISIBLE)
                .createdAt(now)
                .build();

        when(reviewRepository.findById(11L)).thenReturn(Optional.of(review));
        when(cooksnapRepository.findById(22L)).thenReturn(Optional.of(cooksnap));

        Optional<ReviewSnapshot> reviewSnap = service.findReviewSnapshot(11L);
        assertThat(reviewSnap).isPresent();
        assertThat(reviewSnap.get().id()).isEqualTo(11L);
        assertThat(reviewSnap.get().recipeId()).isEqualTo(105L);
        assertThat(reviewSnap.get().rating()).isEqualTo((short) 5);
        assertThat(reviewSnap.get().status()).isEqualTo("VISIBLE");

        Optional<CooksnapSnapshot> cooksnapSnap = service.findCooksnapSnapshot(22L);
        assertThat(cooksnapSnap).isPresent();
        assertThat(cooksnapSnap.get().id()).isEqualTo(22L);
        assertThat(cooksnapSnap.get().reviewId()).isEqualTo(11L);
        assertThat(cooksnapSnap.get().storageKey()).isEqualTo("cs_105_1.webp");
    }

    @Test
    @DisplayName("hideReview locks recipe row FOR UPDATE, hides review & child cooksnaps, flushes and recalculates rating")
    void hideReviewLocksRecipeHidesChildrenAndRecalculatesRating() {
        Review review = Review.builder()
                .id(11L)
                .recipeId(105L)
                .userId(200L)
                .rating((short) 2)
                .comment("Nội dung cần ẩn")
                .status(ReviewStatus.VISIBLE)
                .build();
        Cooksnap child = Cooksnap.builder()
                .id(22L)
                .recipeId(105L)
                .userId(200L)
                .storageKey("cs_105_22.webp")
                .status(ReviewStatus.VISIBLE)
                .build();
        review.addCooksnap(child);

        when(reviewRepository.findById(11L)).thenReturn(Optional.of(review));
        when(jdbcTemplate.queryForList(anyString(), eq(105L))).thenReturn(List.of(Map.of("id", 105L)));

        service.hideReview(11L);

        assertThat(review.getStatus()).isEqualTo(ReviewStatus.HIDDEN);
        assertThat(child.getStatus()).isEqualTo(ReviewStatus.HIDDEN);
        // the hidden photos leave the CDN paths once the transaction commits
        verify(storageService).registerPostCommitHide("cs_105_22.webp");
        InOrder order = inOrder(jdbcTemplate, reviewRepository);
        order.verify(jdbcTemplate).queryForList("SELECT id FROM recipes WHERE id = ? FOR UPDATE", 105L);
        order.verify(reviewRepository).saveAndFlush(review);
        order.verify(reviewRepository).updateRecipeRatingStats(105L);
    }

    @Test
    @DisplayName("restoreReview restores visibility to VISIBLE and recalculates recipe rating without version bump")
    void restoreReviewRestoresVisibilityAndRecalculatesRating() {
        Review review = Review.builder()
                .id(11L)
                .recipeId(105L)
                .userId(200L)
                .rating((short) 5)
                .comment("Đánh giá hợp lệ bị báo cáo nhầm")
                .status(ReviewStatus.HIDDEN)
                .build();
        Cooksnap child = Cooksnap.builder()
                .id(22L)
                .recipeId(105L)
                .userId(200L)
                .storageKey("cs_105_22.webp")
                .status(ReviewStatus.HIDDEN)
                .build();
        review.addCooksnap(child);

        when(reviewRepository.findById(11L)).thenReturn(Optional.of(review));
        when(jdbcTemplate.queryForList(anyString(), eq(105L))).thenReturn(List.of(Map.of("id", 105L)));

        service.restoreReview(11L);

        assertThat(review.getStatus()).isEqualTo(ReviewStatus.VISIBLE);
        assertThat(child.getStatus()).isEqualTo(ReviewStatus.VISIBLE);
        verify(storageService).registerPostCommitRestore("cs_105_22.webp");
        verify(reviewRepository).saveAndFlush(review);
        verify(reviewRepository).updateRecipeRatingStats(105L);
    }

    @Test
    @DisplayName("deleteReviewByModeration schedules post-commit file cleanup, flushes delete and recalculates rating")
    void deleteReviewByModerationSchedulesFileCleanupAndRecalculatesRating() {
        Review review = Review.builder()
                .id(11L)
                .recipeId(105L)
                .userId(200L)
                .rating((short) 1)
                .comment("Spam quảng cáo")
                .status(ReviewStatus.HIDDEN)
                .build();
        Cooksnap cs1 = Cooksnap.builder().id(21L).recipeId(105L).storageKey("cs_1.webp").build();
        Cooksnap cs2 = Cooksnap.builder().id(22L).recipeId(105L).storageKey("cs_2.webp").build();
        review.addCooksnap(cs1);
        review.addCooksnap(cs2);

        when(reviewRepository.findById(11L)).thenReturn(Optional.of(review));
        when(jdbcTemplate.queryForList(anyString(), eq(105L))).thenReturn(List.of(Map.of("id", 105L)));

        service.deleteReviewByModeration(11L);

        verify(storageService).registerPostCommitDeletion("cs_1.webp");
        verify(storageService).registerPostCommitDeletion("cs_2.webp");
        InOrder order = inOrder(jdbcTemplate, reviewRepository);
        order.verify(jdbcTemplate).queryForList("SELECT id FROM recipes WHERE id = ? FOR UPDATE", 105L);
        order.verify(reviewRepository).delete(review);
        order.verify(reviewRepository).flush();
        order.verify(reviewRepository).updateRecipeRatingStats(105L);
    }

    @Test
    @DisplayName("hideCooksnap, restoreCooksnap and deleteCooksnapByModeration update Cooksnap state and files")
    void cooksnapModerationOperations() {
        Review parent = Review.builder().id(11L).recipeId(105L).rating((short) 4).comment("Ngon miệng lắm").build();
        Cooksnap cooksnap = Cooksnap.builder()
                .id(55L)
                .recipeId(105L)
                .userId(200L)
                .storageKey("cs_55.webp")
                .status(ReviewStatus.VISIBLE)
                .build();
        parent.addCooksnap(cooksnap);

        when(cooksnapRepository.findById(55L)).thenReturn(Optional.of(cooksnap));

        service.hideCooksnap(55L);
        assertThat(cooksnap.getStatus()).isEqualTo(ReviewStatus.HIDDEN);
        verify(cooksnapRepository).saveAndFlush(cooksnap);
        verify(storageService).registerPostCommitHide("cs_55.webp");

        service.restoreCooksnap(55L);
        assertThat(cooksnap.getStatus()).isEqualTo(ReviewStatus.VISIBLE);
        verify(storageService).registerPostCommitRestore("cs_55.webp");

        service.deleteCooksnapByModeration(55L);
        verify(storageService).registerPostCommitDeletion("cs_55.webp");
        assertThat(parent.getCooksnaps()).isEmpty();
        verify(reviewRepository).saveAndFlush(parent);
    }

    @Test
    @DisplayName("Throws ReviewNotFoundException when review, cooksnap, or parent recipe does not exist")
    void throwsNotFoundForMissingTargets() {
        when(reviewRepository.findById(404L)).thenReturn(Optional.empty());
        when(cooksnapRepository.findById(405L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.hideReview(404L)).isInstanceOf(ReviewNotFoundException.class);
        assertThatThrownBy(() -> service.hideCooksnap(405L)).isInstanceOf(ReviewNotFoundException.class);
    }
}
