output "role_arn" {
  value       = aws_iam_role.app_rds_role.arn
  description = "ARN to annotate on the Kubernetes ServiceAccount"
}
