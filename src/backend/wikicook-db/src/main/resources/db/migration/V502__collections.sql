-- Bookmarks and collections (spec 080; full-schema.md 4.2, data-model.md of 080).
-- Every user has one built-in list ("Đã lưu", is_default) that holds every saved recipe; the other collections are subsets of it.
-- That rule, the limits (1,000 / 50 / 500) and "unavailable" items are enforced by com.wikicook.collection, not here.

CREATE TABLE collections (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users ON DELETE CASCADE,
    name       VARCHAR(50) NOT NULL,
    is_default BOOLEAN     NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_collections_name CHECK (char_length(btrim(name)) BETWEEN 1 AND 50),
    CONSTRAINT uq_collections_user_name UNIQUE (user_id, name)
);
-- FR-015: unique per user ignoring case and surrounding spaces (the default list is in the same index, so its name is reserved).
CREATE UNIQUE INDEX uq_collections_user_lname ON collections (user_id, lower(btrim(name)));
-- Exactly one default list per user; makes lazy creation race-safe.
CREATE UNIQUE INDEX uq_collections_default ON collections (user_id) WHERE is_default;
CREATE INDEX idx_collections_user_updated ON collections (user_id, updated_at DESC);

CREATE TABLE collection_recipes (
    collection_id BIGINT       NOT NULL REFERENCES collections ON DELETE CASCADE,
    recipe_id     BIGINT       NOT NULL REFERENCES recipes ON DELETE CASCADE,
    -- Title when saved: what an ARCHIVED / removed recipe is shown as (FR-020).
    recipe_name   VARCHAR(100) NOT NULL,
    added_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (collection_id, recipe_id)
);
CREATE INDEX idx_collection_recipes_recipe ON collection_recipes (recipe_id);
CREATE INDEX idx_collection_recipes_added ON collection_recipes (collection_id, added_at DESC, recipe_id DESC);
