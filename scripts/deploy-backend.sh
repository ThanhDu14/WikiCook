#!/usr/bin/env bash
# deploy-backend.sh — build image wikicook-app, push lên ECR, cập nhật ECS bằng Terraform.
set -Eeuo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")" && pwd -P)
# shellcheck source=lib.sh
. "$SCRIPT_DIR/lib.sh"

usage() {
    cat <<'USAGE'
Usage: deploy-backend.sh [-t TAG] [-y] [-h]

  -t TAG  unused immutable ECR tag (default: Git SHA, optional dirty marker and unique build ID)
  -y      terraform apply -auto-approve
  -h      show this help

Steps: docker build src/backend → push to the ECR repo of the shared environment →
write app_image_tag to terraform/environments/demo/image.auto.tfvars → terraform apply →
verify the ECS deployment and running images. Zero tasks means staged for migration.
USAGE
}

TAG=""
AUTO_APPROVE=()
while getopts ":t:yh" opt; do
    case $opt in
        t) TAG=$OPTARG ;;
        y) AUTO_APPROVE=(-auto-approve) ;;
        h) usage; exit 0 ;;
        *) usage >&2; exit 2 ;;
    esac
done

require aws docker terraform git python3

if [[ -z $TAG ]]; then
    TAG=$(git -C "$ROOT_DIR" rev-parse --short=12 HEAD)
    if [[ -n $(git -C "$ROOT_DIR" status --porcelain -- src/backend) ]]; then
        TAG="$TAG-dirty"
    fi
    TAG="$TAG-$(python3 -I -c 'import uuid; print(uuid.uuid4().hex[:16])')"
fi
[[ $TAG =~ ^[a-zA-Z0-9_][a-zA-Z0-9_.-]{0,127}$ ]] || die "invalid image tag"

REPO_URL=$(tf_output "$SHARED_DIR" ecr_repository_url)
REGISTRY=${REPO_URL%%/*}
REGION=$(cut -d. -f4 <<<"$REGISTRY")
IMAGE="$REPO_URL:$TAG"

log "Login to $REGISTRY"
aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REGISTRY"

log "Build $IMAGE"
docker build --platform linux/amd64 -t "$IMAGE" "$ROOT_DIR/src/backend"

log "Push $IMAGE"
docker push "$IMAGE"

log "Write app_image_tag = $TAG"
printf 'app_image_tag = "%s"\n' "$TAG" >"$DEMO_DIR/image.auto.tfvars"

log "terraform apply (demo)"
terraform -chdir="$DEMO_DIR" apply "${AUTO_APPROVE[@]}" -var="app_image_tag=$TAG"

CLUSTER=$(tf_output "$DEMO_DIR" ecs_cluster_name)
SERVICE=$(tf_output "$DEMO_DIR" ecs_service_name)
log "Waiting for $SERVICE to become stable (first start runs Flyway, a few minutes)"
aws ecs wait services-stable --region "$REGION" --cluster "$CLUSTER" --services "$SERVICE"
# The waiter also succeeds after a rollback and when both counts are zero.
EXPECTED=$(tf_output "$DEMO_DIR" ecs_task_definition_arn)
DESIRED=$(tf_output "$DEMO_DIR" ecs_desired_count)
state=$(aws ecs describe-services --region "$REGION" --cluster "$CLUSTER" --services "$SERVICE" \
    --query 'services[0].[taskDefinition,desiredCount,runningCount,pendingCount]' --output text)
read -r revision desired running pending <<<"$state"
[[ $revision == "$EXPECTED" ]] || die "Unexpected ECS revision $revision (expected $EXPECTED). Check rollback events."
[[ $DESIRED =~ ^[0-9]+$ && $desired == "$DESIRED" && $running == "$DESIRED" && $pending == 0 ]] \
    || die "Unexpected ECS counts: desired=$desired running=$running pending=$pending (expected $DESIRED)"
if [[ $DESIRED == 0 ]]; then
    log "Backend $TAG staged with zero tasks. Complete migration before starting the service."
    exit 0
fi

# Inspect only the revision and app image, never task environment variables.
tasks=$(aws ecs list-tasks --region "$REGION" --cluster "$CLUSTER" --service-name "$SERVICE" \
    --desired-status RUNNING --query 'taskArns' --output text)
mapfile -t arns < <(tr '\t' '\n' <<<"$tasks" | sed '/^$/d')
[[ ${#arns[@]} == "$DESIRED" ]] || die "Expected $DESIRED running tasks, found ${#arns[@]}"
for arn in "${arns[@]}"; do
    actual=$(aws ecs describe-tasks --region "$REGION" --cluster "$CLUSTER" --tasks "$arn" \
        --query "tasks[0].[taskDefinitionArn,lastStatus,containers[?name=='app'].image | [0]]" --output text)
    read -r task_revision status image <<<"$actual"
    [[ $task_revision == "$EXPECTED" && $status == RUNNING && $image == "$IMAGE" ]] \
        || die "Task $arn does not match the requested deployment ($EXPECTED, $IMAGE)"
done
SITE=$(tf_output "$DEMO_DIR" site_url)
log "Backend $TAG is live: $SITE"
