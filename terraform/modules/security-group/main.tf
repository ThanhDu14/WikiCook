# modules/security-group/main.tf
# Security group cho từng lớp; rule tách riêng (aws_vpc_security_group_*_rule) để tránh vòng phụ thuộc.
#   CloudFront VPC origin → ALB :80 (rule ở module cloudfront) → ECS :8080 → RDS :5432 / EFS :2049 / endpoint :443

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_security_group" "alb" {
  # checkov:skip=CKV2_AWS_5: "Attached by other modules (alb, ecs, rds, efs, vpc-endpoints); checkov cannot follow module outputs"
  name        = "${local.name}-sg-alb"
  description = "Internal ALB, reached only by the CloudFront VPC origin"
  vpc_id      = var.vpc_id

  tags = {
    Name = "${local.name}-sg-alb"
  }
}

resource "aws_security_group" "app" {
  # checkov:skip=CKV2_AWS_5: "Attached by other modules (alb, ecs, rds, efs, vpc-endpoints); checkov cannot follow module outputs"
  name        = "${local.name}-sg-app"
  description = "ECS Fargate tasks"
  vpc_id      = var.vpc_id

  tags = {
    Name = "${local.name}-sg-app"
  }
}

resource "aws_security_group" "db" {
  # checkov:skip=CKV2_AWS_5: "Attached by other modules (alb, ecs, rds, efs, vpc-endpoints); checkov cannot follow module outputs"
  name        = "${local.name}-sg-db"
  description = "RDS PostgreSQL"
  vpc_id      = var.vpc_id

  tags = {
    Name = "${local.name}-sg-db"
  }
}

resource "aws_security_group" "efs" {
  # checkov:skip=CKV2_AWS_5: "Attached by other modules (alb, ecs, rds, efs, vpc-endpoints); checkov cannot follow module outputs"
  name        = "${local.name}-sg-efs"
  description = "EFS mount target"
  vpc_id      = var.vpc_id

  tags = {
    Name = "${local.name}-sg-efs"
  }
}

resource "aws_security_group" "endpoints" {
  # checkov:skip=CKV2_AWS_5: "Attached by other modules (alb, ecs, rds, efs, vpc-endpoints); checkov cannot follow module outputs"
  name        = "${local.name}-sg-vpce"
  description = "Interface VPC endpoints"
  vpc_id      = var.vpc_id

  tags = {
    Name = "${local.name}-sg-vpce"
  }
}

# ---------- ALB ----------

# Ingress của ALB (từ CloudFront VPC origin) do module cloudfront gắn: SG của CloudFront chỉ có sau khi tạo VPC origin

resource "aws_vpc_security_group_egress_rule" "alb_to_app" {
  security_group_id            = aws_security_group.alb.id
  description                  = "Forward to ECS tasks"
  referenced_security_group_id = aws_security_group.app.id
  ip_protocol                  = "tcp"
  from_port                    = var.app_port
  to_port                      = var.app_port
}

# ---------- App ----------

resource "aws_vpc_security_group_ingress_rule" "app_from_alb" {
  security_group_id            = aws_security_group.app.id
  description                  = "Traffic from ALB"
  referenced_security_group_id = aws_security_group.alb.id
  ip_protocol                  = "tcp"
  from_port                    = var.app_port
  to_port                      = var.app_port
}

# HTTPS ra ngoài: Google OAuth, Gemini (khi ECS tự gọi), API AWS qua NAT / endpoint
resource "aws_vpc_security_group_egress_rule" "app_https" {
  security_group_id = aws_security_group.app.id
  description       = "HTTPS outbound"
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 443
  to_port           = 443
}

resource "aws_vpc_security_group_egress_rule" "app_smtp" {
  security_group_id = aws_security_group.app.id
  description       = "SES SMTP submission (STARTTLS)"
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 587
  to_port           = 587
}

resource "aws_vpc_security_group_egress_rule" "app_to_db" {
  security_group_id            = aws_security_group.app.id
  description                  = "PostgreSQL"
  referenced_security_group_id = aws_security_group.db.id
  ip_protocol                  = "tcp"
  from_port                    = 5432
  to_port                      = 5432
}

resource "aws_vpc_security_group_egress_rule" "app_to_efs" {
  security_group_id            = aws_security_group.app.id
  description                  = "NFS to EFS"
  referenced_security_group_id = aws_security_group.efs.id
  ip_protocol                  = "tcp"
  from_port                    = 2049
  to_port                      = 2049
}

# ---------- Data ----------

resource "aws_vpc_security_group_ingress_rule" "db_from_app" {
  security_group_id            = aws_security_group.db.id
  description                  = "PostgreSQL from ECS tasks"
  referenced_security_group_id = aws_security_group.app.id
  ip_protocol                  = "tcp"
  from_port                    = 5432
  to_port                      = 5432
}

resource "aws_vpc_security_group_ingress_rule" "efs_from_app" {
  security_group_id            = aws_security_group.efs.id
  description                  = "NFS from ECS tasks"
  referenced_security_group_id = aws_security_group.app.id
  ip_protocol                  = "tcp"
  from_port                    = 2049
  to_port                      = 2049
}

resource "aws_vpc_security_group_ingress_rule" "endpoints_from_app" {
  security_group_id            = aws_security_group.endpoints.id
  description                  = "HTTPS from ECS tasks"
  referenced_security_group_id = aws_security_group.app.id
  ip_protocol                  = "tcp"
  from_port                    = 443
  to_port                      = 443
}
