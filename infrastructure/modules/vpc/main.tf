locals {
  cidr_mappings = {
    vpc              = "10.0.0.0/16"
    private_subnet_1 = "10.0.3.0/24"
    private_subnet_2 = "10.0.4.0/24"
    public_subnet_1  = "10.0.1.0/24"
    public_subnet_2  = "10.0.2.0/24"
  }
}


resource "aws_vpc" "main" {
  cidr_block           = local.cidr_mappings.vpc
  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = { Name = "final-supplementation-vpc" }
}

# --- Public subnets ---
resource "aws_subnet" "public_subnet_1a" {
  vpc_id                  = aws_vpc.main.id
  cidr_block              = local.cidr_mappings.public_subnet_1
  availability_zone       = "us-east-1a"
  map_public_ip_on_launch = true

  tags = {
    Name                                          = "public-subnet-a"
    "kubernetes.io/role/elb"                      = "1"
    "kubernetes.io/cluster/${var.eks_cluster_name}" = "shared"
  }
}

resource "aws_subnet" "public_subnet_1b" {
  vpc_id                  = aws_vpc.main.id
  cidr_block              = local.cidr_mappings.public_subnet_2
  availability_zone       = "us-east-1b"
  map_public_ip_on_launch = true

  tags = {
    Name                                          = "public-subnet-b"
    "kubernetes.io/role/elb"                      = "1"
    "kubernetes.io/cluster/${var.eks_cluster_name}" = "shared"
  }
}

# --- Private subnets ---
resource "aws_subnet" "private_subnet_1a" {
  vpc_id            = aws_vpc.main.id
  cidr_block        = local.cidr_mappings.private_subnet_1
  availability_zone = "us-east-1a"

  tags = {
    Name                                          = "private-subnet-a"
    "kubernetes.io/role/internal-elb"             = "1"
    "kubernetes.io/cluster/${var.eks_cluster_name}" = "shared"
  }
}

resource "aws_subnet" "private_subnet_1b" {
  vpc_id            = aws_vpc.main.id
  cidr_block        = local.cidr_mappings.private_subnet_2
  availability_zone = "us-east-1b"

  tags = {
    Name                                          = "private-subnet-b"
    "kubernetes.io/role/internal-elb"             = "1"
    "kubernetes.io/cluster/${var.eks_cluster_name}" = "shared"
  }
}

# --- Internet Gateway ---
resource "aws_internet_gateway" "main" {
  vpc_id = aws_vpc.main.id

  tags = { Name = "final-supplementation-igw" }
}

# --- NAT Gateways (one per AZ for egress resilience) ---
resource "aws_eip" "nat_a" {
  domain = "vpc"
}

resource "aws_eip" "nat_b" {
  domain = "vpc"
}

resource "aws_nat_gateway" "nat_a" {
  allocation_id = aws_eip.nat_a.id
  subnet_id     = aws_subnet.public_subnet_1a.id

  tags = { Name = "final-supplementation-nat-gw-a" }

  depends_on = [aws_internet_gateway.main]
}

resource "aws_nat_gateway" "nat_b" {
  allocation_id = aws_eip.nat_b.id
  subnet_id     = aws_subnet.public_subnet_1b.id

  tags = { Name = "final-supplementation-nat-gw-b" }

  depends_on = [aws_internet_gateway.main]
}

# --- Route tables ---
resource "aws_route_table" "public" {
  vpc_id = aws_vpc.main.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.main.id
  }

  tags = { Name = "public-rt" }
}

# Each private AZ routes through its own NAT Gateway
resource "aws_route_table" "private_a" {
  vpc_id = aws_vpc.main.id

  route {
    cidr_block     = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.nat_a.id
  }

  tags = { Name = "private-rt-a" }
}

resource "aws_route_table" "private_b" {
  vpc_id = aws_vpc.main.id

  route {
    cidr_block     = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.nat_b.id
  }

  tags = { Name = "private-rt-b" }
}

# --- Route table associations ---
resource "aws_route_table_association" "public_a" {
  subnet_id      = aws_subnet.public_subnet_1a.id
  route_table_id = aws_route_table.public.id
}

resource "aws_route_table_association" "public_b" {
  subnet_id      = aws_subnet.public_subnet_1b.id
  route_table_id = aws_route_table.public.id
}

resource "aws_route_table_association" "private_a" {
  subnet_id      = aws_subnet.private_subnet_1a.id
  route_table_id = aws_route_table.private_a.id
}

resource "aws_route_table_association" "private_b" {
  subnet_id      = aws_subnet.private_subnet_1b.id
  route_table_id = aws_route_table.private_b.id
}