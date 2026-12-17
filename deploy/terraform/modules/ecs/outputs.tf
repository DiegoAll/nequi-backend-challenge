output "cluster_name" {
  description = "Name of the ECS cluster."
  value       = aws_ecs_cluster.this.name
}

output "service_name" {
  description = "Name of the ECS service."
  value       = aws_ecs_service.this.name
}

output "task_role_arn" {
  description = "ARN of the role assumed by the application."
  value       = aws_iam_role.task.arn
}

output "log_group_name" {
  description = "Name of the application log group."
  value       = aws_cloudwatch_log_group.this.name
}

output "service_arn" {
  description = "ARN of the ECS service."
  value       = aws_ecs_service.this.id
}

output "execution_role_arn" {
  description = "ARN of the role ECS uses to start the task."
  value       = aws_iam_role.execution.arn
}

output "task_definition_family" {
  description = "Family of the task definition. The pipeline registers new revisions of it."
  value       = aws_ecs_task_definition.this.family
}
