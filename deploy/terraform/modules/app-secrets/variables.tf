variable "name" {
  description = "Name prefix of the parameters (/<name>/...) and of the KMS key alias."
  type        = string
}

variable "parameters" {
  description = <<-EOT
    Parameters to create, keyed by the environment variable that receives the value in the container.
    name is the path after /<name>/ and description explains how the value is generated.
  EOT
  type = map(object({
    name        = string
    description = string
  }))
}

variable "kms_deletion_window_days" {
  description = "Waiting period before the KMS key is deleted after a destroy."
  type        = number
  default     = 7
}
