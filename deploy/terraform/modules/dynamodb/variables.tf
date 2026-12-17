variable "name" {
  description = "Name of the table. Also used for the KMS key alias."
  type        = string
}

variable "billing_mode" {
  description = "PAY_PER_REQUEST (no capacity planning) or PROVISIONED (small fixed capacity that fits the always-free tier)."
  type        = string
  default     = "PAY_PER_REQUEST"

  validation {
    condition     = contains(["PAY_PER_REQUEST", "PROVISIONED"], var.billing_mode)
    error_message = "billing_mode must be PAY_PER_REQUEST or PROVISIONED."
  }
}

variable "read_capacity" {
  description = "Read capacity units for the table and the index. Only used with PROVISIONED."
  type        = number
  default     = 5
}

variable "write_capacity" {
  description = "Write capacity units for the table and the index. Only used with PROVISIONED."
  type        = number
  default     = 5
}

variable "point_in_time_recovery" {
  description = "Enable point-in-time recovery."
  type        = bool
  default     = true
}

variable "deletion_protection" {
  description = "Protect the table from deletion. Keep false while the stack is destroyed after each review."
  type        = bool
  default     = false
}

variable "kms_deletion_window_days" {
  description = "Waiting period before the KMS key is deleted after the stack is destroyed (7 to 30)."
  type        = number
  default     = 7
}

variable "allowed_vpc_endpoint_ids" {
  description = <<-EOT
    When not empty, a resource policy denies every data plane action on the table (and its indexes) unless the
    request arrives through one of these VPC endpoints. Control plane actions (Terraform, console metadata) are not affected.
  EOT
  type        = list(string)
  default     = []
}
