#!/usr/bin/env bash
# deploy-backend.sh — build image wikicook-app, push lên ECR, cập nhật ECS bằng Terraform.
set -Eeuo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")" && pwd -P)
# shellcheck source=lib.sh
. "$SCRIPT_DIR/lib.sh"

usage() {
    cat <<'USAGE'
Usage: deploy-backend.sh [-t TAG] [-y] [-h]

  -t TAG  image tag (default: short git SHA, plus a timestamp when the tree is dirty;
          ECR tags are immutable, so every build gets a new tag)
  -y      terraform apply -auto-approve
  -h      show this help

Steps: docker build src/backend → push to the ECR repo of the shared environment →
write app_image_tag to terraform/environments/demo/image.auto.tfvars → terraform apply →
wait until the ECS service is stable (circuit breaker rolls back a broken image).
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

require aws docker terraform git

if [[ -z $TAG ]]; then
    TAG=$(git -C "$ROOT_DIR" rev-parse --short=12 HEAD)
    if [[ -n $(git -C "$ROOT_DIR" status --porcelain -- src/backend) ]]; then
        TAG="$TAG-dirty-$(date +%Y%m%d%H%M%S)"
    fi
fi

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
log "Backend $TAG is live: $(tf_output "$DEMO_DIR" site_url)"
