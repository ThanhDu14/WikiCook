# WikiCook — Hạ tầng AWS (Terraform)

Bản demo chạy 1 AZ ở `ap-southeast-1`, tên miền `wikicook.thanhdu.click`. Sơ đồ: `docs/analysis-and-design/aws-deployment.drawio`.

```
Users → Route 53 → CloudFront (+ACM, WAF tuỳ chọn)
          ├─ /*        → S3 web   (OAC)
          ├─ /media/*  → S3 media (OAC, chỉ avatars/ và cooksnaps/)
          └─ /api/*    → VPC origin → ALB internal → ECS Fargate (wikicook-app)
                                                      ├─ RDS PostgreSQL 16 + pgvector (lớp data)
                                                      ├─ EFS (ảnh bìa công thức)
                                                      ├─ S3 media qua Gateway Endpoint
                                                      ├─ Lambda AI qua Interface Endpoint → Gemini
                                                      └─ NAT → Google OAuth, ECR, Logs, Secrets, SES
```

## Cấu trúc

```
terraform/
├── bootstrap/                 # S3 bucket chứa state (chạy 1 lần, state local)
├── environments/
│   ├── shared/                # sống lâu: ECR, ACM, SES, Secrets Manager, Budget
│   └── demo/                  # dựng/huỷ theo buổi demo: VPC, ALB, ECS, RDS, EFS, Lambda, CloudFront…
└── modules/
    ├── vpc/  security-group/  vpc-endpoints/
    ├── alb/  ecs/  efs/  rds/  lambda-ai/
    ├── s3/  cloudfront/  route53/  waf/
    ├── acm/  ses/  ecr/  secrets/
    └── monitoring/  budget/
scripts/
├── deploy-backend.sh          # build image → ECR → terraform apply demo → chờ ECS ổn định
├── deploy-frontend.sh         # build SPA → S3 web → invalidate CloudFront
├── migrate-data.sh            # DB local → RDS, ảnh bìa → EFS, avatar/Cooksnap → S3 media mới
└── set-secrets.sh             # Gemini key, Google OAuth, admin đầu tiên
```

`shared` tách riêng vì xác thực ACM/DKIM và SES sandbox cần thời gian, và secret (JWT, email hash key) phải giữ nguyên giữa các lần dựng lại `demo`.

## Triển khai

Cần: Terraform ≥ 1.10, AWS CLI v2 (đã `aws configure`), Docker, Node 22, Python 3.

```bash
# 0. State bucket (1 lần)
terraform -chdir=terraform/bootstrap init
terraform -chdir=terraform/bootstrap apply
export STATE_BUCKET=$(terraform -chdir=terraform/bootstrap output -raw state_bucket_name)
export AWS_REGION=ap-southeast-1

# 1. shared — làm trước buổi demo vài ngày
cd terraform/environments/shared
cp terraform.tfvars.example terraform.tfvars   # điền email
terraform init -reconfigure -backend-config="bucket=${STATE_BUCKET}" -backend-config="region=${AWS_REGION}"
terraform apply
cd -
#   → bấm link xác minh trong mail SES gửi tới từng ses_test_recipients

# 2. Secrets (Gemini, Google OAuth, admin)
./scripts/set-secrets.sh

# 3. demo — lần đầu deploy-backend tạo luôn toàn bộ stack demo (~15–20 phút, RDS lâu nhất)
cd terraform/environments/demo
cp terraform.tfvars.example terraform.tfvars   # điền state_bucket, alarm_emails
terraform init -reconfigure -backend-config="bucket=${STATE_BUCKET}" -backend-config="region=${AWS_REGION}"
cd -
```

**Chọn cách khởi tạo database trước lần deploy backend đầu tiên.** Theo mặc định ECS chạy một task và Flyway tạo bảng ngay khi ứng dụng khởi động. Dừng task sau đó vẫn để lại các bảng này.

- **Cài mới** — Giữ số task mặc định và bỏ qua bước khôi phục dữ liệu.
- **Khôi phục bản dump local** — Đặt `app_desired_count = 0` trong `terraform/environments/demo/terraform.tfvars` ngay bây giờ. Sau lệnh bên dưới, kiểm tra thông báo `staged with zero tasks` rồi nhập dữ liệu trước khi bật ứng dụng.

```bash
./scripts/deploy-backend.sh
```

