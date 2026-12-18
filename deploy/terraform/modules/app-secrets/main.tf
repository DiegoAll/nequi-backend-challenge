# Secrets of the application in Parameter Store (SecureString), encrypted with their own customer managed key.
#
# Terraform owns the parameters (name, type, key, tags) but never their values: each one is created with a
# placeholder and its real value is set once from the CLI (docs/COMMANDS.md). With ignore_changes on value,
# the secret never lives in the code or in the Terraform state.
#
# The application refuses to start while a placeholder is in place (the signing key is too short and the
# client secrets have no encoder prefix), so a forgotten step fails closed.

locals {
  placeholder = "CHANGE_ME"
}

resource "aws_kms_key" "this" {
  description             = "Customer managed key for the application secrets of ${var.name}"
  enable_key_rotation     = true
  deletion_window_in_days = var.kms_deletion_window_days
}

resource "aws_kms_alias" "this" {
  name          = "alias/${var.name}-secrets"
  target_key_id = aws_kms_key.this.key_id
}

resource "aws_ssm_parameter" "this" {
  for_each = var.parameters

  name        = "/${var.name}/${each.value.name}"
  description = each.value.description
  type        = "SecureString"
  # The alias, not the ARN: the values are set from the CLI with --key-id alias/..., and AWS stores the key as it
  # was given. With the ARN here, Terraform would see a difference and rewrite the parameter with the placeholder.
  key_id = aws_kms_alias.this.name
  value  = local.placeholder

  lifecycle {
    ignore_changes = [value]
  }
}
