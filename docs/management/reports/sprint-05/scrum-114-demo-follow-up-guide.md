# SCRUM-114 — Hướng dẫn kiểm chứng bổ sung và báo cáo
*Performed by: Lê Quốc Hưng (LqHung06), with Codex preparation assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Ngày soạn: 11/12/2026, ICT (UTC+7). **Trạng thái lúc soạn: hướng dẫn và mẫu trống, chưa chạy.** Cập nhật sau đó: Hưng đã báo kết quả một lượt chạy bổ sung; xem [báo cáo kết quả ngày 11/12](scrum-114-demo-results-2026-12-11.md). Bảng trong hướng dẫn này vẫn là mẫu để dùng cho lượt mới, không phải trạng thái hiện tại của lượt đã báo cáo. Hưng yêu cầu hướng dẫn sau khi xác nhận Standup 02. Kết quả tương lai phải ghi thành một lượt kiểm chứng riêng; không chứng minh đã demo/test trong buổi họp 11/12, 19:15–21:30.

## 1. Mục tiêu và phạm vi
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Chạy production frontend + API Spring + PostgreSQL + Mailpit trên một checkout `origin/main` riêng. Dùng tài khoản giả lập Member / Admin và AI mode `mock`; đây là backend thật với chế độ AI mock, không phải `npm run dev:mock`. Không gọi provider thật, không nghiệm thu ca live 02/14 của SCRUM-103 và không thay thế bộ ≥50 ca chính thức.

Đối chiếu nguồn lúc soạn: main `2497a01d0739e9940b9733c7273e7e913a637184`; [Dockerfile backend](../../../../src/backend/Dockerfile), [Dockerfile frontend](../../../../src/frontend/Dockerfile), [Compose mẫu đã dùng ở retest](../../../test/evidence/scrum-94-2026-12-09/compose.template.json), [routes](../../../../src/frontend/src/app/routes.tsx), [kịch bản demo của nhóm](scrum-111-demo-script.md). Lúc chạy, ghi SHA thực tế: main có thể đã thay đổi.

## 2. Chuẩn bị môi trường riêng
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Mở terminal tại repo WikiCook. Cần Docker Engine đang chạy, Compose v2 có `--wait`, Git và Python 3. Giữ cùng terminal cho các bước để không mất biến `SU2_RUN`. Chạy từng khối; nếu lỗi thì dừng và ghi lại, không ghi Pass.

```bash
docker compose version
docker info > /dev/null
git fetch origin
SU2_STATE="${XDG_STATE_HOME:-$HOME/.local/state}/wikicook-standup02"
mkdir -p "$SU2_STATE"
SU2_RUN="$(mktemp -d "$SU2_STATE/run.XXXXXX")"
chmod 700 "$SU2_RUN"
git worktree add --detach "$SU2_RUN/source" origin/main
```

Tạo cấu hình riêng bằng đoạn sau. Nó không sửa `.env` hoặc Compose của stack WikiCook đang dùng. Mỗi lượt có project, image tags, DB/media volumes và credentials riêng. Ba cổng localhost là **13094** (web), **18084** (API), **18094** (Mailpit); nếu bận, chọn ba cổng trống khác qua các hằng số `WEB_PORT`, `API_PORT`, `MAIL_PORT` trước khi chạy đoạn Python.

```bash
python3 - "$SU2_RUN" <<'PY'
from pathlib import Path
import json, secrets, subprocess, sys
run = Path(sys.argv[1]).resolve()
source = run / 'source'
sha = subprocess.check_output(['git', '-C', str(source), 'rev-parse', 'HEAD'], text=True).strip()
WEB_PORT, API_PORT, MAIL_PORT = 13094, 18084, 18094
project = 'wikicook-su2-' + secrets.token_hex(4)
model = json.loads((source / 'docs/test/evidence/scrum-94-2026-12-09/compose.template.json').read_text())
model['name'] = project
app, web = model['services']['app'], model['services']['web']
app['image'] = f'{project}-app:{sha[:12]}'
web['image'] = f'{project}-web:{sha[:12]}'
app['build'] = {'context': str(source / 'src/backend'), 'labels': {'org.opencontainers.image.revision': sha}}
web['build'] = {'context': str(source / 'src/frontend'), 'labels': {'org.opencontainers.image.revision': sha}}
app['ports'] = [f'127.0.0.1:{API_PORT}:8080']
web['ports'] = [f'127.0.0.1:{WEB_PORT}:80']
model['services']['mailpit']['ports'] = [f'127.0.0.1:{MAIL_PORT}:8025']
app['environment']['WIKICOOK_PUBLIC_BASE_URL'] = f'http://127.0.0.1:{WEB_PORT}'
app['environment']['WIKICOOK_MEDIA_STORAGE'] = 'local'
private = {
    'S94_DATABASE_PASSWORD': secrets.token_hex(24),
    'S94_JWT_SECRET': secrets.token_hex(48),
    'S94_EMAIL_HASH_KEY': secrets.token_hex(48),
    'S94_ADMIN_EMAIL': 'su2-admin@review.local',
    'S94_ADMIN_PASSWORD': 'Su2!' + secrets.token_hex(12),
}
(run / 'private.env').write_text(''.join(f'{key}={value}\n' for key, value in private.items()))
(run / 'private.env').chmod(0o600)
(run / 'compose.json').write_text(json.dumps(model, indent=2) + '\n')
(run / 'source-sha.txt').write_text(sha + '\n')
(run / 'run-metadata.json').write_text(json.dumps({
    'project': project, 'sourceSha': sha, 'aiMode': 'mock',
    'web': f'http://127.0.0.1:{WEB_PORT}', 'api': f'http://127.0.0.1:{API_PORT}',
    'mailpit': f'http://127.0.0.1:{MAIL_PORT}', 'preparationStatus': 'config generated; execution was not started by this setup step',
}, indent=2) + '\n')
print('Đã chuẩn bị cấu hình; xem run-metadata.json để lấy SHA/URL. Chưa chạy kiểm thử.')
PY
```

