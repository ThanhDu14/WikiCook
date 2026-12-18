#!/usr/bin/env bash
# deploy-frontend.sh — build React SPA, đẩy lên S3 web, invalidate CloudFront.
set -Eeuo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")" && pwd -P)
# shellcheck source=lib.sh
. "$SCRIPT_DIR/lib.sh"

usage() {
    cat <<'USAGE'
Usage: deploy-frontend.sh [-s] [-h]

  -s  skip npm ci / npm run build and upload the existing src/frontend/dist
  -h  show this help

Cache: assets/* (hashed names) = 1 year immutable; index.html and other root files = no-cache.
Old assets are kept so a browser still holding the previous index.html keeps working.
USAGE
}

SKIP_BUILD=false
while getopts ":sh" opt; do
    case $opt in
        s) SKIP_BUILD=true ;;
        h) usage; exit 0 ;;
        *) usage >&2; exit 2 ;;
    esac
done

require aws terraform npm

FRONTEND_DIR="$ROOT_DIR/src/frontend"
BUCKET=$(tf_output "$DEMO_DIR" web_bucket)
DISTRIBUTION=$(tf_output "$DEMO_DIR" cloudfront_distribution_id)

if [[ $SKIP_BUILD == false ]]; then
    log "Build SPA"
    (cd "$FRONTEND_DIR" && npm ci --no-audit --no-fund && npm run build)
fi
[[ -f $FRONTEND_DIR/dist/index.html ]] || die "dist/index.html not found"

log "Upload assets/ → s3://$BUCKET (immutable)"
aws s3 sync "$FRONTEND_DIR/dist/assets" "s3://$BUCKET/assets" \
    --cache-control "public, max-age=31536000, immutable"

log "Upload root files → s3://$BUCKET (no-cache)"
aws s3 sync "$FRONTEND_DIR/dist" "s3://$BUCKET" \
    --exclude "assets/*" --cache-control "no-cache" --delete

log "Invalidate CloudFront $DISTRIBUTION"
aws cloudfront create-invalidation --distribution-id "$DISTRIBUTION" --paths "/*" \
    --query 'Invalidation.Id' --output text
log "Frontend is live: $(tf_output "$DEMO_DIR" site_url)"
