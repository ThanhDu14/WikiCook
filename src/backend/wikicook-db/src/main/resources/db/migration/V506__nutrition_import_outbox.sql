-- The scraper runs in psql, possibly while the application is stopped.
CREATE TABLE nutrition_import_outbox (
    recipe_id BIGINT PRIMARY KEY REFERENCES recipes ON DELETE CASCADE,
    available_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_nutrition_import_ready ON nutrition_import_outbox (available_at, recipe_id);
