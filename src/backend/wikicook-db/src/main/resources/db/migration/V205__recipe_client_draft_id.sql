-- Double-click guard for "create draft" (spec 060 FR-022, research R3): the wizard sends a UUID it generated, and
-- the same author sending the same UUID again gets the existing draft back instead of a second one.
ALTER TABLE recipes ADD COLUMN client_draft_id UUID;
CREATE UNIQUE INDEX uq_recipes_client_draft ON recipes (author_id, client_draft_id) WHERE client_draft_id IS NOT NULL;
