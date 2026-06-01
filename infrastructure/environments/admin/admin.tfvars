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
# a different account whose principals differ. It allows to apply kubectl commands against the cluster. 
# admin_iam_principal_arns = [
#   "arn:aws:iam::123456789012:role/MyAdminRole",
#   "arn:aws:iam::123456789012:user/me",
# ]

#ACM
domain_name    = ""
hosted_zone_id = ""
