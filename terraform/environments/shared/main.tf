# environments/shared/main.tf
# Tài nguyên sống lâu, dựng trước vài ngày (xác thực DNS / DKIM cần thời gian):
#   ECR, chứng chỉ ACM, SES, Secrets Manager, AWS Budget.
# KHÔNG destroy môi trường này sau mỗi lần demo — chỉ destroy môi trường demo.

data "aws_route53_zone" "this" {
  name         = var.hosted_zone_name
  private_zone = false
}

# 1. ECR Module — image backend
module "ecr" {
  source = "../../modules/ecr"

  repository_name = "${var.project_name}-app"
  keep_images     = 10
}

# 2. ACM Module — chứng chỉ cho CloudFront (us-east-1)
module "acm" {
  source = "../../modules/acm"

  providers = {
    aws = aws.us_east_1
  }

  domain_name = var.domain_name
  zone_id     = data.aws_route53_zone.this.zone_id
}

# 3. SES Module — domain gửi mail + SMTP credentials
module "ses" {
  source = "../../modules/ses"

  project_name    = var.project_name
  environment     = var.environment
  domain_name     = var.domain_name
  zone_id         = data.aws_route53_zone.this.zone_id
  test_recipients = var.ses_test_recipients
}

# 4. Secrets Module — secret của backend và Gemini API key
module "secrets" {
  source = "../../modules/secrets"

  project_name  = var.project_name
  environment   = var.environment
  smtp_username = module.ses.smtp_username
  smtp_password = module.ses.smtp_password
}

# 5. Budget Module — cảnh báo chi phí (chỉ khi có email)
module "budget" {
  source = "../../modules/budget"
  count  = length(var.alert_emails) > 0 ? 1 : 0

  project_name = var.project_name
  limit_usd    = var.budget_limit_usd
  emails       = var.alert_emails
}
