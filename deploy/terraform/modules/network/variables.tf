variable "name" {
  description = "Name prefix for every resource of the module."
  type        = string
}

variable "aws_region" {
  description = "AWS region. Used to build the VPC endpoint service names."
  type        = string
}

variable "vpc_cidr" {
  description = "CIDR block of the VPC."
  type        = string
  default     = "10.20.0.0/16"
}

variable "azs" {
  description = "Availability zones to use. One subnet per tier is created in each one."
  type        = list(string)
}

variable "lb_subnet_cidrs" {
  description = "CIDR blocks of the load balancer tier subnets (one per availability zone)."
  type        = list(string)
  default     = ["10.20.0.0/24", "10.20.1.0/24"]
}

variable "app_subnet_cidrs" {
  description = "CIDR blocks of the application tier subnets (one per availability zone)."
  type        = list(string)
  default     = ["10.20.10.0/24", "10.20.11.0/24"]

  validation {
    condition     = length(var.app_subnet_cidrs) == length(var.azs) && length(var.lb_subnet_cidrs) == length(var.azs)
    error_message = "lb_subnet_cidrs and app_subnet_cidrs must have exactly one CIDR per availability zone."
  }
}

variable "container_port" {
  description = "Port the application listens on. It is the only application port opened between tiers."
  type        = number
  default     = 8080
}

variable "dynamodb_table_name" {
  description = "Name of the DynamoDB table. Used to scope the DynamoDB gateway endpoint policy."
  type        = string
}

variable "lb_nacl_ingress_cidr" {
  description = <<-EOT
    Source CIDR allowed by the load balancer NACL on the application port.
    Traffic coming through PrivateLink (API Gateway VPC Link) does not originate from this VPC CIDR, so the
    default is open at NACL level. Access control for that path is done by the VPC Link and the endpoint service.
  EOT
  type        = string
  default     = "0.0.0.0/0"
}

variable "interface_endpoint_services" {
  description = "Interface VPC endpoints to create. They let the tasks reach AWS APIs without NAT gateway or internet gateway."
  type        = list(string)
  default     = ["ecr.api", "ecr.dkr", "logs", "ssm"]
}

variable "single_az_interface_endpoints" {
  description = "Create the interface endpoints in a single availability zone. Halves the hourly cost, with less endpoint redundancy."
  type        = bool
  default     = true
}

variable "restrict_s3_endpoint_to_ecr_layers" {
  description = "Limit the S3 gateway endpoint to the AWS-owned bucket that stores the ECR image layers."
  type        = bool
  default     = true
}

variable "flow_logs_enabled" {
  description = "Send VPC flow logs to CloudWatch Logs."
  type        = bool
  default     = true
}

variable "flow_logs_traffic_type" {
  description = "Traffic captured by the flow logs: ACCEPT, REJECT or ALL."
  type        = string
  default     = "ALL"

  validation {
    condition     = contains(["ACCEPT", "REJECT", "ALL"], var.flow_logs_traffic_type)
    error_message = "flow_logs_traffic_type must be ACCEPT, REJECT or ALL."
  }
}

variable "flow_logs_retention_days" {
  description = "Retention of the flow logs log group, in days."
  type        = number
  default     = 14
}
