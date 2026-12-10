-- ============================================================================
-- Migration: V504__cooksnap_files_pending.sql
-- Module: 070-reviews-cooksnaps (FR-008, UC-070-02 §8)
-- Note: hiding or restoring a Cooksnap moves its files in the media store (S3 or local disk) after the transaction
-- commits. When that move fails the database already says HIDDEN while the photo is still on the public, CDN-served
-- path. files_pending records the move in the same transaction as the status change; it is cleared once the files
-- are where they belong, and CooksnapFileSyncJob retries every row that still has it.
-- ============================================================================

ALTER TABLE cooksnaps
    ADD COLUMN files_pending VARCHAR(10) NULL CHECK (files_pending IN ('HIDE', 'RESTORE'));

CREATE INDEX idx_cooksnaps_files_pending ON cooksnaps (id) WHERE files_pending IS NOT NULL;
