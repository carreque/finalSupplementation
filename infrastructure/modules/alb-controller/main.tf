resource "aws_iam_policy" "alb_controller" {
  name   = "AWSLoadBalancerControllerIAMPolicy"
  policy = file("${path.module}/iam_policy.json")
}

resource "aws_iam_role" "alb_controller" {
  name = "${var.cluster_name}-alb-controller-role"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Federated = var.oidc_provider_arn }
      Action    = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${var.oidc_provider_url}:sub" = "system:serviceaccount:kube-system:aws-load-balancer-controller"
          "${var.oidc_provider_url}:aud" = "sts.amazonaws.com"
        }
      }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "alb_controller" {
  role       = aws_iam_role.alb_controller.name
  policy_arn = aws_iam_policy.alb_controller.arn
}

resource "helm_release" "alb_controller" {
  name       = "aws-load-balancer-controller"
  repository = "https://aws.github.io/eks-charts"
  chart      = "aws-load-balancer-controller"
  version    = "1.11.0"
  namespace  = "kube-system"
  timeout    = 1800

  set {
    name  = "clusterName"
    value = var.cluster_name
  }

  set {
    name  = "serviceAccount.name"
    value = "aws-load-balancer-controller"
  }

  set {
    name  = "serviceAccount.annotations.eks\\.amazonaws\\.com/role-arn"
    value = aws_iam_role.alb_controller.arn
  }

  set {
    name  = "vpcId"
    value = var.vpc_id
  }

  depends_on = [aws_iam_role_policy_attachment.alb_controller]
}

# Destroy-time safety net: force LBC to reap every ALB/NLB it owns BEFORE the
# controller pod is uninstalled. Terraform destroys in reverse creation order,
# so depends_on = [helm_release.alb_controller] guarantees this resource is
# destroyed first → its destroy provisioner runs while the controller is still
# alive to release Ingress/Service finalizers. Without this, an orphan ALB can
# survive teardown and block IGW detach on `tofu destroy`.
resource "null_resource" "lbc_pre_destroy_cleanup" {
  # Captured at apply time — destroy provisioners can only read self.*
  triggers = {
    cluster_name = var.cluster_name
    region       = "us-east-1"
  }

  depends_on = [helm_release.alb_controller]

  provisioner "local-exec" {
    when = destroy
    # Cross-platform interpreter selection, evaluated at destroy time.
    # On Windows a bare "bash" resolves to WSL's stub in System32 (ahead of Git
    # on PATH), which fails when no WSL distro is installed — so we point at Git
    # Bash by full path. On Linux/macOS that path is absent, so we fall back to
    # /bin/bash. fileexists() takes a string literal (no var/local/resource
    # reference), which is the only kind of expression a destroy-time provisioner
    # permits besides self.*, so this works without a manual per-OS edit.
    interpreter = [
      fileexists("C:/Program Files/Git/bin/bash.exe") ? "C:/Program Files/Git/bin/bash.exe" :
      fileexists("C:/Program Files/Git/usr/bin/bash.exe") ? "C:/Program Files/Git/usr/bin/bash.exe" :
      "/bin/bash",
      "-c",
    ]
    command     = <<-EOT
      set -e
      KUBECONFIG=$(mktemp)
      aws eks update-kubeconfig \
        --name ${self.triggers.cluster_name} \
        --region ${self.triggers.region} \
        --kubeconfig "$KUBECONFIG"

      KUBECONFIG=$KUBECONFIG kubectl delete ingress -A --all \
        --ignore-not-found --wait --timeout=10m
      KUBECONFIG=$KUBECONFIG kubectl delete svc -A \
        --field-selector spec.type=LoadBalancer \
        --ignore-not-found --wait --timeout=10m

      rm -f "$KUBECONFIG"
    EOT
  }
}
