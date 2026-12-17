# Network layer: an isolated VPC with NO internet gateway and NO NAT gateway.
#
#   lb tier  : internal NLB (reached only through the API Gateway VPC Link)
#   app tier : Fargate tasks and interface endpoint network interfaces
#
# Controls, from the outside in:
#   1. No route to the internet at all (no IGW, no NAT, no public IPs).
#   2. Network ACLs: stateless rules per tier.
#   3. Security groups: stateful rules chained by security group reference (nlb -> tasks -> endpoints).
#   4. VPC endpoints with endpoint policies: AWS APIs are reached over the AWS network only.
#   5. VPC flow logs for visibility.

data "aws_caller_identity" "current" {}

locals {
  account_id          = data.aws_caller_identity.current.account_id
  dynamodb_table_arn  = "arn:aws:dynamodb:${var.aws_region}:${local.account_id}:table/${var.dynamodb_table_name}"
  endpoint_subnet_ids = slice(aws_subnet.app[*].id, 0, var.single_az_interface_endpoints ? 1 : length(aws_subnet.app))
}

# ------------------------------------------------------------------------------
# VPC and subnets
# ------------------------------------------------------------------------------

resource "aws_vpc" "this" {
  cidr_block           = var.vpc_cidr
  enable_dns_support   = true
  enable_dns_hostnames = true # required by the private DNS of the interface endpoints

  tags = {
    Name = "${var.name}-vpc"
  }
}

# The default security group is emptied on purpose: nothing may rely on it.
resource "aws_default_security_group" "this" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${var.name}-default-locked"
  }
}

resource "aws_subnet" "lb" {
  count = length(var.azs)

  vpc_id                  = aws_vpc.this.id
  cidr_block              = var.lb_subnet_cidrs[count.index]
  availability_zone       = var.azs[count.index]
  map_public_ip_on_launch = false

  tags = {
    Name = "${var.name}-lb-${var.azs[count.index]}"
    Tier = "lb"
  }
}

resource "aws_subnet" "app" {
  count = length(var.azs)

  vpc_id                  = aws_vpc.this.id
  cidr_block              = var.app_subnet_cidrs[count.index]
  availability_zone       = var.azs[count.index]
  map_public_ip_on_launch = false

  tags = {
    Name = "${var.name}-app-${var.azs[count.index]}"
    Tier = "app"
  }
}

# Route tables have only the implicit local route (plus the gateway endpoints for the app tier).
resource "aws_route_table" "lb" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${var.name}-lb"
  }
}

resource "aws_route_table" "app" {
  vpc_id = aws_vpc.this.id

  tags = {
    Name = "${var.name}-app"
  }
}

resource "aws_route_table_association" "lb" {
  count = length(var.azs)

  subnet_id      = aws_subnet.lb[count.index].id
  route_table_id = aws_route_table.lb.id
}

resource "aws_route_table_association" "app" {
  count = length(var.azs)

  subnet_id      = aws_subnet.app[count.index].id
  route_table_id = aws_route_table.app.id
}

# ------------------------------------------------------------------------------
# VPC endpoints
# ------------------------------------------------------------------------------

# Gateway endpoints (free). ECR stores the image layers in S3, so Fargate needs S3 to pull the image.
data "aws_iam_policy_document" "s3_endpoint" {
  statement {
    sid       = "AllowEcrImageLayersOnly"
    effect    = "Allow"
    actions   = ["s3:GetObject"]
    resources = ["arn:aws:s3:::prod-${var.aws_region}-starport-layer-bucket/*"]

    principals {
      type        = "*"
      identifiers = ["*"]
    }
  }
}

resource "aws_vpc_endpoint" "s3" {
  vpc_id            = aws_vpc.this.id
  service_name      = "com.amazonaws.${var.aws_region}.s3"
  vpc_endpoint_type = "Gateway"
  route_table_ids   = [aws_route_table.app.id]
  policy            = var.restrict_s3_endpoint_to_ecr_layers ? data.aws_iam_policy_document.s3_endpoint.json : null

  tags = {
    Name = "${var.name}-s3"
  }
}

# Keep this action list aligned with the task role policy of the ecs module.
data "aws_iam_policy_document" "dynamodb_endpoint" {
  statement {
    sid    = "AllowTableDataPlane"
    effect = "Allow"
    actions = [
      "dynamodb:GetItem",
      "dynamodb:PutItem",
      "dynamodb:UpdateItem",
      "dynamodb:DeleteItem",
      "dynamodb:Query",
      "dynamodb:ConditionCheckItem",
    ]
    resources = [local.dynamodb_table_arn, "${local.dynamodb_table_arn}/index/*"]

    principals {
      type        = "*"
      identifiers = ["*"]
    }
  }
}

resource "aws_vpc_endpoint" "dynamodb" {
  vpc_id            = aws_vpc.this.id
  service_name      = "com.amazonaws.${var.aws_region}.dynamodb"
  vpc_endpoint_type = "Gateway"
  route_table_ids   = [aws_route_table.app.id]
  policy            = data.aws_iam_policy_document.dynamodb_endpoint.json

  tags = {
    Name = "${var.name}-dynamodb"
  }
}

