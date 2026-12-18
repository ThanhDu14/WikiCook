variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name (e.g., demo)"
}

variable "aws_region" {
  type        = string
  description = "AWS Region"
}

variable "vpc_cidr" {
  type        = string
  description = "CIDR block for the VPC"
}

variable "availability_zones" {
  type        = list(string)
  description = "Exactly two AZs; workloads run in the first one"

  validation {
    condition     = length(var.availability_zones) == 2
    error_message = "availability_zones must contain exactly two AZs (ALB and RDS subnet group need two)."
  }
}

variable "public_subnet_cidr" {
  type        = string
  description = "CIDR block for the public subnet (first AZ)"
}

variable "app_subnet_cidrs" {
  type        = list(string)
  description = "CIDR blocks for the private app subnets, one per AZ"
}

variable "data_subnet_cidrs" {
  type        = list(string)
  description = "CIDR blocks for the private data subnets, one per AZ"
}
