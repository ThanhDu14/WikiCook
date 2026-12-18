output "sg_alb_id" {
  description = "Security group of the internal ALB"
  value       = aws_security_group.alb.id
}

output "sg_app_id" {
  description = "Security group of the ECS tasks"
  value       = aws_security_group.app.id
}

output "sg_db_id" {
  description = "Security group of RDS"
  value       = aws_security_group.db.id
}

output "sg_efs_id" {
  description = "Security group of the EFS mount target"
  value       = aws_security_group.efs.id
}

output "sg_endpoints_id" {
  description = "Security group of the interface VPC endpoints"
  value       = aws_security_group.endpoints.id
}
