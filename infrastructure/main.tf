# Account ID of the credentials the AWS provider is authenticated with.
# Everything below derives from this, so switching credentials switches accounts.
data "aws_caller_identity" "current" {}

locals {
  eks_cluster_name = "final-supplementation-eks"

  # Reference-deployment cluster admins, scoped to the authenticated account.
  # Used only when var.admin_iam_principal_arns is left empty.
  default_admin_iam_principal_arns = [
    "arn:aws:iam::${data.aws_caller_identity.current.account_id}:user/carlos",
    "arn:aws:iam::${data.aws_caller_identity.current.account_id}:role/aws-reserved/sso.amazonaws.com/AWSReservedSSO_AdministratorAccess_3a013d1063b47157",
  ]

  admin_iam_principal_arns = length(var.admin_iam_principal_arns) > 0 ? var.admin_iam_principal_arns : local.default_admin_iam_principal_arns
}

module "ecr" {
  source = "./modules/ecr"
  frontend_repository_name = "final-supplementation-ui"
  backend_repository_name = "final-supplementation-be"
}

module "vpc" {
  source           = "./modules/vpc"
  eks_cluster_name = local.eks_cluster_name
}

module "eks" {
  source             = "./modules/eks"
  vpc_id             = module.vpc.vpc_id
  private_subnet_ids = module.vpc.private_subnet_ids
  public_subnet_ids  = module.vpc.public_subnet_ids
  cluster_name       = local.eks_cluster_name
  admin_iam_principal_arns = local.admin_iam_principal_arns

  # Force MODULE-level total ordering: every resource in module.vpc (notably
  # the NAT gateways) is destroyed strictly AFTER every resource in module.eks.
  # Without this, Terraform infers dependencies only on the specific outputs
  # referenced above (vpc_id, subnet_ids), and happily destroys NAT gateways
  # in parallel with cluster workloads. Once NAT is gone, LBC pods in private
  # subnets lose STS/EC2/ELB egress and can no longer release Ingress
  # finalizers — leaving orphan ALBs that block the IGW detach later. See
  # infrastructureDestroyIssues.md (second incident) for the full story.
  depends_on = [module.vpc]
}

module "rds" {
  source             = "./modules/rds"
  vpc_id             = module.vpc.vpc_id
  vpc_cidr           = module.vpc.vpc_cidr
  private_subnet_ids = module.vpc.private_subnet_ids
  node_security_group_id                 = module.eks.node_security_group_id
  cluster_security_group_id              = module.eks.cluster_security_group_id
  eks_managed_cluster_security_group_id  = module.eks.eks_managed_cluster_security_group_id
  lambda_security_group_id               = module.lambda.security_group_id
}

module "irsa" {
  source = "./modules/irsa"
  k8s_namespace = "bootcamp"
  k8s_service_account = "fp-be"
  db_username = "masterUsername"
  oidc_provider_arn = module.eks.oidc_provider_arn
  oidc_provider_url = module.eks.oidc_provider_url
  db_resource_id    = module.rds.db_resource_id
  sqs_queue_arn     = module.sqs_event.queue_arn
}

module "acm" {
  source             = "./modules/acm"
  domain_name        = var.domain_name
  create_hosted_zone = var.create_hosted_zone
}

module "alb_controller" {
  source            = "./modules/alb-controller"
  cluster_name      = local.eks_cluster_name
  oidc_provider_arn = module.eks.oidc_provider_arn
  oidc_provider_url = module.eks.oidc_provider_url
  vpc_id            = module.vpc.vpc_id

  # Explicit total-ordering: every resource in this module (including the
  # helm_release) is fully destroyed before any resource in module.eks starts
  # destroying. Without this, OpenTofu can race the Helm uninstall against
  # aws_eks_cluster deletion, causing Kubernetes auth failures.
  #otherwise it will throw an error and this command should be executed: tofu state rm module.alb_controller.helm_release.alb_controller
  depends_on = [module.eks]
}

module "sqs_event" {
  source          = "./modules/sqs"
  aws_account_id  = data.aws_caller_identity.current.account_id
  fifo_queue_name = "payment-process-sqs.fifo"
}

module "lambda" {
  source               = "./modules/lambda"
  aws_account_id       = data.aws_caller_identity.current.account_id
  lambda_function_name = "helloWorld"
  sqs_arn              = module.sqs_event.queue_arn
  dlq_arn              = module.sqs_event.dlq_arn
  vpc_id               = module.vpc.vpc_id
  private_subnet_ids   = module.vpc.private_subnet_ids
  db_resource_id       = module.rds.db_resource_id
  db_host              = module.rds.db_host
  db_name              = module.rds.db_name
  db_username          = module.rds.db_username
}

module "cluster_autoscaler" {
  source            = "./modules/cluster-autoscaler"
  cluster_name      = local.eks_cluster_name
  oidc_provider_arn = module.eks.oidc_provider_arn
  oidc_provider_url = module.eks.oidc_provider_url

  depends_on = [module.eks]
}

module "ebs_csi_driver" {
  source            = "./modules/ebs-csi-driver"
  cluster_name      = local.eks_cluster_name
  oidc_provider_arn = module.eks.oidc_provider_arn
  oidc_provider_url = module.eks.oidc_provider_url

  depends_on = [module.eks]
}

module "prometheus" {
  source                     = "./modules/prometheus"
  grafana_admin_password     = var.grafana_admin_password
  alertmanager_smtp_from     = var.alertmanager_smtp_from
  alertmanager_smtp_to       = var.alertmanager_smtp_to
  alertmanager_smtp_password = var.alertmanager_smtp_password

  depends_on = [module.ebs_csi_driver, module.alb_controller]
}
