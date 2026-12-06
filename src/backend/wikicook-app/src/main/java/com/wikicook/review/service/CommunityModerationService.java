package com.wikicook.review.service;

import com.wikicook.review.api.CommunityModerationFacade;
import com.wikicook.review.domain.Cooksnap;
import com.wikicook.review.domain.Review;
import com.wikicook.review.exception.ReviewNotFoundException;
import com.wikicook.review.repository.CooksnapRepository;
import com.wikicook.review.repository.ReviewRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link CommunityModerationFacade} ({@code UC-100-02 «include» UC-070-08}, FR-020).
 */
@Service
public class CommunityModerationService implements CommunityModerationFacade {

    private final ReviewRepository reviewRepository;
    private final CooksnapRepository cooksnapRepository;
    private final StorageService storageService;
    private final JdbcTemplate jdbcTemplate;

    public CommunityModerationService(
            ReviewRepository reviewRepository,
            CooksnapRepository cooksnapRepository,
            StorageService storageService,
            JdbcTemplate jdbcTemplate) {
        this.reviewRepository = reviewRepository;
        this.cooksnapRepository = cooksnapRepository;
        this.storageService = storageService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReviewSnapshot> findReviewSnapshot(long reviewId) {
        return reviewRepository.findById(reviewId)
                .map(r -> new ReviewSnapshot(
                        r.getId(),
                        r.getRecipeId(),
                        r.getUserId(),
                        r.getRating(),
                        r.getComment(),
                        r.getSubstitutionTip(),
                        r.getStatus().name(),
                        r.getCreatedAt()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CooksnapSnapshot> findCooksnapSnapshot(long cooksnapId) {
        return cooksnapRepository.findById(cooksnapId)
                .map(c -> new CooksnapSnapshot(
                        c.getId(),
                        c.getRecipeId(),
                        c.getReview() != null ? c.getReview().getId() : 0L,
                        c.getUserId(),
                        c.getStorageKey(),
                        c.getCaption(),
                        c.getStatus().name(),
                        c.getCreatedAt()));
    }

    @Override
    @Transactional
    public void hideReview(long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy bài đánh giá"));
        long recipeId = review.getRecipeId();
        lockRecipeRow(recipeId);
        review.hide();
        // the hidden photos leave the CDN paths once the transaction commits
        review.getCooksnaps().forEach(cs -> storageService.registerPostCommitHide(cs.getStorageKey()));
        reviewRepository.saveAndFlush(review);
        reviewRepository.updateRecipeRatingStats(recipeId);
    }

    @Override
    @Transactional
    public void restoreReview(long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy bài đánh giá"));
        long recipeId = review.getRecipeId();
        lockRecipeRow(recipeId);
        review.restore();
        review.getCooksnaps().forEach(cs -> storageService.registerPostCommitRestore(cs.getStorageKey()));
        reviewRepository.saveAndFlush(review);
        reviewRepository.updateRecipeRatingStats(recipeId);
    }

    @Override
    @Transactional
    public void deleteReviewByModeration(long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy bài đánh giá"));
        long recipeId = review.getRecipeId();
        lockRecipeRow(recipeId);
        for (Cooksnap cooksnap : review.getCooksnaps()) {
            storageService.registerPostCommitDeletion(cooksnap.getStorageKey());
        }
        reviewRepository.delete(review);
        reviewRepository.flush();
        reviewRepository.updateRecipeRatingStats(recipeId);
    }

    @Override
    @Transactional
    public void hideCooksnap(long cooksnapId) {
        Cooksnap cooksnap = cooksnapRepository.findById(cooksnapId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));
        cooksnap.hide();
        cooksnapRepository.saveAndFlush(cooksnap);
        storageService.registerPostCommitHide(cooksnap.getStorageKey());
    }

    @Override
    @Transactional
    public void restoreCooksnap(long cooksnapId) {
        Cooksnap cooksnap = cooksnapRepository.findById(cooksnapId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));
        cooksnap.restore();
        cooksnapRepository.saveAndFlush(cooksnap);
        storageService.registerPostCommitRestore(cooksnap.getStorageKey());
    }

    @Override
    @Transactional
    public void deleteCooksnapByModeration(long cooksnapId) {
        Cooksnap cooksnap = cooksnapRepository.findById(cooksnapId)
                .orElseThrow(() -> new ReviewNotFoundException("Không tìm thấy ảnh Cooksnap"));
        storageService.registerPostCommitDeletion(cooksnap.getStorageKey());
        Review parent = cooksnap.getReview();
        if (parent != null) {
            parent.removeCooksnap(cooksnap);
            reviewRepository.saveAndFlush(parent);
        } else {
            cooksnapRepository.delete(cooksnap);
            cooksnapRepository.flush();
        }
    }

    private void lockRecipeRow(long recipeId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id FROM recipes WHERE id = ? FOR UPDATE", recipeId);
        if (rows.isEmpty()) {
            throw new ReviewNotFoundException("Không tìm thấy công thức nấu ăn với ID: " + recipeId);
        }
    }
}
