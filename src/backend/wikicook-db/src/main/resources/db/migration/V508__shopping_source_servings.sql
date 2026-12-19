-- Preserve fractional overrides. Existing integers remain exact.
ALTER TABLE shopping_list_item_sources ALTER COLUMN scaled_servings TYPE NUMERIC;
