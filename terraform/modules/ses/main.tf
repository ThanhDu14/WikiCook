# modules/ses/main.tf
# SES gửi mail xác minh / thông báo:
#   - Domain identity + DKIM (Easy DKIM), DMARC, custom MAIL FROM (SPF khớp domain)
#   - IAM user chỉ được SendRawEmail → SMTP credentials cho Spring Mail
#   - Email nhận thử khi tài khoản còn ở sandbox

data "aws_region" "current" {}

locals {
  name             = "${var.project_name}-${var.environment}"
  mail_from_domain = "mail.${var.domain_name}"
}

resource "aws_sesv2_email_identity" "domain" {
  email_identity = var.domain_name
}

resource "aws_route53_record" "dkim" {
  count = 3

  zone_id = var.zone_id
  name    = "${aws_sesv2_email_identity.domain.dkim_signing_attributes[0].tokens[count.index]}._domainkey.${var.domain_name}"
  type    = "CNAME"
  ttl     = 600
  records = ["${aws_sesv2_email_identity.domain.dkim_signing_attributes[0].tokens[count.index]}.dkim.amazonses.com"]
}

resource "aws_route53_record" "dmarc" {
  zone_id = var.zone_id
  name    = "_dmarc.${var.domain_name}"
  type    = "TXT"
  ttl     = 600
  records = ["v=DMARC1; p=none;"]
}

resource "aws_sesv2_email_identity_mail_from_attributes" "domain" {
  email_identity         = aws_sesv2_email_identity.domain.email_identity
  mail_from_domain       = local.mail_from_domain
  behavior_on_mx_failure = "USE_DEFAULT_VALUE"
}

resource "aws_route53_record" "mail_from_mx" {
  zone_id = var.zone_id
  name    = local.mail_from_domain
  type    = "MX"
  ttl     = 600
  records = ["10 feedback-smtp.${data.aws_region.current.region}.amazonses.com"]
}

resource "aws_route53_record" "mail_from_spf" {
  zone_id = var.zone_id
  name    = local.mail_from_domain
  type    = "TXT"
  ttl     = 600
  records = ["v=spf1 include:amazonses.com ~all"]
}

# Sandbox: chỉ gửi được tới địa chỉ đã xác minh (AWS gửi mail xác minh tới từng địa chỉ)
resource "aws_sesv2_email_identity" "recipients" {
  for_each = toset(var.test_recipients)

  email_identity = each.value
}

# ---------- SMTP credentials ----------

resource "aws_iam_user" "smtp" {
  # checkov:skip=CKV_AWS_273: "SES SMTP needs IAM user credentials; the user can only send from this domain"
  name = "${local.name}-ses-smtp"
}

resource "aws_iam_user_policy" "smtp" {
  # checkov:skip=CKV_AWS_40: "Inline policy scoped to a single SES action on one identity"
  name = "ses-send-from-domain"
  user = aws_iam_user.smtp.name

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "ses:SendRawEmail"
      Resource = "*"
      Condition = {
        StringLike = { "ses:FromAddress" = "*@${var.domain_name}" }
      }
    }]
  })
}

resource "aws_iam_access_key" "smtp" {
  user = aws_iam_user.smtp.name
}
