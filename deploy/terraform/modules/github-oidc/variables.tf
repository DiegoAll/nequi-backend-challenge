variable "name" {
  description = "Prefix of the role name."
  type        = string
}

variable "github_repository" {
  description = "Repository allowed to assume the role, as owner/name."
  type        = string
}

variable "github_environment" {
  description = "GitHub environment of the deploy job. A job with an environment presents environment:<name> as its subject."
  type        = string
  default     = "dev"
}

variable "create_oidc_provider" {
  description = "Create the GitHub OIDC provider. There is one per account: set to false if another stack already created it."
  type        = bool
  default     = true
}

variable "ecr_repository_arn" {
  description = "ECR repository the pipeline pushes to."
  type        = string
}

variable "ecs_service_arn" {
  description = "ECS service the pipeline updates."
  type        = string
}

variable "pass_role_arns" {
  description = "Roles the pipeline can hand to ECS when it registers a task definition (execution and task roles)."
  type        = list(string)
}

variable "subject_prefix" {
  description = <<-EOT
    Prefix of the OIDC subject claim, as GitHub reports it in sub_claim_prefix
    (gh api repos/<owner>/<repo>/actions/oidc/customization/sub). Required for repositories that use the
    immutable format (repo:<owner>@<owner_id>/<repo>@<repo_id>). Null uses the classic repo:<owner>/<repo>.
  EOT
  type        = string
  default     = null
}
