# Dev environment: wires the modules together.
#
#   Client, API Gateway (REST), VPC Link, internal NLB, ECS Fargate, DynamoDB
#
# The GitHub Actions pipeline publishes and deploys with the OIDC role of the github-oidc module.
# The application secrets live in Parameter Store (app-secrets module); their values are set from the CLI.
#
# Everything except the API Gateway lives in private subnets without internet access.

data "aws_availability_zones" "available" {
  state = "available"

  filter {
    name   = "opt-in-status"
    values = ["opt-in-not-required"]
  }
}

locals {
  name_prefix = "${var.project}-${var.environment}"
  azs         = slice(sort(data.aws_availability_zones.available.names), 0, length(var.app_subnet_cidrs))
  table_name  = "${local.name_prefix}-franchises"
}

module "network" {
  source = "../../modules/network"

  name                          = local.name_prefix
  aws_region                    = var.aws_region
  vpc_cidr                      = var.vpc_cidr
  azs                           = local.azs
  lb_subnet_cidrs               = var.lb_subnet_cidrs
  app_subnet_cidrs              = var.app_subnet_cidrs
  container_port                = var.container_port
  dynamodb_table_name           = local.table_name
  single_az_interface_endpoints = var.single_az_interface_endpoints
  flow_logs_retention_days      = var.log_retention_days
}

module "dynamodb" {
  source = "../../modules/dynamodb"

  name                     = local.table_name
  allowed_vpc_endpoint_ids = var.restrict_dynamodb_to_vpc_endpoint ? [module.network.dynamodb_endpoint_id] : []
}

module "ecr" {
  source = "../../modules/ecr"

  name = local.name_prefix
}

module "nlb" {
  source = "../../modules/nlb"

  name               = local.name_prefix
  vpc_id             = module.network.vpc_id
  subnet_ids         = module.network.lb_subnet_ids
  security_group_ids = [module.network.nlb_security_group_id]
  container_port     = var.container_port
  health_check_path  = var.health_check_path
}

module "app_secrets" {
  source = "../../modules/app-secrets"

  name = local.name_prefix

  parameters = {
    JWT_SIGNING_KEY = {
      name        = "jwt-signing-key"
      description = "Key that signs the access tokens (HS256). At least 32 random bytes."
    }
    READER_CLIENT_SECRET = {
      name        = "clients/reader-secret"
      description = "BCrypt hash of the secret of the reader client, with the {bcrypt} prefix."
    }
    ADMIN_CLIENT_SECRET = {
      name        = "clients/admin-secret"
      description = "BCrypt hash of the secret of the admin client, with the {bcrypt} prefix."
    }
  }
}

module "ecs" {
  source = "../../modules/ecs"

  name               = local.name_prefix
  aws_region         = var.aws_region
  subnet_ids         = module.network.app_subnet_ids
  security_group_ids = [module.network.tasks_security_group_id]
  target_group_arn   = module.nlb.target_group_arn

  ecr_repository_url = module.ecr.repository_url
  ecr_repository_arn = module.ecr.repository_arn
  image_tag          = var.image_tag
  container_port     = var.container_port

  cpu           = var.task_cpu
  memory        = var.task_memory
  desired_count = var.desired_count

  dynamodb_table_name  = module.dynamodb.table_name
  dynamodb_table_arn   = module.dynamodb.table_arn
  dynamodb_kms_key_arn = module.dynamodb.kms_key_arn

  secrets             = module.app_secrets.parameter_arns
  secrets_kms_key_arn = module.app_secrets.kms_key_arn

  log_retention_days = var.log_retention_days
}

module "api_gateway" {
  source = "../../modules/api-gateway"

  name                           = local.name_prefix
  stage_name                     = var.environment
  openapi_file                   = "${path.root}/../../../../docs/openapi.yaml"
  nlb_arn                        = module.nlb.arn
  nlb_dns_name                   = module.nlb.dns_name
  container_port                 = var.container_port
  allowed_source_cidrs           = var.api_allowed_source_cidrs
  manage_account_cloudwatch_role = var.manage_apigw_account_cloudwatch_role
  log_retention_days             = var.log_retention_days
}

module "github_oidc" {
  source = "../../modules/github-oidc"

  name                 = local.name_prefix
  github_repository    = var.github_repository
  github_environment   = var.environment
  subject_prefix       = var.github_oidc_subject_prefix
  create_oidc_provider = var.create_github_oidc_provider
  ecr_repository_arn   = module.ecr.repository_arn
  ecs_service_arn      = module.ecs.service_arn
  pass_role_arns       = [module.ecs.execution_role_arn, module.ecs.task_role_arn]
}
