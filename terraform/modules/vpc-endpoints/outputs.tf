output "lambda_endpoint_id" {
  description = "ID of the Lambda interface endpoint"
  value       = aws_vpc_endpoint.lambda.id
}
