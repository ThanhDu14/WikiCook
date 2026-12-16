variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "subnet_ids" {
  type        = list(string)
  description = "Subnets that get a mount target (the workload AZ)"
}

variable "security_group_ids" {
  type        = list(string)
  description = "Security groups of the mount targets"
}

variable "posix_uid" {
  type        = number
  description = "UID the container runs as"
  default     = 1001
}

variable "posix_gid" {
  type        = number
  description = "GID the container runs as"
  default     = 1001
}

variable "enable_backup" {
  type        = bool
  description = "AWS Backup daily backups of the file system"
  default     = false
}
