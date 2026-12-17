output "table_name" {
  description = "Name of the table."
  value       = aws_dynamodb_table.this.name
}

output "table_arn" {
  description = "ARN of the table."
  value       = aws_dynamodb_table.this.arn
}

output "gsi_name" {
  description = "Name of the global secondary index used to find the highest stock per branch."
  value       = "gsi1"
}

output "kms_key_arn" {
  description = "ARN of the customer managed key that encrypts the table."
  value       = aws_kms_key.this.arn
}
