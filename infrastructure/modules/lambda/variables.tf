variable "aws_account_id" {
  type = string
  description = "aws account id where the resources are going to be deployed"
}

variable "sqs_arn" {
  type = string
  description = "SQS Arn of the queue that is going to use lambda as consumers"
}

variable "lambda_function_name" {
  type = string
  description = "Lambda function Name"
}

variable "db_host" {
  type        = string
  description = "RDS hostname (without port) — connection target for the Lambda"
}

variable "db_name" {
  type        = string
  description = "Database name the Lambda connects to"
}

variable "db_username" {
  type        = string
  description = "Database user the Lambda authenticates as via IAM auth"
}

variable "db_resource_id" {
  type        = string
  description = "RDS resource ID used to scope the rds-db:connect IAM policy"
}

variable "vpc_id" {
  type        = string
  description = "VPC ID where the Lambda function will be deployed"
}

variable "private_subnet_ids" {
  type        = list(string)
  description = "Private subnet IDs for the Lambda VPC config"
}

variable "dlq_arn" {
  type        = string
  description = "ARN of the payment DLQ — feeds the dlq_handler that marks orders FAILED after retries are exhausted"
}

variable "sim_failure_rate" {
  type        = number
  default     = 0.05
  description = "Probability [0.0, 1.0] that the simulated payment gateway declines an order"
}