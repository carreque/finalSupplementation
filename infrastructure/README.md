# Final Infrastructure

OpenTofu / Terraform infrastructure-as-code for the bootcamp final project on
AWS (region `us-east-1`). It provisions the VPC, an EKS cluster
(`final-supplementation-eks`), RDS, ECR, SQS, a payment Lambda, and the in-cluster
add-ons (AWS Load Balancer Controller, EBS CSI driver, cluster autoscaler, and the
`kube-prometheus-stack` monitoring release).

## Prerequisites

- [OpenTofu](https://opentofu.org/) (`tofu`) — Terraform also works; the two are
  interchangeable for every command below.
- AWS CLI v2 (used by the `helm` / `kubernetes` providers to fetch an EKS token).
- `kubectl` (required at destroy time by the cleanup provisioners).
- An AWS principal with administrator access to the target account.

## Required variables

These variables have no default and must be supplied at plan/apply time:

| Variable | Description |
|---|---|
| `aws_access_key` | AWS access key ID used to authenticate the AWS provider (sensitive) |
| `aws_secret_key` | AWS secret access key used to authenticate the AWS provider (sensitive) |
| `grafana_admin_password` | Grafana admin password (sensitive) |
| `alertmanager_smtp_from` | Gmail address used as the Alertmanager sender |
| `alertmanager_smtp_to` | Recipient address for Alertmanager emails |
| `alertmanager_smtp_password` | Gmail **App Password** for SMTP (sensitive) |

Create a `terraform.tfvars` (do **not** commit it — it holds secrets):

```hcl
aws_access_key             = "<your-access-key-id>"
aws_secret_key             = "<your-secret-access-key>"
grafana_admin_password     = "change-me"
alertmanager_smtp_from     = "you@gmail.com"
alertmanager_smtp_to       = "you@gmail.com"
alertmanager_smtp_password = "your-gmail-app-password"
```

Alternatively export them as environment variables
(`TF_VAR_grafana_admin_password=...`, etc.).

## Optional variables

These have defaults that target the reference deployment; override them to deploy
into a different account or under a different domain. The AWS **account ID is never
set manually** — it is derived from the supplied credentials via
`data.aws_caller_identity.current`.

| Variable | Default | Description |
|---|---|---|
| `admin_iam_principal_arns` | `[]` → reference principals | IAM user/role ARNs granted EKS cluster-admin via Access Entries. When empty, falls back to the reference deployment's `user/carlos` + SSO admin role, scoped to the authenticated account. Set this when deploying into an account with different admin identities. |
| `domain_name` | `carloscloudengineer.com` | Root domain for the ACM certificate and Route53 hosted zone. |
| `create_hosted_zone` | `false` | `false` looks up an existing Route53 zone for `domain_name`; set `true` to create a new zone (then point your registrar at its nameservers). |

```hcl
admin_iam_principal_arns = [
  "arn:aws:iam::123456789012:role/MyAdminRole",
  "arn:aws:iam::123456789012:user/me",
]
domain_name        = "example.com"
create_hosted_zone = true
```

## Authenticate to AWS

The AWS provider authenticates with the `aws_access_key` / `aws_secret_key`
variables (see [Required variables](#required-variables)). The same keys are
injected into the `aws eks get-token` calls used by the `helm` and `kubernetes`
providers, so a single pair of long-lived IAM user keys drives the whole deploy.

Supply them via `terraform.tfvars` (or `-var-file`), then verify the principal:

```bash
AWS_ACCESS_KEY_ID="<access-key-id>" \
AWS_SECRET_ACCESS_KEY="<secret-access-key>" \
aws sts get-caller-identity   # confirm the expected account and role
```

Keep the keys out of version control — `terraform.tfvars` holds secrets and must
not be committed.

## Deploy

```bash
tofu init      # download providers/modules (first run only)
tofu plan      # review the changes
tofu apply     # provision the infrastructure
```

## Access the cluster

Once `apply` finishes, point `kubectl` at the EKS cluster:

```bash
aws eks update-kubeconfig --name final-supplementation-eks --region us-east-1
kubectl get nodes
```

## Destroy

```bash
tofu destroy
```

`kubectl` and the AWS CLI must be on `PATH` — the destroy provisioners use them to
reap the LBC-managed Grafana ALB before the VPC is torn down. Read
`docs/infrastructureDestroyIssues.md` first; it documents the orphan-ALB failure
modes and the safeguards now built into the destroy flow.

## Possible issues

### Non-standard Git install on Windows breaks the destroy cleanup

The destroy-time cleanup provisioners (`modules/prometheus/main.tf`,
`modules/alb-controller/main.tf`) run bash scripts. To stay cross-platform they
auto-detect the interpreter at destroy time, checking the two paths used by the
official *Git for Windows* installer before falling back to `/bin/bash`:

```hcl
interpreter = [
  fileexists("C:/Program Files/Git/bin/bash.exe") ? "C:/Program Files/Git/bin/bash.exe" :
  fileexists("C:/Program Files/Git/usr/bin/bash.exe") ? "C:/Program Files/Git/usr/bin/bash.exe" :
  "/bin/bash",
  "-c",
]
```

If you are on Windows but Git lives elsewhere — a per-user install
(`C:/Users/<you>/AppData/Local/Programs/Git/bin/bash.exe`), a portable/PortableGit
install, Scoop (`.../scoop/apps/git/current/bin/bash.exe`), or Chocolatey
(`C:/tools/git/bin/bash.exe`) — both `fileexists` checks return `false`, so it falls
through to `/bin/bash`, which does **not** exist on Windows and fails the destroy.

Fix by adding your path to the front of the chain:

```hcl
interpreter = [
  fileexists("C:/Users/<you>/AppData/Local/Programs/Git/bin/bash.exe") ? "C:/Users/<you>/AppData/Local/Programs/Git/bin/bash.exe" :
  fileexists("C:/Program Files/Git/bin/bash.exe") ? "C:/Program Files/Git/bin/bash.exe" :
  fileexists("C:/Program Files/Git/usr/bin/bash.exe") ? "C:/Program Files/Git/usr/bin/bash.exe" :
  "/bin/bash",
  "-c",
]
```
