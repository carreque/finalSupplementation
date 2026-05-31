variable "eks_cluster_name" {
  type        = string
  description = "EKS cluster name — used to tag subnets for load balancer discovery"
}