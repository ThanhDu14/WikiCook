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
  description = "Private data subnets (at least two AZs)"
}

variable "security_group_ids" {
  type        = list(string)
  description = "Security groups attached to the instance"
}

variable "availability_zone" {
  type        = string
  description = "AZ of the Single-AZ instance (same AZ as the ECS task)"
}

variable "engine_version" {
  type        = string
  description = "PostgreSQL major version; RDS picks the latest minor"
  default     = "16"
}

variable "instance_class" {
  type        = string
  description = "Instance class (db.t4g.small builds the HNSW index faster during a large import)"
  default     = "db.t4g.micro"
}

variable "allocated_storage" {
  type        = number
  description = "Initial storage in GiB (autoscaling up to twice this)"
  default     = 20
}

variable "db_name" {
  type        = string
  description = "Initial database name"
  default     = "wikicook"
}

variable "username" {
  type        = string
  description = "Master user name (also used by Flyway: CREATE EXTENSION needs rds_superuser)"
  default     = "wikicook"
}

variable "backup_retention_days" {
  type        = number
  description = "Automated backup retention in days"
  default     = 1
}
