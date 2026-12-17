output "invoke_url" {
  description = "Base URL of the stage. Append the paths of the contract, for example /api/v1/franchises."
  value       = aws_api_gateway_stage.this.invoke_url
}

output "rest_api_id" {
  description = "ID of the REST API."
  value       = aws_api_gateway_rest_api.this.id
}

output "api_key_id" {
  description = "ID of the API key."
  value       = aws_api_gateway_api_key.this.id
}

output "api_key_value" {
  description = "Value of the API key. Send it in the x-api-key header."
  value       = aws_api_gateway_api_key.this.value
  sensitive   = true
}

output "vpc_link_id" {
  description = "ID of the VPC Link."
  value       = aws_api_gateway_vpc_link.this.id
}
