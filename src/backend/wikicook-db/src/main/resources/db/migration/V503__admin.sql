-- ============================================================================
-- Migration: V503__admin.sql
-- Module: 100-admin-moderation
-- Standards: PostgreSQL 16, full-schema.md §4.3-4.5, §4.10, Constitution III & IV
-- Note: audit_logs & user_suspensions already exist in V102; reports in V501.
-- ============================================================================

-- 1. Table: moderation_actions (disciplinary records on reviews, cooksnaps, users)
CREATE TABLE moderation_actions (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id       BIGINT       NULL REFERENCES users(id) ON DELETE SET NULL,
    report_id      BIGINT       NULL REFERENCES reports(id) ON DELETE SET NULL,
    review_id      BIGINT       NULL REFERENCES reviews(id) ON DELETE CASCADE,
    cooksnap_id    BIGINT       NULL REFERENCES cooksnaps(id) ON DELETE CASCADE,
    target_user_id BIGINT       NULL REFERENCES users(id) ON DELETE CASCADE,
    action         VARCHAR(10)  NOT NULL CHECK (action IN ('HIDE', 'UNHIDE', 'DELETE', 'WARN')),
    reason         VARCHAR(500) NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_moderation_actions_single_target
        CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)
);

CREATE INDEX idx_moderation_actions_target_user
    ON moderation_actions (target_user_id, created_at DESC)
    WHERE target_user_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_review
    ON moderation_actions (review_id, created_at DESC)
    WHERE review_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_cooksnap
    ON moderation_actions (cooksnap_id, created_at DESC)
    WHERE cooksnap_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_report
    ON moderation_actions (report_id)
    WHERE report_id IS NOT NULL;

-- 2. Master ingredients soft-deactivation flag & proposed queue index (FR-012, AD08, AD11)
ALTER TABLE ingredients
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT true;

CREATE INDEX idx_ingredients_proposed
    ON ingredients (created_at ASC)
    WHERE status = 'PROPOSED';

-- 3. Recipes view counter (AD01 top popular widget) & featured position range check (1..10, FR-013)
ALTER TABLE recipes
    ADD COLUMN view_count INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0);

ALTER TABLE recipes
    ADD CONSTRAINT chk_recipes_featured_position
        CHECK (featured_position IS NULL OR (featured_position BETWEEN 1 AND 10));

-- 4. Complete duplicate-report guards & open-report target indexes on reports (V501)
CREATE UNIQUE INDEX IF NOT EXISTS uq_reports_recipe_reporter
    ON reports (recipe_id, reporter_id)
    WHERE recipe_id IS NOT NULL AND reporter_id IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_reports_user_reporter
    ON reports (reported_user_id, reporter_id)
    WHERE reported_user_id IS NOT NULL AND reporter_id IS NOT NULL;

CREATE INDEX idx_reports_open_recipe
    ON reports (recipe_id, created_at ASC)
    WHERE status = 'OPEN' AND recipe_id IS NOT NULL;

CREATE INDEX idx_reports_open_review
    ON reports (review_id, created_at ASC)
    WHERE status = 'OPEN' AND review_id IS NOT NULL;

CREATE INDEX idx_reports_open_cooksnap
    ON reports (cooksnap_id, created_at ASC)
    WHERE status = 'OPEN' AND cooksnap_id IS NOT NULL;

CREATE INDEX idx_reports_open_user
    ON reports (reported_user_id, created_at ASC)
    WHERE status = 'OPEN' AND reported_user_id IS NOT NULL;

-- 5. Governance & forensic query indexes on audit_logs & user_suspensions (V102, NFR-002)
-- Guarded with to_regclass checks so FlywayOutOfOrderIT pre-010 migrations (without V102) apply cleanly.
DO $$
BEGIN
    IF to_regclass('audit_logs') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_audit_logs_actor
            ON audit_logs (actor_id, created_at DESC)
            WHERE actor_id IS NOT NULL;

        CREATE INDEX IF NOT EXISTS idx_audit_logs_action
            ON audit_logs (action, created_at DESC);
    END IF;

    IF to_regclass('user_suspensions') IS NOT NULL THEN
        CREATE INDEX IF NOT EXISTS idx_user_suspensions_user_history
            ON user_suspensions (user_id, starts_at DESC);
    END IF;
END $$;

COMMENT ON TABLE moderation_actions IS 'Disciplinary moderation actions on reviews, cooksnaps, and user accounts';
COMMENT ON COLUMN ingredients.is_active IS 'Soft deactivation flag for master taxonomy management (FR-012)';
COMMENT ON COLUMN recipes.view_count IS 'Cumulative public view count displayed in AD01 popular recipes';