Khởi động và lưu nhận dạng của lượt chạy:

```bash
docker compose --env-file "$SU2_RUN/private.env" -f "$SU2_RUN/compose.json" config -q
TZ=Asia/Ho_Chi_Minh date --iso-8601=seconds > "$SU2_RUN/start-time.txt"
docker compose --env-file "$SU2_RUN/private.env" -f "$SU2_RUN/compose.json" up -d --build --wait --wait-timeout 300
docker compose --env-file "$SU2_RUN/private.env" -f "$SU2_RUN/compose.json" ps > "$SU2_RUN/services.txt"
docker compose --env-file "$SU2_RUN/private.env" -f "$SU2_RUN/compose.json" images > "$SU2_RUN/images.txt"
cat "$SU2_RUN/source-sha.txt"
```

Build backend có `-DskipTests`; build frontend có `tsc -b` và Vite. Khởi động thành công không có nghĩa JUnit/Vitest hoặc các ca chức năng đã pass. Nếu build/health thất bại, giữ lỗi này như lỗi môi trường/build cần phân loại; các bước chưa thể chạy ghi **Blocked**.

## 3. Thực hiện bằng trình duyệt
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Nếu không đổi cổng: mở web `http://127.0.0.1:13094`, Mailpit `http://127.0.0.1:18094`. Xem hai dòng `S94_ADMIN_EMAIL`/`S94_ADMIN_PASSWORD` trong `private.env` **ở máy mình**, không gửi file đó vào chat/report.

Chuẩn bị ba phiên trình duyệt riêng: `author` (Member), `admin` và `cook` (Member khác author). Dùng địa chỉ kiểm thử như `su2-author@review.local`, `su2-cook@review.local`; đăng ký và mở email xác minh tương ứng trong Mailpit. Chuẩn bị một ảnh PNG/JPEG/WebP thật ≤5 MB.

Trước wizard, đăng nhập Admin và mở `/admin/taxonomy`. Nếu danh mục còn trống, tạo một **category đang hoạt động**, ví dụ “Canh kiểm chứng SU2”. Việc tạo fixture chỉ thực hiện trên stack riêng này. Nếu lựa chọn nền tảng khác còn thiếu, ghi nhận setup bị Blocked thay vì sửa DB dùng chung.

