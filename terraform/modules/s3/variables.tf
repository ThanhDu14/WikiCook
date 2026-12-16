variable "bucket_name" {
  type        = string
  description = "Globally unique bucket name"
}

variable "force_destroy" {
  type        = bool
  description = "Allow terraform destroy to empty the bucket"
  default     = true
}
