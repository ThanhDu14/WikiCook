output "address" {
  description = "Host name of the instance"
  value       = aws_db_instance.this.address
}

output "port" {
  description = "Port of the instance"
  value       = aws_db_instance.this.port
}

output "db_name" {
  description = "Database name"
  value       = aws_db_instance.this.db_name
}

output "instance_id" {
  description = "Identifier of the instance (CloudWatch dimension)"
  value       = aws_db_instance.this.identifier
}

output "master_user_secret_arn" {
  description = "Secrets Manager secret holding the master user name and password"
  value       = aws_db_instance.this.master_user_secret[0].secret_arn
}
