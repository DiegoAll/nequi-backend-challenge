variable "project" {
  description = "Project name. Keep it short: load balancer and target group names are limited to 32 characters."
  type        = string
  default     = "nequi-franchises"
}

variable "environment" {
  description = "Environment name. It is also the name of the API Gateway stage."
  type        = string
  default     = "dev"
}

variable "aws_profile" {
  description = "Named AWS CLI profile used by the provider (null = default credential chain)."
  type        = string
  default     = null
}

variable "aws_region" {
  description = "AWS region of the deployment."
  type        = string
  default     = "us-east-1"
}

variable "vpc_cidr" {
  description = "CIDR block of the VPC."
  type        = string
  default     = "10.20.0.0/16"
}

variable "lb_subnet_cidrs" {
  description = "CIDR blocks of the load balancer tier subnets, one per availability zone."
  type        = list(string)
  default     = ["10.20.0.0/24", "10.20.1.0/24"]
}

variable "app_subnet_cidrs" {
  description = "CIDR blocks of the application tier subnets, one per availability zone."
  type        = list(string)
  default     = ["10.20.10.0/24", "10.20.11.0/24"]
}

variable "container_port" {
  description = "Port the application listens on."
  type        = number
  default     = 8080
}

variable "image_tag" {
  description = "Tag of the image to deploy. It must already exist in the ECR repository (see deploy/README.md)."
  type        = string
}

variable "desired_count" {
  description = "Number of running tasks. Use 2 for high availability."
  type        = number
  default     = 1
}

variable "task_cpu" {
  description = "Task CPU units (512 = 0.5 vCPU)."
  type        = number
  default     = 512
}

variable "task_memory" {
  description = "Task memory in MiB."
  type        = number
  default     = 1024
}

variable "health_check_path" {
  description = "Health check path of the application, used by the NLB target group."
  type        = string
  default     = "/actuator/health"
}

variable "single_az_interface_endpoints" {
  description = "Create the interface endpoints in one availability zone only (lower cost, less redundancy)."
  type        = bool
  default     = true
}

variable "restrict_dynamodb_to_vpc_endpoint" {
  description = "Deny data plane access to the table from outside the VPC endpoint."
  type        = bool
  default     = true
}

variable "api_allowed_source_cidrs" {
  description = "Restrict the API invocation to these source CIDRs. Empty means any source with a valid API key."
  type        = list(string)
  default     = []
}

variable "manage_apigw_account_cloudwatch_role" {
  description = "Let this stack manage the account level CloudWatch role of API Gateway. Set false if another stack already does."
  type        = bool
  default     = true
}

variable "log_retention_days" {
  description = "Retention in days of the application, API Gateway and flow log groups."
  type        = number
  default     = 14
}

variable "github_repository" {
  description = "GitHub repository (owner/name) whose pipeline can publish and deploy."
  type        = string
  default     = "DiegoAll/nequi-backend-challenge"
}

variable "github_oidc_subject_prefix" {
  description = "sub_claim_prefix of the repository in GitHub, for the immutable OIDC subject format. Null uses the classic format."
  type        = string
  default     = null
}

variable "create_github_oidc_provider" {
  description = "Create the GitHub OIDC provider (one per account). Set to false if it already exists."
  type        = bool
  default     = true
}
