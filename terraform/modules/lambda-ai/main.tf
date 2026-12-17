# modules/lambda-ai/main.tf
# Lambda proxy gọi Gemini, đặt NGOÀI VPC: tự ra internet, không tốn NAT.
# ECS gọi bằng lambda:Invoke qua VPC endpoint; API key chỉ nằm trong secret mà Lambda đọc.

locals {
  name = "${var.project_name}-${var.environment}-ai"
}

data "archive_file" "this" {
  type        = "zip"
  source_dir  = "${path.module}/src"
  output_path = "${path.root}/.build/${local.name}.zip"
}

resource "aws_cloudwatch_log_group" "this" {
  # checkov:skip=CKV_AWS_158: "AWS managed encryption is sufficient for demo logs"
  # checkov:skip=CKV_AWS_338: "Short retention keeps demo costs low"
  name              = "/aws/lambda/${local.name}"
  retention_in_days = var.log_retention_days
}

resource "aws_iam_role" "this" {
  name = "${local.name}-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_role_policy" "this" {
  name = "logs-and-gemini-secret"
  role = aws_iam_role.this.id

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Effect   = "Allow"
        Action   = ["logs:CreateLogStream", "logs:PutLogEvents"]
        Resource = "${aws_cloudwatch_log_group.this.arn}:*"
      },
      {
        Effect   = "Allow"
        Action   = "secretsmanager:GetSecretValue"
        Resource = var.gemini_secret_arn
      }
    ]
  })
}

resource "aws_lambda_function" "this" {
  # checkov:skip=CKV_AWS_117: "Kept outside the VPC on purpose: reaches Gemini without a NAT"
  # checkov:skip=CKV_AWS_116: "Synchronous invoke from the app; no DLQ needed"
  # checkov:skip=CKV_AWS_115: "Reserved concurrency not set: new accounts have a low concurrency quota"
  # checkov:skip=CKV_AWS_173: "Environment holds only ARNs and URLs, no secrets"
  # checkov:skip=CKV_AWS_272: "Code signing not required for demo"
  function_name    = local.name
  description      = "Proxy from wikicook-app to the Gemini API"
  role             = aws_iam_role.this.arn
  runtime          = "python3.13"
  architectures    = ["arm64"]
  handler          = "handler.handler"
  filename         = data.archive_file.this.output_path
  source_code_hash = data.archive_file.this.output_base64sha256
  timeout          = var.timeout_seconds
  memory_size      = var.memory_mb

  environment {
    variables = {
      GEMINI_SECRET_ARN = var.gemini_secret_arn
    }
  }

  tracing_config {
    mode = "PassThrough"
  }

  depends_on = [aws_cloudwatch_log_group.this, aws_iam_role_policy.this]
}
