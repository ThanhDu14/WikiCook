variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "gemini_secret_arn" {
  type        = string
  description = "Secret holding the Gemini API key (JSON key WIKICOOK_AI_API_KEY)"
}

variable "timeout_seconds" {
  type        = number
  description = "Function timeout; above the app's 60 s LLM timeout"
  default     = 90
}

variable "memory_mb" {
  type        = number
  description = "Function memory in MB"
  default     = 256
}

variable "log_retention_days" {
  type        = number
  description = "CloudWatch log retention"
  default     = 7
}
