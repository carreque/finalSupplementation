resource "aws_security_group" "lambda_sg" {
  name        = "lambda-payment-sg"
  description = "Security group for the payment processing Lambda"
  vpc_id      = var.vpc_id

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_lambda_layer_version" "psycopg2" {
  filename            = "${path.module}/psycopg2_layer.zip"
  layer_name          = "psycopg2-python39"
  compatible_runtimes = ["python3.9"]
  source_code_hash    = filebase64sha256("${path.module}/psycopg2_layer.zip")
}

resource "aws_lambda_function" "event_source_mapping_lambda_for_payment_processing" {
  function_name    = var.lambda_function_name
  role             = aws_iam_role.lambda_execution_role_for_payment_processing_source_mapping.arn
  timeout          = 30
  runtime          = "python3.9"
  architectures    = ["x86_64"]
  handler          = "lambdaPayment.handler"
  filename         = "${path.module}/lambdaPaymentCode.zip"
  source_code_hash = filebase64sha256("${path.module}/lambdaPaymentCode.zip")
  layers           = [aws_lambda_layer_version.psycopg2.arn]
  depends_on       = [aws_cloudwatch_log_group.log_group_payment_process_source_mapping]
  vpc_config {
    subnet_ids         = var.private_subnet_ids
    security_group_ids = [aws_security_group.lambda_sg.id]
  }
  environment {
    variables = {
      "DB_HOST"          = var.db_host
      "DB_NAME"          = var.db_name
      "DB_USERNAME"      = var.db_username
      "DB_PORT"          = 5432
      "SIM_FAILURE_RATE" = tostring(var.sim_failure_rate)
    }
  }
}

# Second function reusing the same package — different handler (dlq_handler)
# so the IAM/VPC/env wiring stays identical without code duplication.
resource "aws_lambda_function" "dlq_consumer_for_payment_processing" {
  function_name    = "${var.lambda_function_name}-dlq"
  role             = aws_iam_role.lambda_execution_role_for_payment_processing_source_mapping.arn
  timeout          = 30
  runtime          = "python3.9"
  architectures    = ["x86_64"]
  handler          = "lambdaPayment.dlq_handler"
  filename         = "${path.module}/lambdaPaymentCode.zip"
  source_code_hash = filebase64sha256("${path.module}/lambdaPaymentCode.zip")
  layers           = [aws_lambda_layer_version.psycopg2.arn]
  depends_on       = [aws_cloudwatch_log_group.log_group_payment_process_dlq_consumer]
  vpc_config {
    subnet_ids         = var.private_subnet_ids
    security_group_ids = [aws_security_group.lambda_sg.id]
  }
  environment {
    variables = {
      "DB_HOST"     = var.db_host
      "DB_NAME"     = var.db_name
      "DB_USERNAME" = var.db_username
      "DB_PORT"     = 5432
    }
  }
}

resource "aws_lambda_event_source_mapping" "lambda_source_mapping_from_queue" {
  event_source_arn        = var.sqs_arn
  function_name           = aws_lambda_function.event_source_mapping_lambda_for_payment_processing.function_name
  batch_size              = 10
  function_response_types = ["ReportBatchItemFailures"]
}

resource "aws_lambda_event_source_mapping" "lambda_source_mapping_from_dlq" {
  event_source_arn = var.dlq_arn
  function_name    = aws_lambda_function.dlq_consumer_for_payment_processing.function_name
  batch_size       = 10
}
