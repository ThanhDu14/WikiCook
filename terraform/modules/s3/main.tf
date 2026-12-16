# modules/s3/main.tf
# Bucket private: chặn public, mã hoá SSE-S3, chủ bucket sở hữu object.
# Bucket policy (chỉ CloudFront OAC đọc + chặn non-TLS) do module cloudfront gắn vì cần ARN distribution.

resource "aws_s3_bucket" "this" {
  # checkov:skip=CKV_AWS_18: "Access logging is omitted for cost optimization in demo environment"
  # checkov:skip=CKV_AWS_144: "Cross-region replication not required for demo environment"
  # checkov:skip=CKV_AWS_145: "SSE-S3 (AES256) is sufficient; KMS CMK incurs unnecessary costs"
  # checkov:skip=CKV_AWS_21: "Versioning off: web build is reproducible, media is demo data"
  # checkov:skip=CKV2_AWS_61: "No lifecycle rules needed for demo data"
  # checkov:skip=CKV2_AWS_62: "Bucket event notification not required"
  bucket        = var.bucket_name
  force_destroy = var.force_destroy

  tags = {
    Name = var.bucket_name
  }
}

resource "aws_s3_bucket_ownership_controls" "this" {
  bucket = aws_s3_bucket.this.id

  rule {
    object_ownership = "BucketOwnerEnforced"
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "this" {
  bucket = aws_s3_bucket.this.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_public_access_block" "this" {
  bucket = aws_s3_bucket.this.id

  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}
