aws_access_key=""
aws_secret_key=""

alertmanager_smtp_password=""
alertmanager_smtp_to=""
alertmanager_smtp_from=""

#Grafana user is admin
grafana_admin_password=""

# ----- Optional overrides (defaults target the reference deployment) -----

# EKS cluster-admin principals. Leave unset to grant the reference deployment's
# carlos user + SSO admin role in the authenticated account; set to deploy into
# a different account whose principals differ.
# admin_iam_principal_arns = [
#   "arn:aws:iam::123456789012:role/MyAdminRole",
#   "arn:aws:iam::123456789012:user/me",
# ]

# Domain for the ACM certificate and Route53 hosted zone (defaults to
# carloscloudengineer.com). Set create_hosted_zone=true to create a new zone for
# a domain you don't yet host in this account, then point your registrar at its
# nameservers.
# domain_name        = "example.com"
# create_hosted_zone = false
