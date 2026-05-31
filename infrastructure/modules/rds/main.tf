




resource "aws_db_instance" "postgres_database_final_supplementation" {
  identifier = "final-supplementation"
  engine = "postgres"
  engine_version = "17.6"

  #Instance configuratio
  instance_class = "db.t3.micro"
  allocated_storage = 100
  max_allocated_storage = 1000
  storage_type = "gp3"
  storage_encrypted = true

  #Database configuration
  db_name = "final_supplementation"
  username = "masterUsername"
  manage_master_user_password = true
  port = 5432

  #Network configuration
  db_subnet_group_name = aws_db_subnet_group.main.name
  vpc_security_group_ids = [ aws_security_group.final_supplementation_db_sg.id ]
  publicly_accessible = false
  network_type = "IPV4"

  #Backup configuration
  backup_retention_period = 7
  backup_window          = "03:00-04:00"
  maintenance_window     = "mon:04:00-mon:05:00"

  #High availability
  multi_az = true

  #Additional settings
  iam_database_authentication_enabled = true
  skip_final_snapshot = true
  deletion_protection = false

  #Performance Insights
  #enabled_cloudwatch_logs_exports = ["error", "general", "slowquery"] Not allowed for this engine version
  
}
