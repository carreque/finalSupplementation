variable "oidc_provider_arn" {
  type        = string
  description = "ARN of the EKS OIDC provider"
}

variable "oidc_provider_url" {
  type        = string
  description = "URL of the EKS OIDC provider (without https://)"
}

variable "db_resource_id" {
  type        = string
  description = "RDS resource ID — used to scope the rds-db:connect policy"
}

variable "k8s_namespace" {
  type        = string
  description = "Kubernetes namespace where the application runs"
  default     = "default"
}

variable "k8s_service_account" {
  type        = string
  description = "Kubernetes ServiceAccount name that will assume this role"
  default     = "app-service-account"
}

variable "db_username" {
  type        = string
  description = "PostgreSQL IAM user that the app connects as"
  default     = "app_user"
}

variable "sqs_queue_arn" {
  type        = string
  description = "ARN of the SQS queue the application is allowed to send messages to"
}