| ID | Thao tác | Expected để so sánh | Actual / kết quả (mẫu chưa điền) |
| --- | --- | --- | --- |
| SU2-SM01 | Mở web; kiểm tra `/actuator/health` qua web; ghi SHA và dịch vụ. | Web và API sẵn sàng; biết chính xác build đang chạy. | Chưa chạy |
| SU2-SM02 | Đăng ký author và cook, xác minh từng email qua Mailpit rồi đăng nhập. | Xác minh thành công; hai Member có session riêng. | Chưa chạy |
| SU2-SM03 | Author mở `/recipes/new`; tên “Canh rau SU2 <mã riêng>”, mô tả, ẩm thực/danh mục/phương pháp/độ khó, sơ chế 5 phút + nấu 15 phút, 2 khẩu phần; tải ảnh bìa; chọn/đề xuất nguyên liệu với lượng và đơn vị hợp lệ; thêm ít nhất một bước. Lưu nháp, tải lại và mở từ `/me/recipes`. | Nội dung và ảnh được lưu, bản nháp mở lại đúng; chưa xuất bản. Dụng cụ/thẻ/video là tùy chọn. | Chưa chạy |
| SU2-SM04 | Trong editor dùng DevTools → Network → Offline; sửa tên/ghi chú, lưu; chuyển Online và xử lý lựa chọn khôi phục nếu có. | Bản sửa không mất; trạng thái lưu/đồng bộ phản ánh kết quả; xác nhận lại server sau đồng bộ. Nếu cần, lưu tên trước/sau và ảnh dialog. | Chưa chạy |
| SU2-SM05 | Hoàn tất các trường bắt buộc; tại Xem lại chọn Gửi duyệt và xác nhận. | Trạng thái `PENDING`, bản gửi duyệt chỉ đọc; không ghi nhầm `PENDING_REVIEW`. | Chưa chạy |
| SU2-SM06 | Phiên Admin mở `/admin/moderation`, vào đúng công thức, kiểm tra ảnh và approve. | Ảnh hiển thị; công thức được xuất bản; không dùng tài khoản author để tự thay vai. | Chưa chạy |
| SU2-SM07 | Phiên khách tìm đúng tên ở `/search`, mở chi tiết `/recipes/:id`. | Công thức đã duyệt tìm được và có chi tiết/ảnh/nguyên liệu/bước nấu; ghi id thực. | Chưa chạy |
| SU2-SM08 | Member lưu công thức vào bookmark/collection, mở mục Đã lưu, bỏ lưu rồi kiểm tra lại. | Trạng thái lưu và danh sách cập nhật đúng cho tài khoản đang dùng. | Chưa chạy |
| SU2-SM09 | Từ chi tiết thêm công thức vào tuần tương lai của Meal Planner; dùng luồng gửi nguyên liệu sang danh sách đi chợ; tick một mục. | Công thức/khẩu phần/slot đúng, import tạo dữ liệu thực và tick cập nhật tiến độ. Ghi rõ phần nào chưa chạy được. | Chưa chạy |
| SU2-SM10 | Cook mở “Bắt đầu nấu”, đi qua các bước; quay lại chi tiết và gửi rating/comment bằng tài khoản không phải tác giả. | Các bước hoạt động; review được lưu và xuất hiện đúng tác giả. Timer chỉ ghi Pass nếu đã tạo bước có timer và thực sự kiểm tra. | Chưa chạy |
| SU2-EXT090 | Kiểm tra build có nutrition/allergen 090 không trước khi thử. | Nếu #143 chưa merge hoặc block chưa có trên build, ghi Not available/Blocked vì phụ thuộc, không ghi 090 Pass. Nếu đã có, bổ sung ca/dữ liệu/expected và actual cụ thể. | Chưa chạy |

Đây là smoke hỗ trợ ba luồng demo, không phải kết luận “10 nhóm đều đạt”, “50 ca đã chạy” hoặc một lần rehearsal đã được nhóm chứng kiến. Không gọi một bước Pass nếu chỉ nhìn thấy nút mà chưa thực hiện và so kết quả. Nếu gặp lỗi chức năng trong điều kiện kiểm thử hợp lệ, giữ bằng chứng, tạo Jira **Bug** với key thật và liên kết retest; lỗi môi trường/thiếu dữ liệu được phân loại riêng.

## 4. Mẫu gửi lại để ghi báo cáo
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Không cần gửi log dài. Điền metadata và mỗi bước một dòng; chưa rõ thì ghi rõ, không ước đoán thành Pass.

```text
Lượt kiểm chứng bổ sung SCRUM-114 (không phải kết quả trong họp)
Ngày/giờ bắt đầu–kết thúc (ICT): ...
Người trực tiếp thao tác / người quan sát: ...
SHA (source-sha.txt); tag nếu có: ...
Môi trường: Docker Compose riêng / production frontend / API thật / DB sạch
AI mode: mock (không có kết quả provider thật)
Trình duyệt / kích thước cửa sổ: ...
SU2-SM01: Pass / Fail / Blocked / Not run — actual: ... — evidence: ... — Bug nếu có: ...
SU2-SM02: ...
...
SU2-SM10: ...
SU2-EXT090: ...
Tệp bổ trợ: services.txt, images.txt, ảnh đã chọn/che thông tin nhạy cảm
Kết luận trong phạm vi đã chạy: ...
Phần chưa chạy / cần retest và người hỗ trợ: ...
```

Kết thúc lượt và dừng **đúng project riêng**:

```bash
TZ=Asia/Ho_Chi_Minh date --iso-8601=seconds > "$SU2_RUN/end-time.txt"
docker compose --env-file "$SU2_RUN/private.env" -f "$SU2_RUN/compose.json" down
```

Lệnh `down` giữ DB/media volumes để có thể xem lại; chỉ xóa chúng khi đã lưu đủ bằng chứng và chủ động chọn xóa đúng project kiểm thử. Giữ thư mục `SU2_RUN` và giá trị đường dẫn cho đến khi báo cáo xong. Không dùng `down -v` trên stack WikiCook chung. Không đưa private.env, cookie, JWT, mật khẩu hoặc key vào tài liệu.

**Mức kiểm tra của chính hướng dẫn:** 4 đoạn shell đã qua `bash -n`, đoạn Python đã compile và chạy tạo cấu hình tạm, và `docker compose config -q` đã pass với Compose 2.40.3+ds1-0ubuntu1~24.04.1; cấu hình/credentials tạm đã xóa; không có Docker build, chạy container, demo hay test người dùng nào được suy ra từ việc soạn hướng dẫn. Duy review biên bản và kết quả bổ sung theo phạm vi riêng.
