#!/usr/bin/env bash
# lib.sh — hàm dùng chung cho các script deploy (source, không chạy trực tiếp).

ROOT_DIR=$(cd -- "$(dirname -- "$(readlink -f -- "${BASH_SOURCE[0]}")")/.." && pwd -P)
# shellcheck disable=SC2034
SHARED_DIR="$ROOT_DIR/terraform/environments/shared"
# shellcheck disable=SC2034
DEMO_DIR="$ROOT_DIR/terraform/environments/demo"

log()  { printf '\033[1;34m==>\033[0m %s\n' "$*"; }
warn() { printf '\033[1;33mWARN:\033[0m %s\n' "$*" >&2; }
die()  { printf '\033[1;31mERROR:\033[0m %s\n' "$*" >&2; exit 1; }

require() {
    local cmd
    for cmd in "$@"; do
        command -v "$cmd" >/dev/null 2>&1 || die "missing command: $cmd"
    done
}

# tf_output <env-dir> <name>
tf_output() {
    terraform -chdir="$1" output -raw "$2" 2>/dev/null || die "cannot read output '$2' from $1 (applied and initialised?)"
}
