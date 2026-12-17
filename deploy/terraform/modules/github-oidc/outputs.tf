output "role_arn" {
  description = "ARN of the role. Store it as the AWS_ROLE_ARN variable of the GitHub repository."
  value       = aws_iam_role.github_actions.arn
}
