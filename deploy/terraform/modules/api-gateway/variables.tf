variable "name" {
  description = "Name of the REST API. Also used as prefix of the related resources."
  type        = string
}

variable "description" {
  description = "Description of the REST API."
  type        = string
  default     = "Franchises API. Private backend reached through a VPC Link."
}

variable "stage_name" {
  description = "Name of the stage. It is the first segment of the invoke URL."
  type        = string
  default     = "dev"
}

variable "openapi_file" {
  description = "Path to the OpenAPI 3 contract (YAML). The integration with the backend is added by this module."
  type        = string
}

variable "nlb_arn" {
  description = "ARN of the internal NLB targeted by the VPC Link."
  type        = string
}

variable "nlb_dns_name" {
  description = "DNS name of the internal NLB. It is the host of every integration URI."
  type        = string
}

variable "container_port" {
  description = "Port of the NLB listener (same as the application port)."
  type        = number
  default     = 8080
}

variable "integration_timeout_ms" {
  description = "Integration timeout in milliseconds (API Gateway maximum is 29000 by default)."
  type        = number
  default     = 29000
}

variable "throttle_rate_limit" {
  description = "Steady-state requests per second allowed on the stage, shared by all clients."
  type        = number
  default     = 20
}

variable "throttle_burst_limit" {
  description = "Burst of requests allowed on the stage."
  type        = number
  default     = 40
}

variable "usage_plan_rate_limit" {
  description = "Steady-state requests per second allowed per API key."
  type        = number
  default     = 10
}

variable "usage_plan_burst_limit" {
  description = "Burst of requests allowed per API key."
  type        = number
  default     = 20
}

variable "usage_plan_quota_limit" {
  description = "Requests allowed per month for each API key."
  type        = number
  default     = 10000
}

variable "allowed_source_cidrs" {
  description = "When not empty, only these source CIDRs can invoke the API (resource policy). Empty means any source with a valid API key."
  type        = list(string)
  default     = []
}

variable "log_retention_days" {
  description = "Retention of the access and execution log groups, in days."
  type        = number
  default     = 14
}

variable "manage_account_cloudwatch_role" {
  description = <<-EOT
    Configure the account-level CloudWatch Logs role of API Gateway (one per account and region).
    Set it to false if another stack of the account already manages it.
  EOT
  type        = bool
  default     = true
}
