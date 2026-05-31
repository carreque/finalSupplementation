locals {
  dlq_name = replace(var.fifo_queue_name, ".fifo", "-dlq.fifo")
}

resource "aws_sqs_queue" "payment_dlq" {
  name                        = local.dlq_name
  fifo_queue                  = true
  content_based_deduplication = true
  deduplication_scope         = "queue"
  message_retention_seconds   = 1209600 # 14 days — max
  policy = templatefile("${path.module}/queue_policy.json", {
    "name"       = local.dlq_name,
    "account_id" = var.aws_account_id,
  })
}

resource "aws_sqs_queue" "payment_queue" {
  name       = var.fifo_queue_name
  fifo_queue = true
  policy = templatefile("${path.module}/queue_policy.json", {
    "name"       = var.fifo_queue_name,
    "account_id" = var.aws_account_id,
  })
  deduplication_scope         = "queue"
  content_based_deduplication = true

  redrive_policy = jsonencode({
    deadLetterTargetArn = aws_sqs_queue.payment_dlq.arn
    maxReceiveCount     = 3
  })
}
