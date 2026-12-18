# modules/route53/main.tf
# Bản ghi alias (A + AAAA) trỏ tên miền về CloudFront.

resource "aws_route53_record" "alias" {
  for_each = toset(["A", "AAAA"])

  zone_id = var.zone_id
  name    = var.record_name
  type    = each.value

  alias {
    name                   = var.target_domain_name
    zone_id                = var.target_hosted_zone_id
    evaluate_target_health = false
  }
}
