-- 010 FR-005: the verification e-mail also carries a 6-digit code, typed on the "Kiểm tra hộp thư" page. The code lives
-- on the row of the link of the same e-mail, so using either one, or asking for a new e-mail, ends both.
-- code_hash is a keyed HMAC: a plain hash of 6 digits could be reversed by trying every value.
ALTER TABLE one_time_tokens
    ADD COLUMN code_hash       CHAR(64),
    ADD COLUMN code_expires_at TIMESTAMPTZ,
    ADD COLUMN code_attempts   SMALLINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT one_time_tokens_code_check CHECK ((code_hash IS NULL) = (code_expires_at IS NULL));
