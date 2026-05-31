variable "vpc_id" {
  type        = string
  description = "VPC id"
}

variable "vpc_cidr" {
  type        = string
  description = "VPC CIDR — used to scope RDS ingress to the VPC"
}

variable "private_subnet_ids" {
  type        = list(string)
  description = "Private subnet IDs for the RDS subnet group (min 2 AZs required)"
}

variable "node_security_group_id" {
  type        = string
  description = "EKS Node security group ID"
}

variable "cluster_security_group_id" {
  type        = string
  description = "EKS Cluster (control plane) security group ID"
}

variable "eks_managed_cluster_security_group_id" {
  type        = string
  description = "EKS auto-managed cluster security group ID (attached to nodes by default)"
}

variable "lambda_security_group_id" {
  type        = string
  description = "Lambda security group ID allowed to connect to RDS on port 5432"
}
