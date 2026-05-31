resource "kubernetes_secret" "alertmanager_config" {
  metadata {
    name      = "alertmanager-email-config"
    namespace = "monitoring"
  }

  data = {
    "alertmanager.yaml" = <<-EOT
      global:
        resolve_timeout: 5m
        smtp_smarthost: "smtp.gmail.com:587"
        smtp_from: "${var.alertmanager_smtp_from}"
        smtp_auth_username: "${var.alertmanager_smtp_from}"
        smtp_auth_password: "${var.alertmanager_smtp_password}"
        smtp_require_tls: true
      route:
        receiver: email-notifications
        group_by: [namespace, alertname, severity]
        group_wait: 30s
        group_interval: 5m
        repeat_interval: 4h
        routes:
          - matchers:
              - alertname="Watchdog"
            receiver: "null"
      inhibit_rules:
        - source_matchers:
            - severity="critical"
          target_matchers:
            - severity=~"warning|info"
          equal: [namespace, alertname]
        - source_matchers:
            - severity="warning"
          target_matchers:
            - severity="info"
          equal: [namespace, alertname]
      receivers:
        - name: email-notifications
          email_configs:
            - to: "${var.alertmanager_smtp_to}"
              send_resolved: true
        - name: "null"
    EOT
  }

  depends_on = [helm_release.kube_prometheus_stack]
}

