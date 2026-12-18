variable "zone_id" {
  type        = string
  description = "Route 53 hosted zone ID"
}

variable "record_name" {
  type        = string
  description = "Fully qualified record name (e.g., wikicook.thanhdu.click)"
}

variable "target_domain_name" {
  type        = string
  description = "Alias target domain (CloudFront distribution domain)"
}

variable "target_hosted_zone_id" {
  type        = string
  description = "Hosted zone ID of the alias target"
}
