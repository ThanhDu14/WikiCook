-- 031 FR-040: "Gợi ý cho bạn" opened from a draft filters by the constraints of the generation that made it.
-- The client sends that generation's requestId; keep it on the row so the constraints can be found later.
-- NULL for rows without one (090). Not unique: a client may send the same id again after a finished generation.
ALTER TABLE ai_requests ADD COLUMN request_id UUID;
CREATE INDEX idx_ai_requests_user_request ON ai_requests (user_id, request_id) WHERE request_id IS NOT NULL;
