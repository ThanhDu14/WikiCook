-- ============================================================================
-- Migration: V505__shopping_list_import_keys.sql
-- Module: 040-shopping-list (contracts/openapi.yaml Idempotency-Key, integration.md 3.1 / 3.2)
-- Note: an import into the shopping list adds quantities, so a repeated request (a double tap, or a retry after a
-- network failure whose first attempt did commit) would add them twice. Each import that carries an Idempotency-Key
-- claims (user, operation, key) here in its own transaction; a replay finds the claim and gets the list the first
-- request produced instead of importing again. Keys older than a day are dropped when the same user imports again.
-- ============================================================================

CREATE TABLE shopping_list_import_keys (
    user_id          BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    operation        VARCHAR(20) NOT NULL CHECK (operation IN ('RECIPE', 'MEAL_PLAN')),
    idempotency_key  UUID        NOT NULL,
    shopping_list_id BIGINT      NULL REFERENCES shopping_lists(id) ON DELETE CASCADE,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, operation, idempotency_key)
);
