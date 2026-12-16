# modules/vpc-endpoints/main.tf
# Interface endpoint Lambda: ECS → Lambda AI đi trong VPC (PrivateLink).
# Endpoint policy chỉ cho task role gọi đúng function AI, dù IAM có cấp dư.

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_vpc_endpoint" "lambda" {
  vpc_id              = var.vpc_id
  service_name        = "com.amazonaws.${var.aws_region}.lambda"
  vpc_endpoint_type   = "Interface"
  subnet_ids          = var.subnet_ids
  security_group_ids  = var.security_group_ids
  private_dns_enabled = true

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = "*"
      Action    = "lambda:InvokeFunction"
      Resource  = [var.lambda_function_arn, "${var.lambda_function_arn}:*"]
      Condition = {
        ArnEquals = { "aws:PrincipalArn" = var.allowed_principal_arns }
      }
    }]
  })

  tags = {
    Name = "${local.name}-vpce-lambda"
  }
}
