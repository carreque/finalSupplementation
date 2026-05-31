variable "vpc_id" {
  type        = string
  description = "VPC id"
}

variable "private_subnet_ids" {
  type        = list(string)
  description = "Private subnet IDs for EKS nodes"
}

variable "public_subnet_ids" {
  type        = list(string)
  description = "Public subnet IDs for internet-facing load balancers"
}

variable "cluster_name" {
  type        = string
  description = "EKS cluster name"
  default     = "final-supplementation-eks"
}

variable "kubernetes_version" {
  type        = string
  description = "Kubernetes version"
  default     = "1.31"
}

variable "admin_iam_principal_arns" {
  type        = list(string)
  description = "IAM user/role ARNs granted cluster-admin access via EKS Access Entries"
  default     = []
}