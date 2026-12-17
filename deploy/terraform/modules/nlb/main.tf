# Internal Network Load Balancer. It exists because a REST API can only reach private backends through a
# VPC Link that targets an NLB. It has no public IP: the only entry is the VPC Link of the API Gateway.

resource "aws_lb" "this" {
  name               = "${var.name}-nlb"
  load_balancer_type = "network"
  internal           = true
  subnets            = var.subnet_ids
  security_groups    = var.security_group_ids

  enable_cross_zone_load_balancing = true
  enable_deletion_protection       = var.deletion_protection

  # Traffic from the API Gateway VPC Link arrives through PrivateLink and not from inside this VPC, so the NLB
  # security group inbound rules must not be evaluated for it. Reachability is limited by the VPC Link itself.
  enforce_security_group_inbound_rules_on_private_link_traffic = "off"
}

resource "aws_lb_target_group" "this" {
  name        = "${var.name}-tg"
  vpc_id      = var.vpc_id
  protocol    = "TCP"
  port        = var.container_port
  target_type = "ip" # Fargate tasks register their own network interface IP

  deregistration_delay = 30

  health_check {
    protocol            = "HTTP"
    path                = var.health_check_path
    port                = "traffic-port"
    matcher             = "200-399"
    interval            = 30
    healthy_threshold   = 3
    unhealthy_threshold = 3 # for an NLB both thresholds must be equal
  }
}

resource "aws_lb_listener" "this" {
  load_balancer_arn = aws_lb.this.arn
  protocol          = "TCP"
  port              = var.container_port

  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.this.arn
  }
}
