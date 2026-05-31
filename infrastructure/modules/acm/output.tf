output "certificate_arn" {
  description = "ARN of the validated ACM certificate"
  value       = aws_acm_certificate_validation.main.certificate_arn
}

output "hosted_zone_id" {
  description = "Route53 hosted zone ID used for DNS validation"
  value       = local.hosted_zone_id
}
