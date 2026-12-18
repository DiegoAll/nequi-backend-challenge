variable "name" {
  description = "Name prefix of the cluster, service, task definition and roles."
  type        = string
}

variable "aws_region" {
  description = "AWS region. Used by the log driver and the KMS condition."
  type        = string
}

variable "subnet_ids" {
  description = "Private subnets where the tasks run."
  type        = list(string)
}

variable "security_group_ids" {
  description = "Security groups attached to the tasks."
  type        = list(string)
}

variable "target_group_arn" {
  description = "Target group of the NLB where the tasks are registered."
  type        = string
}

variable "ecr_repository_url" {
  description = "URL of the ECR repository (without tag)."
  type        = string
}

variable "ecr_repository_arn" {
  description = "ARN of the ECR repository. The execution role can pull only from it."
  type        = string
}

variable "image_tag" {
  description = "Tag of the image to run. Use an immutable tag (version or commit SHA), never latest."
  type        = string
}

variable "container_name" {
  description = "Name of the application container."
  type        = string
  default     = "api"
}

variable "container_port" {
  description = "Port the application listens on."
  type        = number
  default     = 8080
}

variable "container_user" {
  description = "Numeric user the container runs as. It must match the USER of the Dockerfile (nonroot of the DHI base image)."
  type        = string
  default     = "65532"
}

variable "cpu" {
  description = "Task CPU units (256 = 0.25 vCPU, 512 = 0.5 vCPU)."
  type        = number
  default     = 512
}

variable "memory" {
  description = "Task memory in MiB. A JVM with Spring Boot needs more than 512 MiB to run comfortably."
  type        = number
  default     = 1024
}

variable "cpu_architecture" {
  description = "X86_64 or ARM64. ARM64 is cheaper but the image must be built for it."
  type        = string
  default     = "X86_64"

  validation {
    condition     = contains(["X86_64", "ARM64"], var.cpu_architecture)
    error_message = "cpu_architecture must be X86_64 or ARM64."
  }
}

variable "desired_count" {
  description = "Number of running tasks. Use 2 or more for high availability across availability zones."
  type        = number
  default     = 1
}

variable "health_check_grace_period_seconds" {
  description = "Time ECS ignores failing load balancer health checks after a task starts (JVM startup)."
  type        = number
  default     = 120
}

variable "environment" {
  description = "Extra environment variables for the container. No secrets here: they are visible in the task definition."
  type        = map(string)
  default     = {}
}

variable "secrets" {
  description = "Secrets for the container: environment variable name to the ARN of its Parameter Store parameter."
  type        = map(string)
  default     = {}
}

variable "secrets_kms_key_arn" {
  description = "ARN of the KMS key that encrypts the secrets. Required when secrets is not empty."
  type        = string
  default     = null

  validation {
    condition     = length(var.secrets) == 0 || var.secrets_kms_key_arn != null
    error_message = "secrets_kms_key_arn is required when secrets is not empty."
  }
}

variable "dynamodb_table_name" {
  description = "Name of the DynamoDB table, passed to the application as an environment variable."
  type        = string
}

variable "dynamodb_table_arn" {
  description = "ARN of the DynamoDB table. The task role is limited to it and its indexes."
  type        = string
}

variable "dynamodb_kms_key_arn" {
  description = "ARN of the KMS key that encrypts the table. The task role may use it only through DynamoDB."
  type        = string
}

variable "log_retention_days" {
  description = "Retention of the application log group, in days."
  type        = number
  default     = 14
}

variable "container_insights" {
  description = "Enable CloudWatch Container Insights (extra cost)."
  type        = bool
  default     = false
}
