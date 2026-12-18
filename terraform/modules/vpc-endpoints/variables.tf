variable "project_name" {
  type        = string
  description = "Project name prefix"
}

variable "environment" {
  type        = string
  description = "Environment name"
}

variable "aws_region" {
  type        = string
  description = "AWS Region"
}

variable "vpc_id" {
  type        = string
  description = "ID of the VPC"
}

variable "subnet_ids" {
  type        = list(string)
  description = "Subnets of the endpoint ENIs (workload AZ)"
}

variable "security_group_ids" {
  type        = list(string)
  description = "Security groups of the endpoint"
}

variable "lambda_function_arn" {
  type        = string
  description = "The only function that may be invoked through the endpoint"
}

variable "allowed_principal_arns" {
  type        = list(string)
  description = "IAM roles allowed to invoke through the endpoint"
}
