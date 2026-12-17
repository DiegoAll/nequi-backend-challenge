output "invoke_url" {
  description = "Base URL of the API. Append the paths of the contract, for example /api/v1/franchises."
  value       = module.api_gateway.invoke_url
}

output "api_key_value" {
  description = "API key to send in the x-api-key header. Read it with: terraform output -raw api_key_value"
  value       = module.api_gateway.api_key_value
  sensitive   = true
}

output "ecr_repository_url" {
  description = "Repository where the application image must be pushed."
  value       = module.ecr.repository_url
}

output "dynamodb_table_name" {
  description = "Name of the DynamoDB table."
  value       = module.dynamodb.table_name
}

output "ecs_cluster_name" {
  description = "Name of the ECS cluster."
  value       = module.ecs.cluster_name
}

output "ecs_service_name" {
  description = "Name of the ECS service."
  value       = module.ecs.service_name
}

output "application_log_group" {
  description = "CloudWatch log group of the application."
  value       = module.ecs.log_group_name
}

output "github_actions_role_arn" {
  description = "Role of the pipeline. Store it as the AWS_ROLE_ARN variable of the GitHub repository."
  value       = module.github_oidc.role_arn
}
