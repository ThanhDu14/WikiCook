#!/usr/bin/env bash
# Export what was added to the scraped recipes after the import, keyed by source_url (read-only on the database):
#   data/recipe-nutrition.csv.gz   AI nutrition estimates (spec 090), only the AVAILABLE ones
#   data/recipe-videos.csv         video links
# Usage: ./export-extras.sh [output folder = data]
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
out="${1:-$here/data}"
mkdir -p "$out"
compose=(docker compose -f "$here/../../src/backend/docker-compose.yml")
sql() { "${compose[@]}" exec -T db sh -c 'psql -v ON_ERROR_STOP=1 -q -U "$POSTGRES_USER" -d "$POSTGRES_DB"' <<<"$1"; }

# written next to the target first, so a failed run never leaves half a file behind
sql "COPY (SELECT r.source_url, r.title, r.servings, n.kcal, n.protein_g, n.carbs_g, n.fat_g, n.diet_labels,
                  n.low_confidence, n.excluded_ingredients, n.is_hidden, n.hidden_reason, n.input_fingerprint, n.computed_at
             FROM recipe_nutrition n JOIN recipes r ON r.id = n.recipe_id
            WHERE n.status = 'AVAILABLE' AND r.source_url IS NOT NULL ORDER BY r.source_url)
     TO STDOUT WITH (FORMAT csv, HEADER true)" | gzip > "$out/recipe-nutrition.csv.gz.tmp"
mv "$out/recipe-nutrition.csv.gz.tmp" "$out/recipe-nutrition.csv.gz"

sql "COPY (SELECT source_url, title, video_platform, video_url FROM recipes
            WHERE video_url IS NOT NULL AND source_url IS NOT NULL ORDER BY source_url)
     TO STDOUT WITH (FORMAT csv, HEADER true)" > "$out/recipe-videos.csv.tmp"
mv "$out/recipe-videos.csv.tmp" "$out/recipe-videos.csv"
ls -lh "$out/recipe-nutrition.csv.gz" "$out/recipe-videos.csv"
