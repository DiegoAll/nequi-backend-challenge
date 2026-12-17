# Single-table design (see docs/DECISIONS.md, ADR-003).
#
#   Franchise: pk = FRANCHISE#<id>   sk = META
#   Branch   : pk = FRANCHISE#<id>   sk = BRANCH#<branchId>
#   Product  : pk = FRANCHISE#<id>   sk = PRODUCT#<branchId>#<productId>
#              gsi1pk = BRANCH#<franchiseId>#<branchId>   gsi1sk = stock (number)
#
# gsi1 is a sparse index: only products carry gsi1pk/gsi1sk. Querying it in descending order with Limit 1
# returns the product with the highest stock of a branch.

locals {
  provisioned = var.billing_mode == "PROVISIONED"
}

resource "aws_kms_key" "this" {
  description             = "Customer managed key for the DynamoDB table ${var.name}"
  enable_key_rotation     = true
  deletion_window_in_days = var.kms_deletion_window_days
}

resource "aws_kms_alias" "this" {
  name          = "alias/${var.name}-dynamodb"
  target_key_id = aws_kms_key.this.key_id
}

resource "aws_dynamodb_table" "this" {
  name           = var.name
  billing_mode   = var.billing_mode
  read_capacity  = local.provisioned ? var.read_capacity : null
  write_capacity = local.provisioned ? var.write_capacity : null

  hash_key  = "pk"
  range_key = "sk"

  attribute {
    name = "pk"
    type = "S"
  }

  attribute {
    name = "sk"
    type = "S"
  }

  attribute {
    name = "gsi1pk"
    type = "S"
  }

  attribute {
    name = "gsi1sk"
    type = "N"
  }

  global_secondary_index {
    name            = "gsi1"
    hash_key        = "gsi1pk"
    range_key       = "gsi1sk"
    projection_type = "ALL"
    read_capacity   = local.provisioned ? var.read_capacity : null
    write_capacity  = local.provisioned ? var.write_capacity : null
  }

  point_in_time_recovery {
    enabled = var.point_in_time_recovery
  }

  server_side_encryption {
    enabled     = true
    kms_key_arn = aws_kms_key.this.arn
  }

  deletion_protection_enabled = var.deletion_protection
}

# Data plane guardrail: even a principal with DynamoDB permissions cannot read or write items from outside the VPC.
data "aws_iam_policy_document" "table" {
  count = length(var.allowed_vpc_endpoint_ids) > 0 ? 1 : 0

  statement {
    sid    = "DenyDataPlaneOutsideVpcEndpoint"
    effect = "Deny"
    actions = [
      "dynamodb:GetItem",
      "dynamodb:PutItem",
      "dynamodb:UpdateItem",
      "dynamodb:DeleteItem",
      "dynamodb:Query",
      "dynamodb:Scan",
      "dynamodb:BatchGetItem",
      "dynamodb:BatchWriteItem",
      "dynamodb:ConditionCheckItem",
    ]
    resources = [aws_dynamodb_table.this.arn, "${aws_dynamodb_table.this.arn}/index/*"]

    principals {
      type        = "*"
      identifiers = ["*"]
    }

    condition {
      test     = "StringNotEquals"
      variable = "aws:sourceVpce"
      values   = var.allowed_vpc_endpoint_ids
    }
  }
}

resource "aws_dynamodb_resource_policy" "table" {
  count = length(var.allowed_vpc_endpoint_ids) > 0 ? 1 : 0

  resource_arn = aws_dynamodb_table.this.arn
  policy       = data.aws_iam_policy_document.table[0].json
}
