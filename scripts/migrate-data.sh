#!/usr/bin/env bash
# migrate-data.sh — đưa dữ liệu local (docker compose) lên môi trường demo:
#   1. pg_dump DB local + nén ảnh bìa công thức (volume media) → s3://<media-bucket>/imports/<stamp>/
#   2. Task ECS chạy một lần trong lớp app: pg_restore vào RDS, giải nén ảnh vào EFS
#   3. (tuỳ chọn) sync avatar / Cooksnap từ bucket media cũ sang bucket media mới
# RDS ở lớp data không ra được internet và chỉ nhận kết nối từ SG app, nên restore phải chạy trong VPC.
set -Eeuo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")" && pwd -P)
# shellcheck source=lib.sh
. "$SCRIPT_DIR/lib.sh"

usage() {
    cat <<'USAGE'
Usage: migrate-data.sh [-c DB_CONTAINER] [-v MEDIA_VOLUME] [-b OLD_MEDIA_BUCKET] [-f] [-h]

  -c  local PostgreSQL container           (default: wikicook-db-1)
  -v  local media volume (recipe covers)   (default: wikicook_media)
  -b  old media bucket to copy avatars/, cooksnaps/, hidden/ from (default: none)
  -f  restore even if the RDS database already has tables
  -h  show this help

Run it while the ECS service is at 0 tasks (app_desired_count = 0): the app runs Flyway on start
and would create the schema before the dump is restored.
The email hash key in the app secret must be the one that wrote the dump (scripts/set-secrets.sh).
USAGE
}

DB_CONTAINER=wikicook-db-1
MEDIA_VOLUME=wikicook_media
OLD_BUCKET=""
FORCE=false
while getopts ":c:v:b:fh" opt; do
    case $opt in
        c) DB_CONTAINER=$OPTARG ;;
        v) MEDIA_VOLUME=$OPTARG ;;
        b) OLD_BUCKET=$OPTARG ;;
        f) FORCE=true ;;
        h) usage; exit 0 ;;
        *) usage >&2; exit 2 ;;
    esac
done

require aws docker terraform python3

CLUSTER=$(tf_output "$DEMO_DIR" ecs_cluster_name)
SERVICE=$(tf_output "$DEMO_DIR" ecs_service_name)
BUCKET=$(tf_output "$DEMO_DIR" media_bucket)
LOG_GROUP=$(tf_output "$DEMO_DIR" app_log_group)
SUBNET=$(tf_output "$DEMO_DIR" app_subnet_id)
SG=$(tf_output "$DEMO_DIR" app_security_group_id)
EXEC_ROLE=$(tf_output "$DEMO_DIR" ecs_execution_role_arn)
TASK_ROLE=$(tf_output "$DEMO_DIR" ecs_task_role_arn)
EFS_ID=$(tf_output "$DEMO_DIR" efs_file_system_id)
EFS_AP=$(tf_output "$DEMO_DIR" efs_access_point_id)
DB_ENDPOINT=$(tf_output "$DEMO_DIR" db_endpoint)
DB_NAME=$(tf_output "$DEMO_DIR" db_name)
DB_SECRET=$(tf_output "$DEMO_DIR" db_master_secret_arn)
REGION=$(cut -d: -f4 <<<"$DB_SECRET")

counts=$(aws ecs describe-services --region "$REGION" --cluster "$CLUSTER" --services "$SERVICE" \
    --query 'services[0].[desiredCount,runningCount,pendingCount]' --output text)
read -r desired running pending <<<"$counts"
[[ $desired == 0 && $running == 0 && $pending == 0 ]] \
    || die "Stop $SERVICE before migration (desired=$desired running=$running pending=$pending). Set app_desired_count = 0 and apply first."

TMP_DIR=$(mktemp -d)
chmod 700 "$TMP_DIR"
FAMILY="${CLUSTER%-cluster}-migrate"
STAMP=$(date +%Y%m%d%H%M%S)
PREFIX="imports/$STAMP"
cleanup() {
    rm -rf "$TMP_DIR"
    aws s3 rm --region "$REGION" --recursive --quiet "s3://$BUCKET/$PREFIX/" || true
}
trap cleanup EXIT

log "Dump $DB_CONTAINER"
docker exec "$DB_CONTAINER" sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc --no-owner --no-acl' >"$TMP_DIR/db.dump"
log "  $(du -h "$TMP_DIR/db.dump" | cut -f1)"

log "Pack volume $MEDIA_VOLUME"
docker run --rm -v "$MEDIA_VOLUME:/m:ro" alpine tar -C /m -czf - . >"$TMP_DIR/media.tar.gz"
log "  $(du -h "$TMP_DIR/media.tar.gz" | cut -f1)"

log "Upload to s3://$BUCKET/$PREFIX/"
aws s3 cp --region "$REGION" --quiet "$TMP_DIR/db.dump" "s3://$BUCKET/$PREFIX/db.dump"
aws s3 cp --region "$REGION" --quiet "$TMP_DIR/media.tar.gz" "s3://$BUCKET/$PREFIX/media.tar.gz"
DUMP_URL=$(aws s3 presign --region "$REGION" "s3://$BUCKET/$PREFIX/db.dump" --expires-in 1800)
MEDIA_URL=$(aws s3 presign --region "$REGION" "s3://$BUCKET/$PREFIX/media.tar.gz" --expires-in 1800)

# Lệnh chạy trong container postgres:16-alpine (pg_restore cùng major với DB local)
cat >"$TMP_DIR/restore.sh" <<'SH'
set -eu
apk add --no-cache curl >/dev/null
curl -fsS -o /tmp/db.dump "$DUMP_URL"
curl -fsS -o /tmp/media.tar.gz "$MEDIA_URL"
export PGUSER="$DB_USER" PGPASSWORD="$DB_PASSWORD" PGSSLMODE=require
tables=$(psql -Atc "select count(*) from pg_tables where schemaname = 'public'")
if [ "$tables" != "0" ] && [ "$FORCE" != "true" ]; then
    echo "database $PGDATABASE already has $tables tables; rerun with -f to restore anyway" >&2
    exit 3