resource "helm_release" "kube_prometheus_stack" {
  name             = "kube-prometheus-stack"
  repository       = "https://prometheus-community.github.io/helm-charts"
  chart            = "kube-prometheus-stack"
  version          = "65.8.1"
  namespace        = "monitoring"
  create_namespace = true
  # 30m: covers the Grafana ALB Ingress finalizer release on destroy — the LBC
  # only frees the finalizer after AWS confirms the ALB is gone, which can take
  # several minutes. Shorter timeouts have orphaned ALBs in the past.
  timeout          = 1800

  # Destroy-time safety net for the Grafana Ingress + its underlying ALB.
  #
  # Why this is HERE and not in module.alb_controller:
  # main.tf sets module.prometheus.depends_on = [module.alb_controller], so on
  # destroy module.prometheus is torn down ENTIRELY before module.alb_controller
  # starts. That means it's THIS helm uninstall that fires the Grafana Ingress
  # deletion, and the LBC-finalizer-vs-helm-wait race plays out right here.
  # A cleanup hook in module.alb_controller fires too late — the helm uninstall
  # has already failed (orphan ALB stuck on the finalizer) by then.
  #
  # `when = destroy` provisioners run BEFORE the resource is destroyed, so this
  # reaps the Ingress (and any leftover ALB / target groups / LBC-managed SGs
  # from a previous failed destroy) while the LBC pod is still alive in
  # module.alb_controller.
  #
  # Hardcoded cluster name + region: destroy provisioners may only reference
  # `self.*`, not `var.*`. Both values are the source-of-truth elsewhere in the
  # repo (main.tf locals, modules/alb-controller/main.tf).
  #
  # No corresponding apply-time provisioner is needed — terraform reads the
  # destroy provisioner from current config at destroy time, so this fires on
  # the very next `tofu destroy` with no prior `tofu apply` required.
  provisioner "local-exec" {
    when = destroy
    # Cross-platform interpreter selection, evaluated at destroy time.
    # On Windows a bare "bash" resolves to WSL's stub in System32 (ahead of Git
    # on PATH), which fails when no WSL distro is installed — so we point at Git
    # Bash by full path. On Linux/macOS that path is absent, so we fall back to
    # /bin/bash. fileexists() takes a string literal (no var/local/resource
    # reference), which is the only kind of expression a destroy-time provisioner
    # permits besides self.*, so this works without a manual per-OS edit.
    interpreter = [
      fileexists("C:/Program Files/Git/bin/bash.exe") ? "C:/Program Files/Git/bin/bash.exe" :
      fileexists("C:/Program Files/Git/usr/bin/bash.exe") ? "C:/Program Files/Git/usr/bin/bash.exe" :
      "/bin/bash",
      "-c",
    ]
    command     = <<-EOT
      set -u
      REGION="us-east-1"
      CLUSTER="final-supplementation-eks"

      KUBECONFIG=$(mktemp)
      trap 'rm -f "$KUBECONFIG"' EXIT
      export KUBECONFIG

      aws eks update-kubeconfig --name "$CLUSTER" --region "$REGION" \
        --kubeconfig "$KUBECONFIG" || true

      # 1. Normal path: let LBC reap each Ingress's AWS resources cleanly.
      kubectl delete ingress -n monitoring --all \
        --ignore-not-found --wait --timeout=10m || true

      # 2. If anything is wedged (LBC unhealthy, finalizer stuck from a prior
      #    failed destroy), strip the LBC finalizer so the k8s object can be
      #    deleted. The orphan ALB itself is handled below.
      for ing in $(kubectl get ingress -n monitoring -o name 2>/dev/null); do
        kubectl patch "$ing" -n monitoring --type=merge \
          -p '{"metadata":{"finalizers":[]}}' || true
      done

      # 3. Force-delete any orphan ALB matching the LBC's naming pattern for
      #    ingresses in the monitoring namespace. Catches LBs left behind when
      #    the finalizer was stripped (step 2) or when LBC died mid-cleanup.
      for LB_ARN in $(aws elbv2 describe-load-balancers --region "$REGION" \
          --query "LoadBalancers[?starts_with(LoadBalancerName, 'k8s-monitori-')].LoadBalancerArn" \
          --output text); do
        echo "Force-deleting orphan ALB: $LB_ARN"
        # Capture TG ARNs BEFORE deleting the LB — describe-target-groups
        # --load-balancer-arn stops working once the LB is gone.
        TG_ARNS=$(aws elbv2 describe-target-groups --region "$REGION" \
          --load-balancer-arn "$LB_ARN" \
          --query 'TargetGroups[].TargetGroupArn' --output text 2>/dev/null || echo "")
        aws elbv2 delete-load-balancer --region "$REGION" \
          --load-balancer-arn "$LB_ARN" || true
        aws elbv2 wait load-balancers-deleted --region "$REGION" \
          --load-balancer-arns "$LB_ARN" || true
        for TG in $TG_ARNS; do
          aws elbv2 delete-target-group --region "$REGION" \
            --target-group-arn "$TG" || true
        done
      done

      # 4. Delete LBC-managed security groups tagged for this cluster. Other
      #    SGs (e.g. the node SG) may have ingress rules referencing these;
      #    revoke those rules first or delete fails with DependencyViolation.
      for SG in $(aws ec2 describe-security-groups --region "$REGION" \
          --filters Name=tag:elbv2.k8s.aws/cluster,Values="$CLUSTER" \
          --query 'SecurityGroups[].GroupId' --output text); do
        for REFERRER in $(aws ec2 describe-security-groups --region "$REGION" \
            --filters Name=ip-permission.group-id,Values=$SG \
            --query 'SecurityGroups[].GroupId' --output text); do
          # IsEgress==`false` (not !IsEgress) — zsh treats ! as history expansion.
          RULE_IDS=$(aws ec2 describe-security-group-rules --region "$REGION" \
            --filters Name=group-id,Values=$REFERRER \
            --query "SecurityGroupRules[?ReferencedGroupInfo.GroupId=='$SG' && IsEgress==\`false\`].SecurityGroupRuleId" \
            --output text)
          if [ -n "$RULE_IDS" ]; then
            aws ec2 revoke-security-group-ingress --region "$REGION" \
              --group-id $REFERRER --security-group-rule-ids $RULE_IDS || true
          fi
        done
        aws ec2 delete-security-group --region "$REGION" --group-id $SG || true
      done
    EOT
  }

  set_sensitive {
    name  = "grafana.adminPassword"
    value = var.grafana_admin_password
  }

  values = [<<-EOT
    prometheus:
      prometheusSpec:
        replicas: 2
        topologySpreadConstraints:
          - maxSkew: 1
            topologyKey: topology.kubernetes.io/zone
            whenUnsatisfiable: DoNotSchedule
            labelSelector:
              matchLabels:
                app.kubernetes.io/name: prometheus
        retention: 15d
        storageSpec:
          volumeClaimTemplate:
            spec:
              storageClassName: gp3
              accessModes: ["ReadWriteOnce"]
              resources:
                requests:
                  storage: 20Gi

    alertmanager:
      alertmanagerSpec:
        replicas: 2
        topologySpreadConstraints:
          - maxSkew: 1
            topologyKey: topology.kubernetes.io/zone
            whenUnsatisfiable: DoNotSchedule
            labelSelector:
              matchLabels:
                app.kubernetes.io/name: alertmanager
        # Point Alertmanager to our own Secret instead of the Helm-managed one
        configSecret: alertmanager-email-config
        storage:
          volumeClaimTemplate:
            spec:
              storageClassName: gp3
              accessModes: ["ReadWriteOnce"]
              resources:
                requests:
                  storage: 2Gi

    # EKS runs these components on managed nodes that are not reachable from
    # the data plane, so Prometheus can never scrape them. Disable the targets
    # to prevent permanent false-positive critical alerts.
    kubeControllerManager:
      enabled: false
    kubeScheduler:
      enabled: false
    kubeEtcd:
      enabled: false

    grafana:
      persistence:
        enabled: true
        storageClassName: gp3
        size: 5Gi
      ingress:
        enabled: true
        ingressClassName: alb
        annotations:
          alb.ingress.kubernetes.io/scheme: internet-facing
          alb.ingress.kubernetes.io/target-type: ip
          # Grafana returns 302 (redirect to /login) on GET /, which fails the
          # ALB's default health check (path /, expects 200). /api/health is an
          # unauthenticated endpoint that returns 200, so target the ALB probe
          # there instead.
          alb.ingress.kubernetes.io/healthcheck-path: /api/health

    additionalPrometheusRulesMap:
      pod-custom-alerts:
        groups:
          - name: pod.rules
            rules:
              - alert: PodCrashLooping
                expr: "rate(kube_pod_container_status_restarts_total[15m]) * 60 * 5 > 0"
                for: 5m
                labels:
                  severity: critical
                annotations:
                  summary: "Pod {{ $labels.pod }} is crash looping"
                  description: "Pod {{ $labels.pod }} in namespace {{ $labels.namespace }} has restarted more than once in the last 5 minutes."
              - alert: PodNotReady
                expr: "kube_pod_status_ready{condition=\"false\"} == 1"
                for: 5m
                labels:
                  severity: warning
                annotations:
                  summary: "Pod {{ $labels.pod }} is not ready"
                  description: "Pod {{ $labels.pod }} in namespace {{ $labels.namespace }} has been in a non-ready state for more than 5 minutes."
              - alert: PodHighMemoryUsage
                expr: "container_memory_working_set_bytes / container_spec_memory_limit_bytes > 0.9"
                for: 5m
                labels:
                  severity: warning
                annotations:
                  summary: "Pod {{ $labels.pod }} memory above 90%"
                  description: "Container {{ $labels.container }} in pod {{ $labels.pod }} is using more than 90% of its memory limit."
    EOT
  ]
}
