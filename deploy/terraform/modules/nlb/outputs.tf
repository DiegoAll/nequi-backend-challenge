output "arn" {
  description = "ARN of the NLB (target of the API Gateway VPC Link)."
  value       = aws_lb.this.arn
}

output "dns_name" {
  description = "Internal DNS name of the NLB."
  value       = aws_lb.this.dns_name
}

# The service can only be created once the target group is attached to a listener, so the output waits for it.
output "target_group_arn" {
  description = "ARN of the target group where the ECS service registers its tasks."
  value       = aws_lb_target_group.this.arn

  depends_on = [aws_lb_listener.this]
}