fi
echo "pg_restore start"
pg_restore --no-owner --no-acl --exit-on-error -d "$PGDATABASE" /tmp/db.dump
echo "pg_restore done"
psql -Atc "select 'recipes=' || count(*) from recipes"
psql -Atc "select 'recipe_embeddings=' || count(*) from recipe_embeddings"
psql -Atc "select 'flyway_latest=' || version from flyway_schema_history order by installed_rank desc limit 1"
psql -Atc "select 'extensions=' || string_agg(extname || ' ' || extversion, ', ') from pg_extension"
tar -xozf /tmp/media.tar.gz -C /media
echo "media_files=$(find /media -type f | wc -l)"
SH

python3 -I - "$TMP_DIR" <<PY
import json, sys
tmp = sys.argv[1]
task = {
    "family": "$FAMILY",
    "requiresCompatibilities": ["FARGATE"],
    "networkMode": "awsvpc",
    "cpu": "512",
    "memory": "1024",
    "executionRoleArn": "$EXEC_ROLE",
    "taskRoleArn": "$TASK_ROLE",
    "volumes": [{
        "name": "media",
        "efsVolumeConfiguration": {
            "fileSystemId": "$EFS_ID",
            "transitEncryption": "ENABLED",
            "authorizationConfig": {"accessPointId": "$EFS_AP", "iam": "ENABLED"},
        },
    }],
    "containerDefinitions": [{
        "name": "migrate",
        "image": "public.ecr.aws/docker/library/postgres:16-alpine",
        "essential": True,
        "entryPoint": ["sh", "-c"],
        "command": [open(f"{tmp}/restore.sh").read()],
        "environment": [
            {"name": "PGHOST", "value": "${DB_ENDPOINT%:*}"},
            {"name": "PGPORT", "value": "${DB_ENDPOINT##*:}"},
            {"name": "PGDATABASE", "value": "$DB_NAME"},
            {"name": "FORCE", "value": "$FORCE"},
        ],
        "secrets": [
            {"name": "DB_USER", "valueFrom": "$DB_SECRET:username::"},
            {"name": "DB_PASSWORD", "valueFrom": "$DB_SECRET:password::"},
        ],
        "mountPoints": [{"sourceVolume": "media", "containerPath": "/media"}],
        "logConfiguration": {
            "logDriver": "awslogs",
            "options": {
                "awslogs-group": "$LOG_GROUP",
                "awslogs-region": "$REGION",
                "awslogs-stream-prefix": "migrate",
            },
        },
    }],
}
json.dump(task, open(f"{tmp}/taskdef.json", "w"))
PY

# Presigned URL chỉ truyền qua override lúc chạy, không lưu trong task definition
python3 -I - "$TMP_DIR/overrides.json" "$DUMP_URL" "$MEDIA_URL" <<'PY'
import json, sys
path, dump_url, media_url = sys.argv[1:]
json.dump({"containerOverrides": [{"name": "migrate", "environment": [
    {"name": "DUMP_URL", "value": dump_url},
    {"name": "MEDIA_URL", "value": media_url},
]}]}, open(path, "w"))
PY

log "Register task definition $FAMILY"
TASK_DEF=$(aws ecs register-task-definition --region "$REGION" --cli-input-json "file://$TMP_DIR/taskdef.json" \
    --query 'taskDefinition.taskDefinitionArn' --output text)

log "Run migration task"
TASK_ARN=$(aws ecs run-task --region "$REGION" --cluster "$CLUSTER" --launch-type FARGATE \
    --task-definition "$TASK_DEF" \
    --network-configuration "awsvpcConfiguration={subnets=[$SUBNET],securityGroups=[$SG],assignPublicIp=DISABLED}" \
    --overrides "file://$TMP_DIR/overrides.json" \
    --query 'tasks[0].taskArn' --output text)
log "  $TASK_ARN"
aws ecs wait tasks-stopped --region "$REGION" --cluster "$CLUSTER" --tasks "$TASK_ARN"

EXIT_CODE=$(aws ecs describe-tasks --region "$REGION" --cluster "$CLUSTER" --tasks "$TASK_ARN" \
    --query 'tasks[0].containers[0].exitCode' --output text)
REASON=$(aws ecs describe-tasks --region "$REGION" --cluster "$CLUSTER" --tasks "$TASK_ARN" \
    --query 'tasks[0].stoppedReason' --output text)

log "Task log"
aws logs get-log-events --region "$REGION" --log-group-name "$LOG_GROUP" \
    --log-stream-name "migrate/migrate/${TASK_ARN##*/}" --query 'events[].message' --output text \
    | tr '\t' '\n' || warn "no log stream (task may have failed before starting: $REASON)"

aws ecs deregister-task-definition --region "$REGION" --task-definition "$TASK_DEF" >/dev/null
[[ $EXIT_CODE == 0 ]] || die "migration task exited with '$EXIT_CODE' ($REASON)"

if [[ -n $OLD_BUCKET ]]; then
    for prefix in avatars cooksnaps hidden; do
        log "Sync s3://$OLD_BUCKET/$prefix/ → s3://$BUCKET/$prefix/"
        aws s3 sync --region "$REGION" --only-show-errors "s3://$OLD_BUCKET/$prefix/" "s3://$BUCKET/$prefix/"
    done
fi

log "Done. Next: set app_desired_count = 1 in terraform/environments/demo/terraform.tfvars and terraform apply."
