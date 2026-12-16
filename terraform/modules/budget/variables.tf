variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "limit_usd" {
  type        = number
  description = "Monthly cost limit in USD"
}

variable "emails" {
  type        = list(string)
  description = "Addresses that receive the budget alerts"
}
