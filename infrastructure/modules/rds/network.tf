resource "aws_db_subnet_group" "main" {
  name       = "final-supplementation-db-subnet-group"
  subnet_ids = var.private_subnet_ids

  tags = { Name = "Final Supplementation DB Subnet Group" }
}

resource "aws_security_group" "final_supplementation_db_sg" {
  name = "final-supplementation-rds-sg"
  description = "Security group for final supplementation rds instance"
  vpc_id = var.vpc_id
  ingress {
    description = "PostgreSQL access from within the VPC"
    from_port = 5432
    to_port = 5432
    protocol = "tcp"
    security_groups = [var.node_security_group_id, var.cluster_security_group_id, var.eks_managed_cluster_security_group_id, var.lambda_security_group_id]
  }

  egress {
    from_port = 0
    to_port = 0
    protocol = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name = "Postgres SQL Security Group"
  }
}

