variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "aws_region" {
  type        = string
  description = "AWS Region (log driver)"
}

variable "image" {
  type        = string
  description = "Full image reference (repository URL and tag)"
}

variable "task_cpu" {
  type        = number
  description = "Task CPU units"
  default     = 1024
}

variable "task_memory" {
  type        = number
  description = "Task memory in MiB"
  default     = 2048
}

variable "cpu_architecture" {
  type        = string
  description = "X86_64 or ARM64; must match the pushed image"
  default     = "X86_64"
}

variable "desired_count" {
  type        = number
  description = "Number of tasks (0 = service stopped)"
  default     = 1
}

variable "container_name" {
  type        = string
  description = "Name of the application container"
  default     = "app"
}

variable "container_port" {
  type        = number
  description = "Port the application listens on"
  default     = 8080
}

variable "subnet_ids" {
  type        = list(string)
  description = "Subnets of the tasks (workload AZ)"
}

variable "security_group_ids" {
  type        = list(string)
  description = "Security groups of the tasks"
}

variable "target_group_arn" {
  type        = string
  description = "ALB target group of the service"
}

variable "environment_variables" {
  type        = map(string)
  description = "Plain environment variables of the container"
  default     = {}
}

variable "secrets" {
  type        = map(string)
  description = "Environment variable name => Secrets Manager valueFrom (arn or arn:json-key::)"
  default     = {}
}

variable "secret_arns" {
  type        = list(string)
  description = "Secret ARNs the execution role may read"
}

variable "media_bucket_arn" {
  type        = string
  description = "ARN of the media bucket"
}

variable "ai_function_arn" {
  type        = string
  description = "ARN of the AI proxy Lambda"
}

variable "efs_file_system_id" {
  type        = string
  description = "EFS file system for uploaded recipe images"
}

variable "efs_file_system_arn" {
  type        = string
  description = "ARN of the EFS file system"
}

variable "efs_access_point_id" {
  type        = string
  description = "EFS access point ID"
}

variable "efs_access_point_arn" {
  type        = string
  description = "EFS access point ARN"
}

variable "media_dir" {
  type        = string
  description = "Mount path of the EFS volume (WIKICOOK_MEDIA_DIR)"
  default     = "/var/lib/wikicook/media"
}

variable "enable_container_insights" {
  type        = bool
  description = "CloudWatch Container Insights (extra cost)"
  default     = false
}

variable "log_retention_days" {
  type        = number
  description = "CloudWatch log retention"
  default     = 7
}
