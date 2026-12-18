output "alb_arn" {
  description = "ARN of the ALB (CloudFront VPC origin)"
  value       = aws_lb.this.arn
}

output "alb_dns_name" {
  description = "Internal DNS name of the ALB"
  value       = aws_lb.this.dns_name
}

output "alb_arn_suffix" {
  description = "ARN suffix of the ALB (CloudWatch dimension)"
  value       = aws_lb.this.arn_suffix
}

output "target_group_arn" {
  description = "ARN of the application target group"
  value       = aws_lb_target_group.app.arn
}

output "target_group_arn_suffix" {
  description = "ARN suffix of the target group (CloudWatch dimension)"
  value       = aws_lb_target_group.app.arn_suffix
}
