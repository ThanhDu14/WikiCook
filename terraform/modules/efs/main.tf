# modules/efs/main.tf
# EFS cho ảnh bìa công thức mà backend đang ghi ra đĩa (WIKICOOK_MEDIA_DIR).
# Ổ của Fargate mất khi task khởi động lại, nên thư mục này phải nằm trên EFS.

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_efs_file_system" "this" {
  # checkov:skip=CKV_AWS_184: "AWS managed key is sufficient; KMS CMK incurs unnecessary costs"
  creation_token   = "${local.name}-media"
  encrypted        = true
  performance_mode = "generalPurpose"
  throughput_mode  = "elastic"

  tags = {
    Name = "${local.name}-media"
  }
}

resource "aws_efs_backup_policy" "this" {
  file_system_id = aws_efs_file_system.this.id

  backup_policy {
    status = var.enable_backup ? "ENABLED" : "DISABLED"
  }
}

# count thay vì for_each: subnet ID chỉ biết sau khi apply
resource "aws_efs_mount_target" "this" {
  count = length(var.subnet_ids)

  file_system_id  = aws_efs_file_system.this.id
  subnet_id       = var.subnet_ids[count.index]
  security_groups = var.security_group_ids
}

# Thư mục /media thuộc uid/gid 1001 = user "wikicook" trong image backend
resource "aws_efs_access_point" "this" {
  file_system_id = aws_efs_file_system.this.id

  posix_user {
    uid = var.posix_uid
    gid = var.posix_gid
  }

  root_directory {
    path = "/media"
    creation_info {
      owner_uid   = var.posix_uid
      owner_gid   = var.posix_gid
      permissions = "0755"
    }
  }

  tags = {
    Name = "${local.name}-media-ap"
  }
}

# Chỉ cho mount qua TLS + access point
resource "aws_efs_file_system_policy" "this" {
  file_system_id = aws_efs_file_system.this.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Sid       = "DenyInsecureTransport"
        Effect    = "Deny"
        Principal = { AWS = "*" }
        Action    = "*"
        Resource  = aws_efs_file_system.this.arn
        Condition = { Bool = { "aws:SecureTransport" = "false" } }
      },
      {
        Sid       = "AllowMountThroughAccessPoint"
        Effect    = "Allow"
        Principal = { AWS = "*" }
        Action    = ["elasticfilesystem:ClientMount", "elasticfilesystem:ClientWrite"]
        Resource  = aws_efs_file_system.this.arn
        Condition = { StringEquals = { "elasticfilesystem:AccessPointArn" = aws_efs_access_point.this.arn } }
      }
    ]
  })
}
