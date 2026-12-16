# Variables for demo environment

variable "aws_region" {
  type        = string
  description = "AWS region for provisioning demo resources"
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
  default     = "demo"
}

variable "state_bucket" {
  type        = string
  description = "Name of the S3 bucket storing Terraform state (from bootstrap output)"
}

# ---------- Network ----------

variable "availability_zones" {
  type        = list(string)
  description = "Two AZs: workloads run in the first, the second only holds ALB / RDS subnets"
  default     = ["ap-southeast-1a", "ap-southeast-1b"]
}

variable "vpc_cidr" {
  type        = string
  description = "CIDR block for the VPC"
  default     = "10.20.0.0/16"
}

variable "public_subnet_cidr" {
  type        = string
  description = "CIDR of the public subnet (NAT)"
  default     = "10.20.0.0/24"
}

variable "app_subnet_cidrs" {
  type        = list(string)
  description = "CIDRs of the private app subnets (ALB, ECS, EFS, endpoints)"
  default     = ["10.20.10.0/24", "10.20.11.0/24"]
}

variable "data_subnet_cidrs" {
  type        = list(string)
  description = "CIDRs of the private data subnets (RDS)"
  default     = ["10.20.20.0/24", "10.20.21.0/24"]
}

# ---------- Application ----------

variable "app_image_tag" {
  type        = string
  description = "Tag of the backend image in ECR (scripts/deploy-backend.sh writes image.auto.tfvars)"
}

variable "app_desired_count" {
  type        = number
  description = "Number of ECS tasks (0 = stopped)"
  default     = 1
}

variable "task_cpu" {
  type        = number
  description = "Task CPU units"
  default     = 1024
}

variable "task_memory" {
  type        = number
  description = "Task memory in MiB"
  default     = 2048
}

variable "ai_mode" {
  type        = string
  description = "wikicook.ai.mode: live needs the Gemini key (scripts/set-secrets.sh)"
  default     = "mock"

  validation {
    condition     = contains(["live", "mock", "offline"], var.ai_mode)
    error_message = "ai_mode must be live, mock or offline."
  }
}

variable "ai_llm_model" {
  type        = string
  description = "Gemini model used for generation"
  default     = "gemini-3.5-flash-lite"
}

variable "sign_in_ip_limit" {
  type        = number
  description = "Sign-ins per IP; behind CloudFront the app sees edge addresses shared by many viewers"
  default     = 1000
}

# ---------- Database ----------

variable "db_instance_class" {
  type        = string
  description = "RDS instance class"
  default     = "db.t4g.micro"
}

variable "db_allocated_storage" {
  type        = number
  description = "RDS storage in GiB"
  default     = 20
}

# ---------- Edge / ops ----------

variable "enable_waf" {
  type        = bool
  description = "Attach AWS WAF to CloudFront (~5 USD/month + 1 USD per rule, prorated)"
  default     = false
}

variable "alarm_emails" {
  type        = list(string)
  description = "Addresses subscribed to CloudWatch alarms"
  default     = []
}
