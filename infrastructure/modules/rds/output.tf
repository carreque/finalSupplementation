output "db_endpoint" {
  value       = aws_db_instance.postgres_database_final_supplementation.endpoint
  description = "RDS endpoint (host:port) — full form for callers that need both"
}

output "db_host" {
  value       = aws_db_instance.postgres_database_final_supplementation.address
  description = "RDS hostname (without port) — use as DB_HOST"
}

output "db_name" {
  value       = aws_db_instance.postgres_database_final_supplementation.db_name
  description = "Initial database name"
}

output "db_username" {
  value       = aws_db_instance.postgres_database_final_supplementation.username
  description = "Master username (used for IAM auth token generation)"
}

output "db_resource_id" {
  value       = aws_db_instance.postgres_database_final_supplementation.resource_id
  description = "RDS resource ID — used to scope the rds-db:connect IAM policy"
}
