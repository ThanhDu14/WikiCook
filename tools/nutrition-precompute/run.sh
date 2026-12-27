#!/usr/bin/env bash
# Tính trước dinh dưỡng cho các công thức đã đăng chưa có số liệu, mới nhất trước (spec 090, research R3).
#   tools/nutrition-precompute/run.sh [số món = 100] [số món mỗi lần gọi AI = 10, tối đa 20]
# Dùng WIKICOOK_AI_API_KEY trong src/backend/.env (chế độ live). Chạy trong container riêng, app vẫn hoạt động.
# Chạy lại lúc nào cũng được: món đã có số liệu được bỏ qua. Mã thoát 2 = dừng sớm (hết quota hoặc AI lỗi liên tục).
set -euo pipefail
cd "$(dirname "$0")/../.."
exec docker compose run --rm --no-deps \
  -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_LIMIT="${1:-100}" \
  -e WIKICOOK_AI_NUTRITION_PRECOMPUTE_BATCH_SIZE="${2:-10}" \
  -e WIKICOOK_AI_NUTRITION_WORKER_ENABLED=false \
  app
