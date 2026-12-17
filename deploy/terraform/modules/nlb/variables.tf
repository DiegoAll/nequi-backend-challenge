variable "name" {
  description = "Name prefix. Load balancer and target group names are limited to 32 characters."
  type        = string
}

variable "vpc_id" {
  description = "ID of the VPC."
  type        = string
}

variable "subnet_ids" {
  description = "Private subnets where the NLB nodes are placed."
  type        = list(string)
}

variable "security_group_ids" {
  description = "Security groups attached to the NLB."
  type        = list(string)
}

variable "container_port" {
  description = "Port of the application. The listener and the targets use the same port."
  type        = number
  default     = 8080
}

variable "health_check_path" {
  description = "HTTP path used by the target group health check. It is not routed by API Gateway, so it is not reachable from outside."
  type        = string
  default     = "/actuator/health"
}

variable "deletion_protection" {
  description = "Protect the load balancer from deletion."
  type        = bool
  default     = false
}
