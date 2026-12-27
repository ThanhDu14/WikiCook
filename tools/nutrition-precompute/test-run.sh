#!/usr/bin/env bash
# Run without Docker, a database, or an AI key. Record exactly what each worker would receive.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
export capture
capture="$(mktemp -d)"
trap 'rm -rf "$capture"' EXIT
export PATH="$capture:$PATH"
cat >"$capture/docker" <<'STUB'
#!/usr/bin/env bash
set -euo pipefail
for arg in "$@"; do
  case "$arg" in
    WIKICOOK_AI_NUTRITION_PRECOMPUTE_*=*) export "${arg?}" ;;
  esac
done
printf '%s %s %s %s\n' "$WIKICOOK_AI_NUTRITION_PRECOMPUTE_SHARD" "$WIKICOOK_AI_NUTRITION_PRECOMPUTE_SHARDS" \
    "$WIKICOOK_AI_NUTRITION_PRECOMPUTE_LIMIT" "$WIKICOOK_AI_NUTRITION_PRECOMPUTE_BATCH_SIZE" >> "$capture/jobs"
exit "${mock_status:-0}"
STUB
chmod +x "$capture/docker"
check_split() {
  local limit=$1 workers=$2 active=$3
  : > "$capture/jobs"
  bash "$here/run.sh" "$limit" 10 "$workers"
  sort -n "$capture/jobs" | awk -v limit="$limit" -v n="$active" '
    $1 != NR-1 || $2 != n || $3 <= 0 || $4 != 10 { bad=1 }
    $3 != int(limit/n) + ($1 < limit%n) { bad=1 }
    { sum += $3 }
    END { if (bad || NR != n || sum+0 != limit) exit 1 }
  ' || { echo "Incorrect split for $limit recipes and $workers workers" >&2; exit 1; }
}
check_split 1 8 1
check_split 3 8 3
check_split 100 8 8
check_split 96 8 8
check_split 100 1 1
for n in {1..8}; do
  check_split 17 "$n" "$n"
done
check_split 0 8 0
for invalid in -1 abc 1+2 2147483648; do
  status=0
  bash "$here/run.sh" "$invalid" 10 2 2>/dev/null || status=$?
  [[ "$status" == 64 ]]
done
status=0
mock_status=2 bash "$here/run.sh" 5 10 3 || status=$?
[[ "$status" == 2 ]]
echo 'OK: splits, input validation and worker exit status'
