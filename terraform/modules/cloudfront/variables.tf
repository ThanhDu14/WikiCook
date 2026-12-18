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
  description = "Alternate domain name of the distribution"
}

variable "certificate_arn" {
  type        = string
  description = "ACM certificate in us-east-1 covering domain_name"
}

variable "web_bucket_id" {
  type        = string
  description = "Name of the web (SPA) bucket"
}

variable "web_bucket_arn" {
  type        = string
  description = "ARN of the web bucket"
}

variable "web_bucket_regional_domain_name" {
  type        = string
  description = "Regional domain name of the web bucket"
}

variable "media_bucket_id" {
  type        = string
  description = "Name of the media bucket"
}

variable "media_bucket_arn" {
  type        = string
  description = "ARN of the media bucket"
}

variable "media_bucket_regional_domain_name" {
  type        = string
  description = "Regional domain name of the media bucket"
}

variable "vpc_id" {
  type        = string
  description = "VPC of the ALB (holds the CloudFront-managed security group)"
}

variable "alb_security_group_id" {
  type        = string
  description = "Security group of the ALB; gets the ingress rule from CloudFront"
}

variable "alb_arn" {
  type        = string
  description = "ARN of the internal ALB (VPC origin)"
}

variable "alb_dns_name" {
  type        = string
  description = "DNS name of the internal ALB"
}

variable "api_read_timeout" {
  type        = number
  description = "Seconds CloudFront waits for the API (60 is the maximum without a quota increase)"
  default     = 60
}

variable "price_class" {
  type        = string
  description = "PriceClass_200 includes edge locations in Asia"
  default     = "PriceClass_200"
}

variable "web_acl_arn" {
  type        = string
  description = "WAF web ACL ARN (us-east-1), null = no WAF"
  default     = null
}

# Giống nginx-security-headers.conf; ảnh upload giờ ở cùng origin (/media)
variable "content_security_policy" {
  type        = string
  description = "Content-Security-Policy header value"
  default     = "default-src 'self'; img-src 'self' https: data: blob:; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'; base-uri 'self'; object-src 'none'"
}
