output "fqdn" {
  description = "FQDN of the record"
  value       = aws_route53_record.alias["A"].fqdn
}
