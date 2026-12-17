# environments/demo/backend.tf
# Partial backend: bucket và region truyền qua -backend-config khi terraform init
# Lệnh init mẫu:
#   terraform init -reconfigure \
#     -backend-config="bucket=${STATE_BUCKET}" \
#     -backend-config="region=${AWS_REGION}"

terraform {
  required_version = ">= 1.10.0" # use_lockfile (S3 native locking) cần >= 1.10

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
    archive = {
      source  = "hashicorp/archive"
      version = "~> 2.7"
    }
  }

  backend "s3" {
    key          = "demo/terraform.tfstate"
    encrypt      = true
    use_lockfile = true
  }
}

provider "aws" {
  region = var.aws_region

  default_tags {
    tags = {
      Project     = var.project_name
      Environment = var.environment
      ManagedBy   = "Terraform"
    }
  }
}

# WAF cho CloudFront phải tạo ở us-east-1
provider "aws" {
  alias  = "us_east_1"
  region = "us-east-1"

  default_tags {
    tags = {
      Project     = var.project_name
      Environment = var.environment
      ManagedBy   = "Terraform"
    }
  }
}
