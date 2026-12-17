output "state_bucket_name" {
  description = "Name of the S3 bucket that stores the Terraform state."
  value       = aws_s3_bucket.state.id
}

output "backend_config" {
  description = "Content for environments/dev/backend.hcl (partial backend configuration)."
  value       = <<-EOT
    bucket = "${aws_s3_bucket.state.id}"
    region = "${var.aws_region}"
    profile = "${coalesce(var.aws_profile, "default")}"
  EOT
}
