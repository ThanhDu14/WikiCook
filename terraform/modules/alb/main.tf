# modules/alb/main.tf
# ALB internal ở lớp app: origin ổn định cho CloudFront VPC origin, health check, deploy không gián đoạn.
# Listener HTTP :80 — chỉ CloudFront (trong VPC) gọi tới, TLS kết thúc ở CloudFront.

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_lb" "this" {
  # checkov:skip=CKV_AWS_91: "Access logs disabled to reduce cost in demo environment"
  # checkov:skip=CKV_AWS_150: "Deletion protection off so the demo stack can be destroyed"
  # checkov:skip=CKV2_AWS_20: "Internal ALB without HTTPS listener; viewers use HTTPS at CloudFront"
  # checkov:skip=CKV2_AWS_28: "WAF is attached to CloudFront, the only entry point"
  name                       = "${local.name}-alb"
  internal                   = true
  load_balancer_type         = "application"
  subnets                    = var.subnet_ids
  security_groups            = var.security_group_ids
  drop_invalid_header_fields = true
  idle_timeout               = var.idle_timeout

  tags = {
    Name = "${local.name}-alb"
  }
}

resource "aws_lb_target_group" "app" {
  # checkov:skip=CKV_AWS_378: "Traffic stays inside the VPC between the internal ALB and the tasks"
  name                 = "${local.name}-tg-app"
  port                 = var.target_port
  protocol             = "HTTP"
  target_type          = "ip"
  vpc_id               = var.vpc_id
  deregistration_delay = 30

  health_check {
    path                = var.health_check_path
    matcher             = "200"
    interval            = 15
    timeout             = 5
    healthy_threshold   = 2
    unhealthy_threshold = 3
  }

  tags = {
    Name = "${local.name}-tg-app"
  }
}

resource "aws_lb_listener" "http" {
  # checkov:skip=CKV_AWS_2: "Internal listener; viewers use HTTPS at CloudFront"
  # checkov:skip=CKV_AWS_103: "No TLS on the internal listener"
  load_balancer_arn = aws_lb.this.arn
  port              = 80
  protocol          = "HTTP"

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.app.arn
  }
}
