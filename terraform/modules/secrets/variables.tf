variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "smtp_username" {
  type        = string
  description = "SES SMTP user name"
  sensitive   = true
}

variable "smtp_password" {
  type        = string
  description = "SES SMTP password"
  sensitive   = true
}

variable "recovery_window_in_days" {
  type        = number
  description = "0 = delete immediately on destroy (lets the stack be recreated with the same names)"
  default     = 0
}
