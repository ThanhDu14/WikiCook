output "app_secret_arn" {
  description = "ARN of the application secret (JSON)"
  value       = aws_secretsmanager_secret.app.arn
}

output "gemini_secret_arn" {
  description = "ARN of the Gemini API key secret (JSON key WIKICOOK_AI_API_KEY)"
  value       = aws_secretsmanager_secret.gemini.arn
}