Tag mặc định ghép Git SHA với mã riêng cho mỗi lần build để có thể deploy lại cùng commit. Nếu dùng `-t`, chọn tag chưa tồn tại trong ECR. Script kiểm tra revision, số task và image đang chạy trước khi báo thành công. Tài khoản triển khai cần các quyền `ecs:DescribeServices`, `ecs:ListTasks` và `ecs:DescribeTasks`.

### Khôi phục dữ liệu local (tùy chọn, chỉ khi RDS trống)

Dùng đúng email hash key đã ghi dữ liệu gốc. Nếu Flyway đã tạo bảng, dừng lại và kiểm tra database đích. Cờ `-f` chỉ bỏ qua kiểm tra bảng, không làm sạch schema. Tránh dùng cờ này khi nhập lần đầu.

```bash
./scripts/set-secrets.sh
./scripts/migrate-data.sh
```

Script tải bản dump và ảnh bìa tạm lên S3, khôi phục vào RDS và EFS rồi dọn các tệp tạm. Để đồng bộ cả avatar và Cooksnap, thêm `-b <old-media-bucket>` vào lệnh migrate. Chỉ sau khi khôi phục thành công và kiểm tra số bản ghi, đổi `app_desired_count = 1` trong `terraform/environments/demo/terraform.tfvars` rồi chạy:

```bash
terraform -chdir=terraform/environments/demo apply
aws ecs wait services-stable --cluster "$(terraform -chdir=terraform/environments/demo output -raw ecs_cluster_name)" --services "$(terraform -chdir=terraform/environments/demo output -raw ecs_service_name)"
```

Đối chiếu revision đang chạy với `terraform -chdir=terraform/environments/demo output -raw ecs_task_definition_arn` trước khi tiếp tục.

### Triển khai frontend

```bash
./scripts/deploy-frontend.sh
```

Mở https://wikicook.thanhdu.click.

### Sau khi dựng

- **Google OAuth**: thêm Authorized redirect URI `https://wikicook.thanhdu.click/api/v1/auth/oauth2/callback/google` trong Google Cloud Console.
- **AI thật**: đặt Gemini key (`set-secrets.sh`), đổi `ai_mode = "live"` trong `demo/terraform.tfvars`, `terraform apply`.
- **Đổi secret**: `./scripts/set-secrets.sh -r` (task chỉ đọc secret lúc khởi động).
- **Log**: `aws logs tail /ecs/wikicook-demo/app --follow`
- **Vào container**: `aws ecs execute-command --cluster wikicook-demo-cluster --task <id> --container app --interactive --command sh`

## Huỷ sau demo

```bash
terraform -chdir=terraform/environments/demo destroy
```

`shared` giữ lại (ECR + 2 secret ≈ 1 USD/tháng). Huỷ hẳn: destroy `shared`, rồi xoá state bucket bằng tay (`prevent_destroy`).

## Chi phí ước tính (demo, 72 giờ)

| Hạng mục | ~USD |
| :-- | --: |
| NAT Gateway + EIP | 4.6 |
| ECS Fargate 1 vCPU / 2 GB | 4.5 |
| ALB internal | 2.4 |
| RDS db.t4g.micro + 20 GB gp3 | 2.1 |
| Lambda interface endpoint | 1.0 |
| EFS, S3, CloudFront, Route 53, Logs, Secrets | ~1.5 |
| **Tổng** | **~16** |

WAF (`enable_waf = true`) thêm ~0.5–1 USD cho 3 ngày.

## Lưu ý

- **Lambda AI**: hạ tầng (function, endpoint, quyền) đã sẵn, nhưng backend vẫn gọi Gemini trực tiếp qua NAT cho tới khi có `LambdaLlmClient` / `LambdaEmbeddingClient` trong `wikicook-ai`. Hợp đồng gọi: xem `modules/lambda-ai/src/handler.py`.
- **IP đăng nhập**: sau CloudFront + ALB app không thấy IP thật của người dùng, nên `sign_in_ip_limit` để 1000; bật WAF để chặn theo IP thật (rate rule).
- **Mật khẩu RDS** do RDS quản lý và tự xoay vòng sau 7 ngày; task đang chạy giữ mật khẩu cũ → `aws ecs update-service --force-new-deployment` nếu stack sống quá 7 ngày.
- **Flyway** chạy khi app khởi động bằng master user (cần `rds_superuser` cho `CREATE EXTENSION vector`).
- **Khôi phục dump DB local**: email hash key trong secret phải trùng key đã ghi dữ liệu (`set-secrets.sh` có mục này).
- **CloudFront → ALB** đi HTTP bên trong VPC (VPC origin); TLS kết thúc ở CloudFront.
