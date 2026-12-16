variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "rate_limit_per_5min" {
  type        = number
  description = "Requests per IP per 5 minutes before blocking"
  default     = 2000
}
