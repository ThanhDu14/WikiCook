variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "domain_name" {
  type        = string
  description = "Sending domain (e.g., wikicook.thanhdu.click)"
}

variable "zone_id" {
  type        = string
  description = "Route 53 hosted zone ID for DKIM / DMARC / MAIL FROM records"
}

variable "test_recipients" {
  type        = list(string)
  description = "Addresses to verify while the account is in the SES sandbox"
  default     = []
}
