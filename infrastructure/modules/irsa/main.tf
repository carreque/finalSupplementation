# IAM role that the pod's ServiceAccount assumes
resource "aws_iam_role" "app_rds_role" {
  name = "final-supplementation-app-rds-role"

  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect = "Allow"
      Principal = {
        Federated = var.oidc_provider_arn
      }
      Action = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${var.oidc_provider_url}:sub" = "system:serviceaccount:${var.k8s_namespace}:${var.k8s_service_account}"
          "${var.oidc_provider_url}:aud" = "sts.amazonaws.com"
        }
      }
    }]
  })
}

# Policy that allows generating RDS auth tokens for the specific DB user
resource "aws_iam_policy" "rds_connect" {
  name        = "final-supplementation-rds-connect"
  description = "Allow the application pod to authenticate to RDS via IAM"

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "rds-db:connect"
      Resource = "arn:aws:rds-db:*:*:dbuser:${var.db_resource_id}/${var.db_username}"
    }]
  })
}

resource "aws_iam_role_policy_attachment" "app_rds_connect" {
  role       = aws_iam_role.app_rds_role.name
  policy_arn = aws_iam_policy.rds_connect.arn
}

resource "aws_iam_policy" "sqs_send_message" {
  name        = "final-supplementation-sqs-send-message"
  description = "Allow the application pod to send messages to the payment SQS queue"

  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "sqs:SendMessage"
      Resource = var.sqs_queue_arn
    }]
  })
}

resource "aws_iam_role_policy_attachment" "app_sqs_send_message" {
  role       = aws_iam_role.app_rds_role.name
  policy_arn = aws_iam_policy.sqs_send_message.arn
}
