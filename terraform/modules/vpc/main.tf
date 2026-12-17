# modules/vpc/main.tf
# VPC 3 lớp:
#   - public       : NAT Gateway (chỉ AZ đầu tiên)
#   - private app  : ALB internal, ECS task, EFS, interface endpoint
#   - private data : RDS, KHÔNG có route ra ngoài
# Tài nguyên chỉ chạy ở AZ đầu tiên; AZ thứ hai chỉ có subnet vì ALB và RDS subnet group bắt buộc ≥ 2 AZ.

locals {
  name = "${var.project_name}-${var.environment}"
}

resource "aws_vpc" "this" {
  # checkov:skip=CKV2_AWS_11: "VPC flow logging is disabled to reduce AWS cloud costs in demo environment"
  cidr_block           = var.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true

  tags = {
    Name = "${local.name}-vpc"
  }
}

# Khoá SG mặc định của VPC: không rule nào, tránh vô tình gắn vào tài nguyên
resource "aws_default_security_group" "default" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${local.name}-sg-default-deny"
  }
}

resource "aws_internet_gateway" "this" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${local.name}-igw"
  }
}

# ---------- Subnets ----------

resource "aws_subnet" "public" {
  vpc_id            = aws_vpc.this.id
  availability_zone = var.availability_zones[0]
  cidr_block        = var.public_subnet_cidr

  tags = {
    Name = "${local.name}-public-${var.availability_zones[0]}"
    Tier = "public"
  }
}

resource "aws_subnet" "app" {
  count = length(var.availability_zones)

  vpc_id            = aws_vpc.this.id
  availability_zone = var.availability_zones[count.index]
  cidr_block        = var.app_subnet_cidrs[count.index]

  tags = {
    Name = "${local.name}-app-${var.availability_zones[count.index]}"
    Tier = "app"
  }
}

resource "aws_subnet" "data" {
  count = length(var.availability_zones)

  vpc_id            = aws_vpc.this.id
  availability_zone = var.availability_zones[count.index]
  cidr_block        = var.data_subnet_cidrs[count.index]

  tags = {
    Name = "${local.name}-data-${var.availability_zones[count.index]}"
    Tier = "data"
  }
}

# ---------- NAT ----------

resource "aws_eip" "nat" {
  domain = "vpc"

  tags = {
    Name = "${local.name}-nat-eip"
  }
}

resource "aws_nat_gateway" "this" {
  allocation_id = aws_eip.nat.id
  subnet_id     = aws_subnet.public.id

  tags = {
    Name = "${local.name}-nat"
  }

  depends_on = [aws_internet_gateway.this]
}

# ---------- Route tables ----------

resource "aws_route_table" "public" {
  vpc_id = aws_vpc.this.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.this.id
  }

  tags = {
    Name = "${local.name}-rt-public"
  }
}

resource "aws_route_table_association" "public" {
  subnet_id      = aws_subnet.public.id
  route_table_id = aws_route_table.public.id
}

resource "aws_route_table" "app" {
  vpc_id = aws_vpc.this.id

  route {
    cidr_block     = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.this.id
  }

  tags = {
    Name = "${local.name}-rt-app"
  }
}

resource "aws_route_table_association" "app" {
  count = length(aws_subnet.app)

  subnet_id      = aws_subnet.app[count.index].id
  route_table_id = aws_route_table.app.id
}

# Chỉ có route local: lớp data không ra được internet
resource "aws_route_table" "data" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${local.name}-rt-data"
  }
}

resource "aws_route_table_association" "data" {
  count = length(aws_subnet.data)

  subnet_id      = aws_subnet.data[count.index].id
  route_table_id = aws_route_table.data.id
}

# Gateway endpoint S3 (miễn phí): bucket media + layer image ECR không đi qua NAT
resource "aws_vpc_endpoint" "s3" {
  vpc_id            = aws_vpc.this.id
  service_name      = "com.amazonaws.${var.aws_region}.s3"
  vpc_endpoint_type = "Gateway"
  route_table_ids   = [aws_route_table.app.id]

  tags = {
    Name = "${local.name}-vpce-s3"
  }
}
