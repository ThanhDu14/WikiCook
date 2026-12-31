# modules/secrets/main.tf
# Secrets Manager cho backend, inject vào ECS dạng "<arn>:<KEY>::".
#   - app    : JWT secret, email hash key (sinh ngẫu nhiên), SMTP, Google OAuth, admin đầu tiên
#   - gemini : Gemini API key — tách riêng khỏi secret của app, đổi key không đụng tới JWT và mail
# Giá trị bên ngoài (Google, Gemini, admin) điền bằng scripts/set-secrets.sh, Terraform không ghi đè (ignore_changes).

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "random_password" "jwt_secret" {
  length  = 64
  special = false
}

resource "random_password" "email_hash_key" {
  length  = 64
  special = false
}

resource "aws_secretsmanager_secret" "app" {
  # checkov:skip=CKV2_AWS_57: "Application keys are not rotated automatically (rotating email-hash-key breaks stored hashes)"
  # checkov:skip=CKV_AWS_149: "AWS managed key is sufficient; KMS CMK incurs unnecessary costs"
  name                    = "${local.name}/app"
  description             = "wikicook-app runtime secrets"
  recovery_window_in_days = var.recovery_window_in_days
}

resource "aws_secretsmanager_secret_version" "app" {
  secret_id = aws_secretsmanager_secret.app.id

  secret_string = jsonencode({
    WIKICOOK_JWT_SECRET               = random_password.jwt_secret.result
    WIKICOOK_EMAIL_HASH_KEY           = random_password.email_hash_key.result
    MAIL_USERNAME                     = var.smtp_username
    MAIL_PASSWORD                     = var.smtp_password
    WIKICOOK_GOOGLE_CLIENT_ID         = ""
    WIKICOOK_GOOGLE_CLIENT_SECRET     = ""
    WIKICOOK_BOOTSTRAP_ADMIN_EMAIL    = ""
    WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD = ""
  })

  lifecycle {
    ignore_changes = [secret_string]
  }
}

resource "aws_secretsmanager_secret" "gemini" {
  # checkov:skip=CKV2_AWS_57: "Third-party API key, rotated manually"
  # checkov:skip=CKV_AWS_149: "AWS managed key is sufficient; KMS CMK incurs unnecessary costs"
  name                    = "${local.name}/gemini"
  description             = "Gemini API key"
  recovery_window_in_days = var.recovery_window_in_days
}

resource "aws_secretsmanager_secret_version" "gemini" {
  secret_id     = aws_secretsmanager_secret.gemini.id
  secret_string = jsonencode({ WIKICOOK_AI_API_KEY = "" })

  lifecycle {
    ignore_changes = [secret_string]
  }
}
