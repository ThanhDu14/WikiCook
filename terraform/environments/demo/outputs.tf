# Outputs for demo environment (dùng bởi scripts/deploy-*.sh)

output "site_url" {
  description = "Public URL of the site"
  value       = local.site_url
}

output "cloudfront_distribution_id" {
  description = "CloudFront distribution ID (invalidations)"
  value       = module.cloudfront.distribution_id
}

output "web_bucket" {
  description = "Bucket of the React build"
  value       = module.s3_web.bucket_id
}

output "media_bucket" {
  description = "Bucket of uploaded avatars and Cooksnaps"
  value       = module.s3_media.bucket_id
}

output "ecs_cluster_name" {
  description = "ECS cluster name"
  value       = module.ecs.cluster_name
}

output "ecs_service_name" {
  description = "ECS service name"
  value       = module.ecs.service_name
}

output "app_log_group" {
  description = "CloudWatch log group of the backend"
  value       = module.ecs.log_group_name
}

output "db_endpoint" {
  description = "RDS host:port (reachable only from the app subnets)"
  value       = "${module.rds.address}:${module.rds.port}"
}

output "db_master_secret_arn" {
  description = "Secret with the RDS master user name and password"
  value       = module.rds.master_user_secret_arn
}

output "ai_lambda_name" {
  description = "Name of the AI proxy Lambda"
  value       = module.lambda_ai.function_name
}

output "nat_public_ip" {
  description = "Outbound IP of the app"
  value       = module.vpc.nat_public_ip
}

# ---------- Dùng bởi scripts/migrate-data.sh (task chạy một lần trong lớp app) ----------

output "app_subnet_id" {
  description = "Private app subnet of the workload AZ"
  value       = module.vpc.app_subnet_ids[0]
}

output "app_security_group_id" {
  description = "Security group of the ECS tasks"
  value       = module.security_group.sg_app_id
}

output "ecs_execution_role_arn" {
  description = "Execution role of the ECS tasks"
  value       = module.ecs.execution_role_arn
}

output "ecs_task_role_arn" {
  description = "Task role of the ECS tasks (S3 media, EFS)"
  value       = module.ecs.task_role_arn
}

output "efs_file_system_id" {
  description = "EFS file system for uploaded recipe images"
  value       = module.efs.file_system_id
}

output "efs_access_point_id" {
  description = "EFS access point of the media directory"
  value       = module.efs.access_point_id
}

output "db_name" {
  description = "Database name"
  value       = module.rds.db_name
}

output "ecs_task_definition_arn" {
  description = "Expected ECS revision after deployment"
  value       = module.ecs.task_definition_arn
}

output "ecs_desired_count" {
  description = "Requested task count, including zero for migration"
  value       = var.app_desired_count
}
