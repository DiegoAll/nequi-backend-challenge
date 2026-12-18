output "parameter_arns" {
  description = "ARN of each parameter, keyed by the environment variable of the container."
  value       = { for key, parameter in aws_ssm_parameter.this : key => parameter.arn }
}

output "parameter_names" {
  description = "Name of each parameter, keyed by the environment variable of the container."
  value       = { for key, parameter in aws_ssm_parameter.this : key => parameter.name }
}

output "kms_key_arn" {
  description = "ARN of the KMS key that encrypts the parameters."
  value       = aws_kms_key.this.arn
}

output "kms_key_alias" {
  description = "Alias of the KMS key. Pass it as --key-id when setting the values from the CLI."
  value       = aws_kms_alias.this.name
}
