#!/usr/bin/env bash
# Tính trước dinh dưỡng cho các công thức đã đăng chưa có số liệu, mới nhất trước (spec 090, research R3).
#   tools/nutrition-precompute/run.sh [số món = 100] [số món mỗi lần gọi AI = 10, tối đa 20] [số tiến trình = 1, tối đa 8]
# Dùng WIKICOOK_AI_API_KEY trong src/backend/.env (chế độ live). Chạy trong container riêng, app vẫn hoạt động.
# Chia giới hạn cho các tiến trình theo id. Nếu một phần thiếu món, tổng thực tế có thể thấp hơn giới hạn.
# Các tiến trình dùng chung khoảng cách giữa các lần gửi (mặc định 4 giây) và hạn mức dinh dưỡng trong ngày qua PostgreSQL.
# Chạy lại lúc nào cũng được: món đã có số liệu được bỏ qua. Mã thoát 2 = dừng sớm (hết quota hoặc AI lỗi liên tục).
set -euo pipefail
cd "$(dirname "$0")/../.."
limit="${1:-100}" batch="${2:-10}" shards="${3:-1}"
[[ "$shards" =~ ^[1-8]$ ]] || { echo "Số tiến trình phải từ 1 đến 8" >&2; exit 64; }

if [[ ! "$limit" =~ ^(0|[1-9][0-9]{0,9})$ ]] || ((limit > 2147483647)); then
  echo "Số món phải là số nguyên từ 0 đến 2147483647" >&2
  exit 64
fi
((limit > 0)) || exit 0
# Keep every id eligible even when there are fewer recipes requested than workers.
if ((limit < shards)); then shards=$limit; fi

pids=()
for ((shard = 0; shard < shards; shard++)); do
  share=$((limit / shards + (shard < limit % shards)))
  docker compose run --rm --no-deps -T \
    -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_LIMIT="$share" \
    -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_BATCH_SIZE="$batch" \
    -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_SHARD="$shard" \
    -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_SHARDS="$shards" \
    -e WIKICOOK_AI_NUTRITION_WORKER_ENABLED=false \
    app </dev/null > >(sed -u "s/^/[$((shard + 1))\/$shards] /") 2>&1 &
  pids+=($!)
done

status=0
for pid in "${pids[@]}"; do
  wait "$pid" || { code=$?; ((code > status)) && status=$code; }
done
exit "$status"
