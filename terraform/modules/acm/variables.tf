variable "domain_name" {
  type        = string
  description = "Domain name of the certificate (e.g., wikicook.thanhdu.click)"
}

variable "zone_id" {
  type        = string
  description = "Route 53 hosted zone ID used for DNS validation"
}
