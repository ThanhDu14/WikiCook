package com.wikicook.admin.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Immutable disciplinary moderation record targeting a review, a Cooksnap, or a user account
 * ({@code moderation_actions} in {@code V503__admin.sql}, {@code chk_moderation_actions_single_target}).
 */
@Entity
@Table(name = "moderation_actions")
public class ModerationAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_id")
    private Long actorId;

    @Column(name = "report_id")
    private Long reportId;

    @Column(name = "review_id")
    private Long reviewId;

    @Column(name = "cooksnap_id")
    private Long cooksnapId;

    @Column(name = "target_user_id")
    private Long targetUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 10)
    private ModerationActionType action;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected ModerationAction() {
    }

    public ModerationAction(
            Long actorId,
            Long reportId,
            Long reviewId,
            Long cooksnapId,
            Long targetUserId,
            ModerationActionType action,
            String reason,
            Instant createdAt) {
        this.actorId = actorId;
        this.reportId = reportId;
        this.reviewId = reviewId;
        this.cooksnapId = cooksnapId;
        this.targetUserId = targetUserId;
        this.action = action;
        this.reason = reason;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static ModerationAction forReview(
            Long actorId, Long reportId, long reviewId, ModerationActionType action, String reason) {
        return new ModerationAction(actorId, reportId, reviewId, null, null, action, reason, Instant.now());
    }

    public static ModerationAction forCooksnap(
            Long actorId, Long reportId, long cooksnapId, ModerationActionType action, String reason) {
        return new ModerationAction(actorId, reportId, null, cooksnapId, null, action, reason, Instant.now());
    }

    public static ModerationAction forTargetUser(
            Long actorId, Long reportId, long targetUserId, ModerationActionType action, String reason) {
        return new ModerationAction(actorId, reportId, null, null, targetUserId, action, reason, Instant.now());
    }

    public Long getId() {
        return id;
    }

    public Long getActorId() {
        return actorId;
    }

    public Long getReportId() {
        return reportId;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public Long getCooksnapId() {
        return cooksnapId;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public ModerationActionType getAction() {
        return action;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