# Interface endpoints (hourly cost per endpoint and availability zone).
resource "aws_vpc_endpoint" "interface" {
  for_each = toset(var.interface_endpoint_services)

  vpc_id              = aws_vpc.this.id
  service_name        = "com.amazonaws.${var.aws_region}.${each.value}"
  vpc_endpoint_type   = "Interface"
  subnet_ids          = local.endpoint_subnet_ids
  security_group_ids  = [aws_security_group.endpoints.id]
  private_dns_enabled = true

  tags = {
    Name = "${var.name}-${replace(each.value, ".", "-")}"
  }
}

# ------------------------------------------------------------------------------
# Security groups (stateful). Rules are separate resources to avoid circular references.
# ------------------------------------------------------------------------------

resource "aws_security_group" "nlb" {
  name        = "${var.name}-nlb"
  description = "Internal NLB. Only forwards to the task security group."
  vpc_id      = aws_vpc.this.id

  tags = {
    Name = "${var.name}-nlb"
  }
}

resource "aws_security_group" "tasks" {
  name        = "${var.name}-tasks"
  description = "Fargate tasks. Inbound only from the NLB, outbound only to AWS endpoints."
  vpc_id      = aws_vpc.this.id

  tags = {
    Name = "${var.name}-tasks"
  }
}

resource "aws_security_group" "endpoints" {
  name        = "${var.name}-endpoints"
  description = "Interface VPC endpoints. Inbound HTTPS only from the task security group."
  vpc_id      = aws_vpc.this.id

  tags = {
    Name = "${var.name}-endpoints"
  }
}

# NLB: no inbound rules on purpose. The NLB is configured to not evaluate inbound rules for PrivateLink traffic,
# because the API Gateway VPC Link reaches it through an endpoint service, not from inside this VPC.
resource "aws_vpc_security_group_egress_rule" "nlb_to_tasks" {
  security_group_id            = aws_security_group.nlb.id
  referenced_security_group_id = aws_security_group.tasks.id
  ip_protocol                  = "tcp"
  from_port                    = var.container_port
  to_port                      = var.container_port
  description                  = "NLB to tasks (traffic and health checks)"
}

resource "aws_vpc_security_group_ingress_rule" "tasks_from_nlb" {
  security_group_id            = aws_security_group.tasks.id
  referenced_security_group_id = aws_security_group.nlb.id
  ip_protocol                  = "tcp"
  from_port                    = var.container_port
  to_port                      = var.container_port
  description                  = "Application port from the NLB only"
}

resource "aws_vpc_security_group_egress_rule" "tasks_to_endpoints" {
  security_group_id            = aws_security_group.tasks.id
  referenced_security_group_id = aws_security_group.endpoints.id
  ip_protocol                  = "tcp"
  from_port                    = 443
  to_port                      = 443
  description                  = "HTTPS to interface endpoints (ECR, CloudWatch Logs)"
}

resource "aws_vpc_security_group_egress_rule" "tasks_to_s3" {
  security_group_id = aws_security_group.tasks.id
  prefix_list_id    = aws_vpc_endpoint.s3.prefix_list_id
  ip_protocol       = "tcp"
  from_port         = 443
  to_port           = 443
  description       = "HTTPS to S3 through the gateway endpoint (image layers)"
}

resource "aws_vpc_security_group_egress_rule" "tasks_to_dynamodb" {
  security_group_id = aws_security_group.tasks.id
  prefix_list_id    = aws_vpc_endpoint.dynamodb.prefix_list_id
  ip_protocol       = "tcp"
  from_port         = 443
  to_port           = 443
  description       = "HTTPS to DynamoDB through the gateway endpoint"
}

resource "aws_vpc_security_group_ingress_rule" "endpoints_from_tasks" {
  security_group_id            = aws_security_group.endpoints.id
  referenced_security_group_id = aws_security_group.tasks.id
  ip_protocol                  = "tcp"
  from_port                    = 443
  to_port                      = 443
  description                  = "HTTPS from the tasks"
}

# ------------------------------------------------------------------------------
# Network ACLs (stateless): second layer, explicit allow rules for both directions.
# Everything not listed is denied by the implicit final rule. DNS to the VPC resolver is not filtered by NACLs.
# ------------------------------------------------------------------------------

resource "aws_network_acl" "lb" {
  vpc_id     = aws_vpc.this.id
  subnet_ids = aws_subnet.lb[*].id

  tags = {
    Name = "${var.name}-lb"
  }
}

resource "aws_network_acl_rule" "lb_in_app_port" {
  network_acl_id = aws_network_acl.lb.id
  rule_number    = 100
  egress         = false
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.lb_nacl_ingress_cidr
  from_port      = var.container_port
  to_port        = var.container_port
}

# Responses from the tasks to the NLB nodes.
resource "aws_network_acl_rule" "lb_in_ephemeral_from_app" {
  count = length(var.app_subnet_cidrs)

  network_acl_id = aws_network_acl.lb.id
  rule_number    = 110 + count.index
  egress         = false
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.app_subnet_cidrs[count.index]
  from_port      = 1024
  to_port        = 65535
}

