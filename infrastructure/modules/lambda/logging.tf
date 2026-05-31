resource "aws_cloudwatch_log_group" "log_group_payment_process_source_mapping" {
  name              = "/aws/lambda/${var.lambda_function_name}"
  retention_in_days = 14
}

resource "aws_cloudwatch_log_group" "log_group_payment_process_dlq_consumer" {
  name              = "/aws/lambda/${var.lambda_function_name}-dlq"
  retention_in_days = 14
}
