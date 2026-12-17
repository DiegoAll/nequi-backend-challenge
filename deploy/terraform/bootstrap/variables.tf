variable "project" {
  description = "Project name. Used as prefix for the resource names."
  type        = string
  default     = "nequi-franchises"
}

variable "aws_profile" {
  description = "Named AWS CLI profile used by the provider (null = default credential chain)."
  type        = string
  default     = null
}

variable "aws_region" {
  description = "AWS region where the state bucket is created."
  type        = string
  default     = "us-east-1"
}

variable "budget_email" {
  description = "Email address that receives the cost budget alerts."
  type        = string
}

variable "monthly_budget_usd" {
  description = "Monthly cost budget in USD. Alerts at 80% of actual cost and at 100% of forecasted cost."
  type        = number
  default     = 25
}

variable "noncurrent_version_expiration_days" {
  description = "Days to keep old versions of the state files before they expire."
  type        = number
  default     = 90
}
