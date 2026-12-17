variable "name" {
  description = "Name of the repository."
  type        = string
}

variable "max_image_count" {
  description = "Number of images kept in the repository. Older images expire."
  type        = number
  default     = 10
}

variable "scan_on_push" {
  description = "Scan every pushed image for known vulnerabilities."
  type        = bool
  default     = true
}

variable "force_delete" {
  description = "Delete the repository even if it still contains images. Convenient while the stack is destroyed after each review."
  type        = bool
  default     = true
}
