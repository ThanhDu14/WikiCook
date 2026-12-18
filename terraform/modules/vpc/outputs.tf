output "vpc_id" {
  description = "The ID of the VPC"
  value       = aws_vpc.this.id
}

output "vpc_cidr_block" {
  description = "The CIDR block of the VPC"
  value       = aws_vpc.this.cidr_block
}

output "public_subnet_id" {
  description = "The ID of the public subnet"
  value       = aws_subnet.public.id
}

output "app_subnet_ids" {
  description = "IDs of the private app subnets (index 0 = workload AZ)"
  value       = aws_subnet.app[*].id
}

output "data_subnet_ids" {
  description = "IDs of the private data subnets"
  value       = aws_subnet.data[*].id
}

output "nat_public_ip" {
  description = "Elastic IP of the NAT Gateway (outbound address of the app)"
  value       = aws_eip.nat.public_ip
}
