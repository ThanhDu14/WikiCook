-- Import data/embeddings.csv.gz (source_url, model, content_hash, embedding) into recipe_embeddings.
-- Run through import-embeddings.sh, after import.sh: rows are matched to recipes by source_url.
-- Re-runnable: an embedding already stored for a recipe is replaced by the one of the file.
\set ON_ERROR_STOP on
BEGIN;

CREATE TEMP TABLE stg_embeddings (source_url text, model text, content_hash text, embedding text) ON COMMIT DROP;
\copy stg_embeddings FROM '/tmp/wikicook-import/embeddings.csv' WITH (FORMAT csv, HEADER true)

INSERT INTO recipe_embeddings (recipe_id, embedding, model, content_hash)
SELECT r.id, s.embedding::vector, s.model, s.content_hash
  FROM stg_embeddings s
  JOIN recipes r ON r.source_url = s.source_url
ON CONFLICT (recipe_id) DO UPDATE
   SET embedding = EXCLUDED.embedding, model = EXCLUDED.model, content_hash = EXCLUDED.content_hash, updated_at = now();

SELECT count(*) AS in_file,
       count(r.id) AS matched_recipes,
       count(*) - count(r.id) AS without_recipe
  FROM stg_embeddings s LEFT JOIN recipes r ON r.source_url = s.source_url;

\if :{?dry_run}
ROLLBACK;
\else
COMMIT;
\endif
