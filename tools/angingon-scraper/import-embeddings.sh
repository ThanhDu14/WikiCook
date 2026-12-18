#!/usr/bin/env bash
# Import the Gemini embeddings of the scraped recipes into the local Postgres (spec 031, recipe_embeddings).
# Run import.sh first. Usage: ./import-embeddings.sh [path/to/embeddings.csv.gz] [--dry-run]
set -euo pipefail

here="$(cd "$(dirname "$0")" && pwd)"
file="$here/data/embeddings.csv.gz"
dry=()
for arg in "$@"; do
  case "$arg" in
    --dry-run) dry=(-v dry_run=1) ;;
    *) file="$arg" ;;
  esac
done
compose=(docker compose -f "$here/../../src/backend/docker-compose.yml")

"${compose[@]}" exec -T db sh -c 'rm -rf /tmp/wikicook-import && mkdir -p /tmp/wikicook-import'
"${compose[@]}" cp "$file" db:/tmp/wikicook-import/embeddings.csv.gz
"${compose[@]}" exec -T db gunzip /tmp/wikicook-import/embeddings.csv.gz
"${compose[@]}" exec -T db sh -c 'psql -v ON_ERROR_STOP=1 '"${dry[*]:-}"' -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < "$here/import-embeddings.sql"
"${compose[@]}" exec -T db rm -rf /tmp/wikicook-import