resource "aws_network_acl_rule" "lb_out_app_port" {
  count = length(var.app_subnet_cidrs)

  network_acl_id = aws_network_acl.lb.id
  rule_number    = 100 + count.index
  egress         = true
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.app_subnet_cidrs[count.index]
  from_port      = var.container_port
  to_port        = var.container_port
}

# Responses to the PrivateLink clients.
resource "aws_network_acl_rule" "lb_out_ephemeral" {
  network_acl_id = aws_network_acl.lb.id
  rule_number    = 200
  egress         = true
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = "0.0.0.0/0"
  from_port      = 1024
  to_port        = 65535
}

resource "aws_network_acl" "app" {
  vpc_id     = aws_vpc.this.id
  subnet_ids = aws_subnet.app[*].id

  tags = {
    Name = "${var.name}-app"
  }
}

resource "aws_network_acl_rule" "app_in_app_port" {
  count = length(var.lb_subnet_cidrs)

  network_acl_id = aws_network_acl.app.id
  rule_number    = 100 + count.index
  egress         = false
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.lb_subnet_cidrs[count.index]
  from_port      = var.container_port
  to_port        = var.container_port
}

# HTTPS between tiers of the application subnets (tasks to interface endpoints in another subnet).
resource "aws_network_acl_rule" "app_in_https_from_app" {
  count = length(var.app_subnet_cidrs)

  network_acl_id = aws_network_acl.app.id
  rule_number    = 110 + count.index
  egress         = false
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.app_subnet_cidrs[count.index]
  from_port      = 443
  to_port        = 443
}

# Return traffic of connections started by the tasks (S3 and DynamoDB gateway endpoints, interface endpoints).
# NACLs cannot reference prefix lists, so the source is open on the ephemeral range only.
resource "aws_network_acl_rule" "app_in_ephemeral" {
  network_acl_id = aws_network_acl.app.id
  rule_number    = 200
  egress         = false
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = "0.0.0.0/0"
  from_port      = 1024
  to_port        = 65535
}

# HTTPS to AWS services. There is no route to the internet, so only the VPC endpoints are reachable.
resource "aws_network_acl_rule" "app_out_https" {
  network_acl_id = aws_network_acl.app.id
  rule_number    = 100
  egress         = true
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = "0.0.0.0/0"
  from_port      = 443
  to_port        = 443
}

resource "aws_network_acl_rule" "app_out_ephemeral_to_lb" {
  count = length(var.lb_subnet_cidrs)

  network_acl_id = aws_network_acl.app.id
  rule_number    = 200 + count.index
  egress         = true
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.lb_subnet_cidrs[count.index]
  from_port      = 1024
  to_port        = 65535
}

resource "aws_network_acl_rule" "app_out_ephemeral_to_app" {
  count = length(var.app_subnet_cidrs)

  network_acl_id = aws_network_acl.app.id
  rule_number    = 210 + count.index
  egress         = true
  protocol       = "tcp"
  rule_action    = "allow"
  cidr_block     = var.app_subnet_cidrs[count.index]
  from_port      = 1024
  to_port        = 65535
}

# ------------------------------------------------------------------------------
# VPC flow logs
# ------------------------------------------------------------------------------

resource "aws_cloudwatch_log_group" "flow" {
  count = var.flow_logs_enabled ? 1 : 0

  name              = "/aws/vpc/${var.name}/flow-logs"
  retention_in_days = var.flow_logs_retention_days
}

data "aws_iam_policy_document" "flow_assume" {
  statement {
    actions = ["sts:AssumeRole"]

    principals {
      type        = "Service"
      identifiers = ["vpc-flow-logs.amazonaws.com"]
    }

    condition {
      test     = "StringEquals"
      variable = "aws:SourceAccount"
      values   = [local.account_id]
    }
  }
}

data "aws_iam_policy_document" "flow_write" {
  count = var.flow_logs_enabled ? 1 : 0

  statement {
    actions = [
      "logs:CreateLogStream",
      "logs:PutLogEvents",
      "logs:DescribeLogStreams",
    ]
    resources = ["${aws_cloudwatch_log_group.flow[0].arn}:*"]
  }
}

resource "aws_iam_role" "flow" {
  count = var.flow_logs_enabled ? 1 : 0

  name               = "${var.name}-vpc-flow-logs"
  assume_role_policy = data.aws_iam_policy_document.flow_assume.json
}

resource "aws_iam_role_policy" "flow" {
  count = var.flow_logs_enabled ? 1 : 0

  name   = "write-flow-logs"
  role   = aws_iam_role.flow[0].id
  policy = data.aws_iam_policy_document.flow_write[0].json
}

resource "aws_flow_log" "this" {
  count = var.flow_logs_enabled ? 1 : 0

  vpc_id               = aws_vpc.this.id
  traffic_type         = var.flow_logs_traffic_type
  log_destination_type = "cloud-watch-logs"
  log_destination      = aws_cloudwatch_log_group.flow[0].arn
  iam_role_arn         = aws_iam_role.flow[0].arn
}
