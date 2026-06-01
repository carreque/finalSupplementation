variable "aws_access_key" {
  description = "AWS access key ID used to authenticate the AWS provider"
  type        = string
  sensitive   = true
}

variable "aws_secret_key" {
  description = "AWS secret access key used to authenticate the AWS provider"
  type        = string
  sensitive   = true
}

variable "grafana_admin_password" {
  description = "Grafana admin user password"
  type        = string
  sensitive   = true
}

variable "alertmanager_smtp_from" {
  description = "Gmail address used as the sender for Alertmanager email notifications"
  type        = string
}

variable "alertmanager_smtp_to" {
  description = "Recipient email address for Alertmanager notifications"
  type        = string
}

variable "alertmanager_smtp_password" {
  description = "Gmail App Password for SMTP authentication (not your regular Gmail password)"
  type        = string
  sensitive   = true
}

variable "admin_iam_principal_arns" {
  description = "IAM user/role ARNs granted EKS cluster-admin access via Access Entries. If left empty, falls back to the reference deployment's principals scoped to the authenticated account."
  type        = list(string)
  default     = []
}

variable "domain_name" {
  description = "Root domain used for the ACM certificate and the ingress host. The evaluator sets this to the domain they own."
  type        = string
  default     = "carloscloudengineer.com"
}

variable "hosted_zone_id" {
  description = "ID of an existing Route53 hosted zone for domain_name (e.g. Z0123456789ABCDEFGHIJ). The evaluator supplies their own zone here. If left empty, the zone is looked up by domain_name instead."
  type        = string
  default     = ""
}
