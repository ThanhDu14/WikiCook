# Variables for shared environment

variable "aws_region" {
  type        = string
  description = "AWS region for provisioning shared resources"
  default     = "ap-southeast-1"
}

variable "project_name" {
  type        = string
  description = "Project name prefix used for all resource names"
  default     = "wikicook"
}

variable "environment" {
  type        = string
  description = "Environment label applied to tags"
  default     = "shared"
}

variable "hosted_zone_name" {
  type        = string
  description = "Existing public Route 53 hosted zone"
  default     = "thanhdu.click"
}

variable "domain_name" {
  type        = string
  description = "Public host name of the site (certificate and mail domain)"
  default     = "wikicook.thanhdu.click"
}

variable "ses_test_recipients" {
  type        = list(string)
  description = "Addresses to verify while SES is in sandbox mode"
  default     = []
}

variable "alert_emails" {
  type        = list(string)
  description = "Addresses that receive budget alerts (empty = no budget)"
  default     = []
}

variable "budget_limit_usd" {
  type        = number
  description = "Monthly cost limit in USD"
  default     = 30
}
