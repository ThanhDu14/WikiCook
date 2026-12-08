-- Re-authentication of a Google-only account by an e-mailed link (spec 010 FR-022b, research R7; SCRUM-100, 2026-12-03).

-- The session that asked for the link: it is the one stamped when the link is opened, in this browser or another.
ALTER TABLE one_time_tokens ADD COLUMN session_id BIGINT REFERENCES user_sessions ON DELETE CASCADE;

ALTER TABLE one_time_tokens DROP CONSTRAINT one_time_tokens_purpose_check;
ALTER TABLE one_time_tokens
    ADD CONSTRAINT one_time_tokens_purpose_check
        CHECK (purpose IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET', 'ACCOUNT_CLOSURE', 'REAUTH_EMAIL'));

-- The link is an e-mail like the other two: 3 per address per 15 minutes, counted apart (FR-017).
ALTER TABLE email_send_requests DROP CONSTRAINT email_send_requests_purpose_check;
ALTER TABLE email_send_requests
    ADD CONSTRAINT email_send_requests_purpose_check
        CHECK (purpose IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET', 'REAUTH_EMAIL'));
