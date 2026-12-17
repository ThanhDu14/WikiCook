output "domain_identity_arn" {
  description = "ARN of the SES domain identity"
  value       = aws_sesv2_email_identity.domain.arn
}

output "smtp_endpoint" {
  description = "SES SMTP host for this region"
  value       = "email-smtp.${data.aws_region.current.region}.amazonaws.com"
}

output "smtp_username" {
  description = "SMTP user name (access key ID of the SES IAM user)"
  value       = aws_iam_access_key.smtp.id
  sensitive   = true
}

output "smtp_password" {
  description = "SMTP password derived from the access key (SigV4)"
  value       = aws_iam_access_key.smtp.ses_smtp_password_v4
  sensitive   = true
}
