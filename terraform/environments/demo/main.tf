# environments/demo/main.tf
# Hạ tầng chạy app, dựng trước buổi demo và destroy ngay sau đó:
#   VPC 3 lớp, ALB internal, ECS Fargate, RDS, EFS, Lambda AI, CloudFront, Route 53, alarm.
# Đọc output từ môi trường shared (ECR, ACM, secrets) qua terraform_remote_state.

data "terraform_remote_state" "shared" {
  backend = "s3"
  config = {
    bucket = var.state_bucket
    key    = "shared/terraform.tfstate"
    region = var.aws_region
  }
}

data "aws_caller_identity" "current" {}

locals {
  shared     = data.terraform_remote_state.shared.outputs
  account_id = data.aws_caller_identity.current.account_id
  azs        = var.availability_zones
  site_url   = "https://${local.shared.domain_name}"
  media_dir  = "/var/lib/wikicook/media"
  app_secret = local.shared.app_secret_arn
}

# 1. VPC Module — 3 lớp, workload ở AZ đầu tiên
module "vpc" {
  source = "../../modules/vpc"

  project_name       = var.project_name
  environment        = var.environment
  aws_region         = var.aws_region
  vpc_cidr           = var.vpc_cidr
  availability_zones = local.azs
  public_subnet_cidr = var.public_subnet_cidr
  app_subnet_cidrs   = var.app_subnet_cidrs
  data_subnet_cidrs  = var.data_subnet_cidrs
}

# 2. Security Group Module
module "security_group" {
  source = "../../modules/security-group"

  project_name = var.project_name
  environment  = var.environment
  vpc_id       = module.vpc.vpc_id
}

# 3. S3 Module — bucket web (build React) và media (avatar, Cooksnap)
module "s3_web" {
  source = "../../modules/s3"

  bucket_name = "${var.project_name}-${var.environment}-web-${local.account_id}"
}

module "s3_media" {
  source = "../../modules/s3"

  bucket_name = "${var.project_name}-${var.environment}-media-${local.account_id}"
}

# 4. RDS Module — PostgreSQL 16 + pgvector, lớp data
module "rds" {
  source = "../../modules/rds"

  project_name       = var.project_name
  environment        = var.environment
  subnet_ids         = module.vpc.data_subnet_ids
  security_group_ids = [module.security_group.sg_db_id]
  availability_zone  = local.azs[0]
  instance_class     = var.db_instance_class
  allocated_storage  = var.db_allocated_storage
}

# 5. EFS Module — ảnh bìa công thức (backend ghi ra đĩa)
module "efs" {
  source = "../../modules/efs"

  project_name       = var.project_name
  environment        = var.environment
  subnet_ids         = [module.vpc.app_subnet_ids[0]]
  security_group_ids = [module.security_group.sg_efs_id]
}

# 6. Lambda AI Module — proxy gọi Gemini, ngoài VPC
module "lambda_ai" {
  source = "../../modules/lambda-ai"

  project_name      = var.project_name
  environment       = var.environment
  gemini_secret_arn = local.shared.gemini_secret_arn
}

# 7. ALB Module — internal, origin của CloudFront
module "alb" {
  source = "../../modules/alb"

  project_name       = var.project_name
  environment        = var.environment
  vpc_id             = module.vpc.vpc_id
  subnet_ids         = module.vpc.app_subnet_ids
  security_group_ids = [module.security_group.sg_alb_id]
}

# 8. ECS Module — wikicook-app trên Fargate
module "ecs" {
  source = "../../modules/ecs"

  project_name       = var.project_name
  environment        = var.environment
  aws_region         = var.aws_region
  image              = "${local.shared.ecr_repository_url}:${var.app_image_tag}"
  task_cpu           = var.task_cpu
  task_memory        = var.task_memory
  desired_count      = var.app_desired_count
  subnet_ids         = [module.vpc.app_subnet_ids[0]]
  security_group_ids = [module.security_group.sg_app_id]
  target_group_arn   = module.alb.target_group_arn
  media_dir          = local.media_dir

  media_bucket_arn     = module.s3_media.bucket_arn
  ai_function_arn      = module.lambda_ai.function_arn
  efs_file_system_id   = module.efs.file_system_id
  efs_file_system_arn  = module.efs.file_system_arn
  efs_access_point_id  = module.efs.access_point_id
  efs_access_point_arn = module.efs.access_point_arn

  secret_arns = [
    local.app_secret,
    local.shared.gemini_secret_arn,
    module.rds.master_user_secret_arn,
  ]

