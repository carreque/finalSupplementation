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
  description = "Gmail App Password for SMTP authentication"
  type        = string
  sensitive   = true
}
