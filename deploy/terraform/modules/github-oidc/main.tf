# Identity of the GitHub Actions pipeline in AWS, without static access keys.
#
# GitHub issues a short-lived OIDC token per job; AWS STS exchanges it for temporary credentials of this role.
# Only two subjects of one repository can assume it:
#   - a version tag (refs/tags/v*): the publish job pushes and signs the image.
#   - the GitHub environment of the deploy job: a job with "environment" presents environment:<name>.
#
# Repositories created after July 15, 2026 receive the immutable subject format, which adds the numeric owner and
# repository IDs (repo:<owner>@<owner_id>/<repo>@<repo_id>). The prefix is read from GitHub and passed in
# subject_prefix; without it, the classic name-based format is used.

data "aws_caller_identity" "current" {}

locals {
  issuer_host    = "token.actions.githubusercontent.com"
  provider_arn   = var.create_oidc_provider ? aws_iam_openid_connect_provider.github[0].arn : "arn:aws:iam::${data.aws_caller_identity.current.account_id}:oidc-provider/${local.issuer_host}"
  subject_prefix = coalesce(var.subject_prefix, "repo:${var.github_repository}")
  subjects = [
    "${local.subject_prefix}:ref:refs/tags/v*",
    "${local.subject_prefix}:environment:${var.github_environment}",
  ]
}

resource "aws_iam_openid_connect_provider" "github" {
  count = var.create_oidc_provider ? 1 : 0

  url            = "https://${local.issuer_host}"
  client_id_list = ["sts.amazonaws.com"]
}

data "aws_iam_policy_document" "trust" {
  statement {
    actions = ["sts:AssumeRoleWithWebIdentity"]

    principals {
      type        = "Federated"
      identifiers = [local.provider_arn]
    }

    condition {
      test     = "StringEquals"
      variable = "${local.issuer_host}:aud"
      values   = ["sts.amazonaws.com"]
    }

    condition {
      test     = "StringLike"
      variable = "${local.issuer_host}:sub"
      values   = local.subjects
    }
  }
}

resource "aws_iam_role" "github_actions" {
  name                 = "${var.name}-github-actions"
  description          = "Assumed by the GitHub Actions pipeline of ${var.github_repository} to publish and deploy"
  assume_role_policy   = data.aws_iam_policy_document.trust.json
  max_session_duration = 3600
}

data "aws_iam_policy_document" "pipeline" {
  statement {
    sid       = "EcrAuthorizationToken"
    actions   = ["ecr:GetAuthorizationToken"]
    resources = ["*"] # this action does not support resource-level permissions
  }

  # Push the image and its Cosign signature and SBOM attestation to the application repository only.
  statement {
    sid = "PushToTheApplicationRepositoryOnly"
    actions = [
      "ecr:BatchCheckLayerAvailability",
      "ecr:InitiateLayerUpload",
      "ecr:UploadLayerPart",
      "ecr:CompleteLayerUpload",
      "ecr:PutImage",
      "ecr:BatchGetImage",
      "ecr:GetDownloadUrlForLayer",
    ]
    resources = [var.ecr_repository_arn]
  }

  statement {
    sid       = "UpdateTheApplicationServiceOnly"
    actions   = ["ecs:DescribeServices", "ecs:UpdateService"]
    resources = [var.ecs_service_arn]
  }

  statement {
    sid       = "RegisterTaskDefinitionRevisions"
    actions   = ["ecs:DescribeTaskDefinition", "ecs:RegisterTaskDefinition"]
    resources = ["*"] # these actions do not support resource-level permissions
  }

  statement {
    sid       = "PassTheTaskRolesToEcsOnly"
    actions   = ["iam:PassRole"]
    resources = var.pass_role_arns

    condition {
      test     = "StringEquals"
      variable = "iam:PassedToService"
      values   = ["ecs-tasks.amazonaws.com"]
    }
  }
}

resource "aws_iam_role_policy" "pipeline" {
  name   = "publish-and-deploy"
  role   = aws_iam_role.github_actions.id
  policy = data.aws_iam_policy_document.pipeline.json
}
