variable "domain_name" {
  description = "Root domain name for the ACM certificate and Route53 hosted zone"
  type        = string
}

variable "create_hosted_zone" {
  description = "Set to true to create a new Route53 hosted zone; false to look up an existing one"
  type        = bool
  default     = false
}
