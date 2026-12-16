#!/usr/bin/env bash
# set-secrets.sh — điền giá trị bên ngoài vào Secrets Manager (Terraform không ghi đè các key này).
# Giá trị nhập ẩn, không nằm trong lịch sử shell hay tham số tiến trình.
set -Eeuo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")" && pwd -P)
# shellcheck source=lib.sh
. "$SCRIPT_DIR/lib.sh"

usage() {
    cat <<'USAGE'
Usage: set-secrets.sh [-r] [-h]

Prompts for each value; press Enter to keep the current one.
  Gemini API key            → <project>-shared/gemini  WIKICOOK_AI_API_KEY
  Google OAuth client id    → <project>-shared/app     WIKICOOK_GOOGLE_CLIENT_ID
  Google OAuth secret       → <project>-shared/app     WIKICOOK_GOOGLE_CLIENT_SECRET
  First admin email         → <project>-shared/app     WIKICOOK_BOOTSTRAP_ADMIN_EMAIL
  First admin password      → <project>-shared/app     WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD
  Email hash key            → <project>-shared/app     WIKICOOK_EMAIL_HASH_KEY
                              (only when restoring a database dump: must equal the key that wrote it)

  -r  force a new ECS deployment afterwards (tasks read secrets only at start)
  -h  show this help
USAGE
}

RESTART=false
while getopts ":rh" opt; do
    case $opt in
        r) RESTART=true ;;
        h) usage; exit 0 ;;
        *) usage >&2; exit 2 ;;
    esac
done

require aws terraform python3

APP_SECRET=$(tf_output "$SHARED_DIR" app_secret_arn)
GEMINI_SECRET=$(tf_output "$SHARED_DIR" gemini_secret_arn)
REGION=$(cut -d: -f4 <<<"$APP_SECRET")

TMP_DIR=$(mktemp -d)
chmod 700 "$TMP_DIR"
trap 'rm -rf "$TMP_DIR"' EXIT

ask() { # ask <var> <prompt> <secret:true|false>
    local value
    if [[ $3 == true ]]; then
        read -rsp "$2: " value; echo
    else
        read -rp "$2: " value
    fi
    printf '%s' "$value" >"$TMP_DIR/$1"
}

# update_secret <arn> <KEY=file>...
update_secret() {
    local arn=$1; shift
    aws secretsmanager get-secret-value --region "$REGION" --secret-id "$arn" \
        --query SecretString --output text >"$TMP_DIR/current.json"
    python3 -I - "$TMP_DIR/current.json" "$TMP_DIR/next.json" "$@" <<'PY'
import json, sys
current, target, pairs = sys.argv[1], sys.argv[2], sys.argv[3:]
data = json.load(open(current))
changed = []
for pair in pairs:
    key, path = pair.split("=", 1)
    value = open(path).read()
    if value:
        data[key] = value
        changed.append(key)
json.dump(data, open(target, "w"))
print(",".join(changed))
PY
}

ask gemini   "Gemini API key (Enter = keep)" true
ask gid      "Google OAuth client id (Enter = keep)" false
ask gsecret  "Google OAuth client secret (Enter = keep)" true
ask aemail   "First admin email (Enter = keep)" false
ask apass    "First admin password (Enter = keep)" true
ask hashkey  "Email hash key, only for a restored dump (Enter = keep)" true

changed=$(update_secret "$GEMINI_SECRET" "WIKICOOK_AI_API_KEY=$TMP_DIR/gemini")
if [[ -n $changed ]]; then
    aws secretsmanager put-secret-value --region "$REGION" --secret-id "$GEMINI_SECRET" \
        --secret-string "file://$TMP_DIR/next.json" >/dev/null
    log "Updated gemini secret: $changed"
fi

changed=$(update_secret "$APP_SECRET" \
    "WIKICOOK_GOOGLE_CLIENT_ID=$TMP_DIR/gid" \
    "WIKICOOK_GOOGLE_CLIENT_SECRET=$TMP_DIR/gsecret" \
    "WIKICOOK_BOOTSTRAP_ADMIN_EMAIL=$TMP_DIR/aemail" \
    "WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD=$TMP_DIR/apass" \
    "WIKICOOK_EMAIL_HASH_KEY=$TMP_DIR/hashkey")
if [[ -n $changed ]]; then
    aws secretsmanager put-secret-value --region "$REGION" --secret-id "$APP_SECRET" \
        --secret-string "file://$TMP_DIR/next.json" >/dev/null
    log "Updated app secret: $changed"
fi

if [[ $RESTART == true ]]; then
    CLUSTER=$(tf_output "$DEMO_DIR" ecs_cluster_name)
    SERVICE=$(tf_output "$DEMO_DIR" ecs_service_name)
    log "Force new deployment of $SERVICE"
    aws ecs update-service --region "$REGION" --cluster "$CLUSTER" --service "$SERVICE" \
        --force-new-deployment --query 'service.serviceName' --output text
else
    warn "Running tasks keep the old values until the next deployment (rerun with -r)."
fi
