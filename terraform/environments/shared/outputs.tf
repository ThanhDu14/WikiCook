# Outputs for shared environment (đọc bởi environments/demo qua terraform_remote_state)

output "ecr_repository_url" {
  description = "URL of the backend ECR repository"
  value       = module.ecr.repository_url
}

output "ecr_repository_name" {
  description = "Name of the backend ECR repository"
  value       = module.ecr.repository_name
}

output "certificate_arn" {
  description = "ACM certificate (us-east-1) for CloudFront"
  value       = module.acm.certificate_arn
}

output "hosted_zone_id" {
  description = "Route 53 hosted zone ID"
  value       = data.aws_route53_zone.this.zone_id
}

output "domain_name" {
  description = "Public host name of the site"
  value       = var.domain_name
}

output "smtp_endpoint" {
  description = "SES SMTP host"
  value       = module.ses.smtp_endpoint
}

output "app_secret_arn" {
  description = "ARN of the backend secret"
  value       = module.secrets.app_secret_arn
}

output "gemini_secret_arn" {
  description = "ARN of the Gemini API key secret"
  value       = module.secrets.gemini_secret_arn
}
