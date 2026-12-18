# modules/rds/main.tf
# RDS PostgreSQL 16 (pgvector, pg_trgm, unaccent có sẵn) ở lớp data, Single-AZ.
# Mật khẩu master do RDS quản lý trong Secrets Manager (manage_master_user_password).

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_db_subnet_group" "this" {
  name       = "${local.name}-db-subnets"
  subnet_ids = var.subnet_ids

  tags = {
    Name = "${local.name}-db-subnets"
  }
}

resource "aws_db_parameter_group" "this" {
  name   = "${local.name}-pg16"
  family = "postgres16"

  # Chỉ nhận kết nối TLS
  # Tham số static: AWS lưu apply_method = pending-reboot (khai báo để plan không lệch mãi)
  parameter {
    name         = "rds.force_ssl"
    value        = "1"
    apply_method = "pending-reboot"
  }

  tags = {
    Name = "${local.name}-pg16"
  }
}

resource "aws_db_instance" "this" {
  # checkov:skip=CKV_AWS_157: "Single-AZ by design for the demo environment (cost)"
  # checkov:skip=CKV_AWS_293: "Deletion protection off so the demo stack can be destroyed"
  # checkov:skip=CKV_AWS_118: "Enhanced monitoring disabled to reduce cost"
  # checkov:skip=CKV_AWS_353: "Performance Insights disabled to reduce cost"
  # checkov:skip=CKV_AWS_129: "PostgreSQL log export disabled to reduce cost"
  # checkov:skip=CKV_AWS_161: "IAM database authentication not used by the JDBC client"
  # checkov:skip=CKV2_AWS_30: "Query logging disabled to reduce cost"
  identifier     = "${local.name}-db"
  engine         = "postgres"
  engine_version = var.engine_version
  instance_class = var.instance_class

  allocated_storage     = var.allocated_storage
  max_allocated_storage = var.allocated_storage * 2
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name                     = var.db_name
  username                    = var.username
  manage_master_user_password = true

  db_subnet_group_name   = aws_db_subnet_group.this.name
  parameter_group_name   = aws_db_parameter_group.this.name
  vpc_security_group_ids = var.security_group_ids
  availability_zone      = var.availability_zone
  multi_az               = false
  publicly_accessible    = false

  backup_retention_period    = var.backup_retention_days
  copy_tags_to_snapshot      = true
  auto_minor_version_upgrade = true
  apply_immediately          = true
  deletion_protection        = false
  skip_final_snapshot        = true

  tags = {
    Name = "${local.name}-db"
  }
}
