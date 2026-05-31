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
  description = "Root domain used for the ACM certificate and Route53 hosted zone"
  type        = string
  default     = "carloscloudengineer.com"
}

variable "create_hosted_zone" {
  description = "Set to true to create a new Route53 hosted zone for domain_name; false to look up an existing one"
  type        = bool
  default     = false
}
