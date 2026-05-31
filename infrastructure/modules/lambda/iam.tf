data "aws_iam_policy" "lambda_sqs_execution_role_policy" {
  arn = "arn:aws:iam::aws:policy/service-role/AWSLambdaSQSQueueExecutionRole"
}

data "aws_iam_policy" "lambda_vpc_access_policy" {
  arn = "arn:aws:iam::aws:policy/service-role/AWSLambdaVPCAccessExecutionRole"
}

resource "aws_iam_role" "lambda_execution_role_for_payment_processing_source_mapping" {
  name = "lambda_execution_role_processing_source_mapping"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Action = "sts:AssumeRole"
        Effect = "Allow"
        Principal = {
          Service = "lambda.amazonaws.com"
        }
      }
    ]
  })
}

resource "aws_iam_role_policy_attachment" "attach_permissions_to_role_sqs_queue_execution_event_mapping" {
  role = aws_iam_role.lambda_execution_role_for_payment_processing_source_mapping.name
  policy_arn = data.aws_iam_policy.lambda_sqs_execution_role_policy.arn
}

resource "aws_iam_role_policy_attachment" "attach_vpc_access_policy_to_lambda_role" {
  role       = aws_iam_role.lambda_execution_role_for_payment_processing_source_mapping.name
  policy_arn = data.aws_iam_policy.lambda_vpc_access_policy.arn
}

resource "aws_iam_policy" "create_and_write_log_group_lambda" {
  name = "logging_policy_lambda"
  policy = templatefile("${path.module}/lambda_policy.json", {
    "aws_account_id" = "${var.aws_account_id}"
    "arn_sync_lambda_log_group" = "${aws_cloudwatch_log_group.log_group_payment_process_source_mapping.arn}"
  })
}

resource "aws_iam_policy" "lambda_rds_connect" {
  name = "lambda_rds_connect_policy"
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "rds-db:connect"
      Resource = "arn:aws:rds-db:*:*:dbuser:${var.db_resource_id}/masterUsername"
    }]
  })
}

resource "aws_iam_role_policy_attachment" "attach_rds_connect_to_lambda_role" {
  role       = aws_iam_role.lambda_execution_role_for_payment_processing_source_mapping.name
  policy_arn = aws_iam_policy.lambda_rds_connect.arn
}