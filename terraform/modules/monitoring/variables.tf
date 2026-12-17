variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "alarm_emails" {
  type        = list(string)
  description = "Addresses subscribed to the alarm topic (each must confirm the subscription)"
  default     = []
}

variable "alb_arn_suffix" {
  type        = string
  description = "ARN suffix of the ALB"
}

variable "target_group_arn_suffix" {
  type        = string
  description = "ARN suffix of the target group"
}

variable "db_instance_id" {
  type        = string
  description = "Identifier of the RDS instance"
}

variable "lambda_function_name" {
  type        = string
  description = "Name of the AI proxy Lambda"
}
