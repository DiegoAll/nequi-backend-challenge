output "vpc_id" {
  description = "ID of the VPC."
  value       = aws_vpc.this.id
}

output "vpc_cidr" {
  description = "CIDR block of the VPC."
  value       = aws_vpc.this.cidr_block
}

output "lb_subnet_ids" {
  description = "IDs of the load balancer tier subnets."
  value       = aws_subnet.lb[*].id
}

output "app_subnet_ids" {
  description = "IDs of the application tier subnets."
  value       = aws_subnet.app[*].id
}

output "nlb_security_group_id" {
  description = "ID of the security group of the NLB."
  value       = aws_security_group.nlb.id
}

output "tasks_security_group_id" {
  description = "ID of the security group of the Fargate tasks."
  value       = aws_security_group.tasks.id
}

output "dynamodb_endpoint_id" {
  description = "ID of the DynamoDB gateway endpoint (used in the table resource policy)."
  value       = aws_vpc_endpoint.dynamodb.id
}

output "s3_endpoint_id" {
  description = "ID of the S3 gateway endpoint."
  value       = aws_vpc_endpoint.s3.id
}

output "interface_endpoint_ids" {
  description = "IDs of the interface endpoints by service."
  value       = { for service, endpoint in aws_vpc_endpoint.interface : service => endpoint.id }
}