  environment_variables = {
    TZ     = "Asia/Ho_Chi_Minh"
    DB_URL = "jdbc:postgresql://${module.rds.address}:${module.rds.port}/${module.rds.db_name}?sslmode=require"

    WIKICOOK_PUBLIC_BASE_URL       = local.site_url
    WIKICOOK_AUTH_COOKIE_SECURE    = "true"
    WIKICOOK_AUTH_SIGN_IN_IP_LIMIT = tostring(var.sign_in_ip_limit)

    WIKICOOK_AI_MODE      = var.ai_mode
    WIKICOOK_AI_LLM_MODEL = var.ai_llm_model

    WIKICOOK_MEDIA_DIR             = local.media_dir
    WIKICOOK_MEDIA_STORAGE         = "s3"
    WIKICOOK_MEDIA_S3_BUCKET       = module.s3_media.bucket_id
    WIKICOOK_MEDIA_S3_REGION       = var.aws_region
    WIKICOOK_MEDIA_PUBLIC_BASE_URL = "${local.site_url}/media"

    MAIL_HOST                                          = local.shared.smtp_endpoint
    MAIL_PORT                                          = "587"
    SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH              = "true"
    SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE   = "true"
    SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_REQUIRED = "true"
    WIKICOOK_MAIL_FROM                                 = "no-reply@${local.shared.domain_name}"
  }

  secrets = {
    DB_USER     = "${module.rds.master_user_secret_arn}:username::"
    DB_PASSWORD = "${module.rds.master_user_secret_arn}:password::"

    WIKICOOK_AI_API_KEY = "${local.shared.gemini_secret_arn}:WIKICOOK_AI_API_KEY::"

    WIKICOOK_JWT_SECRET               = "${local.app_secret}:WIKICOOK_JWT_SECRET::"
    WIKICOOK_EMAIL_HASH_KEY           = "${local.app_secret}:WIKICOOK_EMAIL_HASH_KEY::"
    MAIL_USERNAME                     = "${local.app_secret}:MAIL_USERNAME::"
    MAIL_PASSWORD                     = "${local.app_secret}:MAIL_PASSWORD::"
    WIKICOOK_GOOGLE_CLIENT_ID         = "${local.app_secret}:WIKICOOK_GOOGLE_CLIENT_ID::"
    WIKICOOK_GOOGLE_CLIENT_SECRET     = "${local.app_secret}:WIKICOOK_GOOGLE_CLIENT_SECRET::"
    WIKICOOK_BOOTSTRAP_ADMIN_EMAIL    = "${local.app_secret}:WIKICOOK_BOOTSTRAP_ADMIN_EMAIL::"
    WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD = "${local.app_secret}:WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD::"
  }

  # Target group phải gắn vào listener trước khi tạo service
  depends_on = [module.alb]
}

# 9. VPC Endpoints Module — ECS → Lambda AI qua PrivateLink
module "vpc_endpoints" {
  source = "../../modules/vpc-endpoints"

  project_name           = var.project_name
  environment            = var.environment
  aws_region             = var.aws_region
  vpc_id                 = module.vpc.vpc_id
  subnet_ids             = [module.vpc.app_subnet_ids[0]]
  security_group_ids     = [module.security_group.sg_endpoints_id]
  lambda_function_arn    = module.lambda_ai.function_arn
  allowed_principal_arns = [module.ecs.task_role_arn]
}

# 10. WAF Module — tuỳ chọn (enable_waf)
module "waf" {
  source = "../../modules/waf"
  count  = var.enable_waf ? 1 : 0

  providers = {
    aws = aws.us_east_1
  }

  project_name = var.project_name
  environment  = var.environment
}

# 11. CloudFront Module — cửa vào duy nhất: /* S3 web, /media/* S3 media, /api/* ALB
module "cloudfront" {
  source = "../../modules/cloudfront"

  project_name    = var.project_name
  environment     = var.environment
  domain_name     = local.shared.domain_name
  certificate_arn = local.shared.certificate_arn
  web_acl_arn     = var.enable_waf ? module.waf[0].web_acl_arn : null

  web_bucket_id                     = module.s3_web.bucket_id
  web_bucket_arn                    = module.s3_web.bucket_arn
  web_bucket_regional_domain_name   = module.s3_web.bucket_regional_domain_name
  media_bucket_id                   = module.s3_media.bucket_id
  media_bucket_arn                  = module.s3_media.bucket_arn
  media_bucket_regional_domain_name = module.s3_media.bucket_regional_domain_name

  vpc_id                = module.vpc.vpc_id
  alb_security_group_id = module.security_group.sg_alb_id
  alb_arn               = module.alb.alb_arn
  alb_dns_name          = module.alb.alb_dns_name
}

# 12. Route 53 Module — wikicook.thanhdu.click → CloudFront
module "route53" {
  source = "../../modules/route53"

  zone_id               = local.shared.hosted_zone_id
  record_name           = local.shared.domain_name
  target_domain_name    = module.cloudfront.domain_name
  target_hosted_zone_id = module.cloudfront.hosted_zone_id
}

# 13. Monitoring Module — alarm qua SNS email
module "monitoring" {
  source = "../../modules/monitoring"

  project_name            = var.project_name
  environment             = var.environment
  alarm_emails            = var.alarm_emails
  alb_arn_suffix          = module.alb.alb_arn_suffix
  target_group_arn_suffix = module.alb.target_group_arn_suffix
  db_instance_id          = module.rds.instance_id
  lambda_function_name    = module.lambda_ai.function_name
}
