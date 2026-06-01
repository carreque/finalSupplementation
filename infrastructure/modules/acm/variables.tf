variable "domain_name" {
  description = "Root domain name for the ACM certificate (a *.domain SAN is added automatically)"
  type        = string
}

variable "hosted_zone_id" {
  description = "ID of an existing Route53 hosted zone to place the DNS validation records in. If empty, the zone is looked up by domain_name."
  type        = string
  default     = ""
}
