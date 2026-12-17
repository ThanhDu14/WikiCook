variable "repository_name" {
  type        = string
  description = "Name of the ECR repository"
}

variable "keep_images" {
  type        = number
  description = "Number of most recent images to keep"
  default     = 10
}

variable "force_delete" {
  type        = bool
  description = "Delete the repository even if it still contains images"
  default     = true
}
