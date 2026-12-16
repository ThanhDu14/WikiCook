variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "vpc_id" {
  type        = string
  description = "ID of the VPC"
}

variable "subnet_ids" {
  type        = list(string)
  description = "Private app subnets (at least two AZs)"
}

variable "security_group_ids" {
  type        = list(string)
  description = "Security groups of the ALB"
}

variable "target_port" {
  type        = number
  description = "Container port"
  default     = 8080
}

variable "health_check_path" {
  type        = string
  description = "Health check path of the application"
  default     = "/actuator/health"
}

variable "idle_timeout" {
  type        = number
  description = "Seconds; above the 60 s AI generation timeout"
  default     = 120
}
