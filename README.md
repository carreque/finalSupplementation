# Final Supplementation — Capstone

A full-stack supplements + clothing storefront (catalog, cart, checkout, orders)
with cloud-native deployment to AWS EKS. The repository has three parts:

| Folder | What it is |
|---|---|
| `backend/` | Spring Boot REST API (Java 17, PostgreSQL, SQS, Prometheus) |
| `frontend/` | Angular 21 SSR storefront (Bootstrap 5) |
| `infrastructure/` | OpenTofu / Terraform IaC (VPC, EKS, RDS, ECR, SQS, Lambda, add-ons) |

Architecture diagram: `diagramaEntregable.png`

---

## Architecture at a glance

```
                          ┌─────────────────────────── AWS (us-east-1) ───────────────────────────┐
  Browser ──HTTPS──> Route 53 ──> ALB (ACM cert) ──> EKS cluster: final-supplementation-eks
                          │                                  │
                          │                              ┌───┴────┐
  carloscloudengineer.com ┼───────────────────────────> │ fp-ui  │ (Angular SSR, :4000)
  api.carloscloudengineer.com ───────────────────────-> │ fp-be  │ (Spring Boot, :8280) ──> RDS PostgreSQL (IAM auth)
                          │                              └────────┘                       └──> SQS FIFO ──> payment Lambda
                          └────────────────────────────────────────────────────────────────────────────┘
```

## Tech stack

**Backend**
- Java 17, Spring Boot 4.1.0-SNAPSHOT, Maven (wrapper included)
- PostgreSQL via Spring Data JPA / Hibernate
- Springdoc OpenAPI (Swagger UI)
- Spring Boot Actuator + Micrometer / Prometheus
- AWS SDK v2 (SQS for payment processing, RDS IAM authentication)

**Frontend**
- Angular 21 (standalone components, SSR via `@angular/ssr` + Express)
- Bootstrap 5
- Vitest for unit tests

**Infrastructure / deployment**
- OpenTofu / Terraform (interchangeable for every command below)
- Docker, Kubernetes (Helm charts in each app's `kubernetes/`), AWS EKS / RDS / ECR / ALB / SQS / Lambda

---

# Part 1 — Run the application locally

Local mode needs no AWS. The backend runs against a PostgreSQL container; the
frontend's `ng serve` talks to it at `http://localhost:8080`.

### Prerequisites
- JDK 17, Docker
- Node.js 20+ and npm 10+

## Backend (local)

The default Spring profile is `local`, so no profile needs to be set. The local
datasource defaults (`localdatabase`, user/password `postgres`/`postgres`, port
`5432`) match `backend/docker-compose.yaml`.

From `backend/`:

```
docker compose up -d                 # PostgreSQL container
mvnw.cmd spring-boot:run             # Windows  (./mvnw spring-boot:run on Linux/macOS)
```

On startup Hibernate recreates the schema (`create-drop`) and `data.sql` seeds
demo products, clothes and orders. Verify:
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Actuator health: http://localhost:18280/actuator/health

Build / test:

```
./mvnw test                          # unit tests
./mvnw clean package                 # builds target/finalSupplementation-0.0.1-SNAPSHOT.jar
```

To stop and wipe the local DB: `docker compose down -v` (in `backend/`).

### Profiles & ports

| Profile | When | DB | Schema / seed | Checkout |
|---|---|---|---|---|
| `local` (default) | local dev | PostgreSQL container | `create-drop` + `data.sql` each start | settled locally (no SQS/Lambda) |
| `prod` | EKS | RDS (IAM auth) | `update`, seeded once by a Job | publishes to SQS |

Ports: application `8080` locally (`8280` in prod via `SERVER_PORT`); actuator/management always `18280`.

## Frontend (local)

The API base URL is chosen at build time from `frontend/src/environments/`:

| Build | File | `apiBaseUrl` |
|---|---|---|
| development (default `ng serve`) | `environment.development.ts` | `http://localhost:8080` |
| production (`ng build`) | `environment.ts` | `https://api.carloscloudengineer.com` |

From `frontend/` (with the backend running locally):

```
npm install
npm start                            # alias for `ng serve`
```

Open http://localhost:4200/ — it hot-reloads on source changes and calls the local
backend at `http://localhost:8080`.

Build / test:

```
npm test                                       # unit tests (Vitest)
npm run build                                  # production build into dist/ (SSR client + server bundles)
npm run serve:ssr:final-supplementation-ui     # preview the production SSR server on http://localhost:4000
```

---

# Part 2 — Deploy to AWS EKS

Deployment happens in stages, **in this order**: provision the infrastructure,
deploy the backend, then deploy the frontend.

### Required tools (local machine)
- OpenTofu (`tofu`) or Terraform
- AWS CLI v2, Docker, `kubectl`, Helm

> All deploy scripts and the IaC use region **`us-east-1`**. The backend/frontend
> scripts prompt for your AWS Access Key ID and Secret Access Key, then verify them
> with `aws sts get-caller-identity` — no pre-configured AWS profile is required.
> The **account ID is derived automatically** from those credentials (the scripts read
> it from `sts get-caller-identity`; the IaC uses `data.aws_caller_identity.current`),
> so the deployment targets whichever account you authenticate as.
>
> **Domain (deploying to your own account):** set your domain and existing Route53
> hosted zone in **two places** — `infrastructure/…tfvars` (`domain_name`,
> `hosted_zone_id`) and the repo-root **`deploy.env`** (`DOMAIN`, `HOSTED_ZONE_ID`).
> `deploy.env` is the single source the `backend/`+`frontend/` scripts read; from it
> they derive the ACM cert lookup, the ingress host, the `api.` subdomain, the Route53
> alias records, and the frontend's baked-in API URL. Defaults target the reference
> deployment, so leaving them as-is reproduces the original.

## Stage 1 — Provision infrastructure (`infrastructure/`)

Creates the VPC, EKS cluster `final-supplementation-eks`, RDS, ECR repositories,
SQS, the payment Lambda, and in-cluster add-ons (AWS Load Balancer Controller,
EBS CSI driver, cluster autoscaler, `kube-prometheus-stack`).

### Required variables

These have no default and must be supplied at plan/apply time:

| Variable | Description |
|---|---|
| `aws_access_key` | AWS access key ID used to authenticate the AWS provider (sensitive) |
| `aws_secret_key` | AWS secret access key used to authenticate the AWS provider (sensitive) |
| `grafana_admin_password` | Grafana admin password (sensitive) |
| `alertmanager_smtp_from` | Gmail address used as the Alertmanager sender |
| `alertmanager_smtp_to` | Recipient address for Alertmanager emails |
| `alertmanager_smtp_password` | Gmail **App Password** for SMTP (sensitive) |

To learn about how to create a SMTP password check this video: https://www.youtube.com/watch?v=ZfEK3WP73eY

Create a `terraform.tfvars` in `infrastructure/` (do **not** commit it — it holds secrets):

```hcl
aws_access_key             = "<your-access-key-id>"
aws_secret_key             = "<your-secret-access-key>"
grafana_admin_password     = "change-me"
alertmanager_smtp_from     = "you@gmail.com"
alertmanager_smtp_to       = "you@gmail.com"
alertmanager_smtp_password = "your-gmail-app-password"
```

Alternatively export them as environment variables (`TF_VAR_grafana_admin_password=...`, etc.).

### Optional variables

These have defaults that target the reference deployment; override them to deploy
into a different account or under a different domain. The AWS **account ID is never
set manually** — it is derived from the supplied credentials via
`data.aws_caller_identity.current`.

| Variable | Default | Description |
|---|---|---|
| `admin_iam_principal_arns` | `[]` → reference principals | IAM user/role ARNs granted EKS cluster-admin via Access Entries. When empty, falls back to the reference deployment's `user/carlos` + SSO admin role, scoped to the authenticated account. Set this when deploying into an account with different admin identities. |
| `domain_name` | `carloscloudengineer.com` | Root domain for the ACM certificate and the ingress host. Set it to the domain **you own**. A `*.domain` SAN is added automatically, so it covers both the apex and `api.`. |
| `hosted_zone_id` | `""` | ID of your **existing** public Route53 hosted zone for `domain_name` (e.g. `Z0123456789ABCDEFGHIJ`). When set, the cert's DNS-validation records go straight into that zone — and because the zone is already delegated at your registrar, the cert validates in a **single `tofu apply`** with no manual DNS step. If left empty, the zone is looked up by `domain_name` instead. |

```hcl
admin_iam_principal_arns = [
  "arn:aws:iam::123456789012:role/MyAdminRole",
  "arn:aws:iam::123456789012:user/me",
]
domain_name    = "example.com"
hosted_zone_id = "Z0123456789ABCDEFGHIJ"
```

> **Evaluators / different accounts:** you only need to supply `domain_name` +
> `hosted_zone_id` for a domain you already host in Route53. Keep the same two
> values in the repo-root `deploy.env` so the whole stack — cert, ingress host,
> alias records, and the frontend's baked API URL — follows your domain.

### Apply

```bash
tofu init                                                    # first run only
tofu plan  -var-file="environments/admin/admin.tfvars"       # review
tofu apply -var-file="environments/admin/admin.tfvars"       # provision (~creates EKS, RDS, ECR, add-ons)
```

This stage also creates the supporting resources the app scripts expect: the ACM
certificate for `domain_name` (validated against your **existing** hosted zone —
the zone itself is a prerequisite, not created here), the
`final-supplementation-be` / `final-supplementation-ui` ECR repos, the
`final-supplementation-app-rds-role` IRSA role, and the
`payment-process-sqs.fifo` queue.

After `apply`, point `kubectl` at the cluster:

```bash
aws eks update-kubeconfig --name final-supplementation-eks --region us-east-1
kubectl get nodes
```

## Stage 2 — Deploy the backend (`backend/`)

### AWS resources that must already exist
These scripts deploy the app onto existing infrastructure (Stage 1); they do **not** create it:

- EKS cluster `final-supplementation-eks` (us-east-1) with the **AWS Load Balancer Controller** installed
- RDS PostgreSQL instance `final-supplementation` (database `final_supplementation`) with a managed master-user secret (`manage_master_user_password`) and **IAM authentication** enabled
- ECR repositories `final-supplementation-be` and `final-supplementation-ui`
- IAM role `final-supplementation-app-rds-role` (IRSA, with `rds-db:connect`) for the `fp-be` service account
- ACM certificate for `carloscloudengineer.com` and a Route 53 hosted zone for the domain
- SQS FIFO queue `payment-process-sqs.fifo`
- *(optional)* `kube-prometheus-stack` in the `monitoring` namespace for `ServiceMonitor` scraping

### Deploy

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

The script, in order:

1. Resolve the SQS queue URL → write into `application.properties`
2. Resolve the ACM certificate ARN → write into `kubernetes/values/dev.yaml`
3. Build the Docker image and push it to ECR
4. Point `kubectl` at the EKS cluster
5. Ensure the `bootcamp` namespace exists
6. Bootstrap RDS: grant `rds_iam` to the master user and create the `fp-db-conn` connection ConfigMap
7. `helm upgrade --install` the `fp-be` release
8. Wait for rollout, then seed the database **once** via an idempotent single-writer Job

After it completes:
- API: https://api.carloscloudengineer.com
- Swagger UI: https://api.carloscloudengineer.com/swagger-ui/index.html

Then create the Route 53 alias records (apex + `api.` → ALB):

```
aliasRecordsApplicationCreation.bat     # Windows  (./aliasRecordsApplicationCreation.sh on Linux/macOS)
```

### Database seeding & reset (deployed)

- Seeding is automatic (step 8) and **idempotent** — it only inserts when the DB is
  empty, so redeploys keep existing data.
- To wipe and re-seed a clean set (destructive, **manual**):
  ```
  kubectl apply -f kubernetes/bootstrap/rds-reset-job.yaml -n bootcamp
  kubectl wait --for=condition=complete --timeout=120s job/rds-reset -n bootcamp
  ```
  then re-run `finalDeployment`.

## Stage 3 — Deploy the frontend (`frontend/`)

### AWS resources that must already exist
- EKS cluster `final-supplementation-eks` (us-east-1) with the **AWS Load Balancer Controller** installed
- ECR repository `final-supplementation-ui`
- ACM certificate for `carloscloudengineer.com` and a Route 53 hosted zone for the domain

### Deploy

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

The script, in order:

1. Resolve the ACM certificate ARN → write into `kubernetes/values/dev.yaml`
2. Build the Docker image (SSR server, listening on port `4000`) and push it to ECR
3. Point `kubectl` at the EKS cluster
4. Ensure the `bootcamp` namespace exists
5. `helm upgrade --install` the `fp-ui` release

After it completes, the storefront is live at https://carloscloudengineer.com (the
apex DNS record is created by the backend's `aliasRecordsApplicationCreation` script).

## Stage 4 — Access deployed resources

- Frontend: https://carloscloudengineer.com/
- Backend (Swagger UI): https://api.carloscloudengineer.com/swagger-ui/index.html
- Monitoring stack:
  - Alertmanager: `kubectl port-forward svc/kube-prometheus-stack-alertmanager 9093:9093 -n monitoring`
  - Prometheus: `kubectl port-forward svc/kube-prometheus-stack-prometheus 9090:9090 -n monitoring`
  - Grafana: `kubectl get ingress -n monitoring` (access through the reported address)

---

## Teardown

- **Application** (from `backend/`): `destroyDeployment.bat` / `./destroyDeployment.sh`
  deletes all images from both ECR repositories, uninstalls the `fp-be` and `fp-ui`
  Helm releases, and removes the apex + `api.` Route 53 alias records created by
  `aliasRecordsApplicationCreation` (resolved from `deploy.env`/the hosted zone; skipped
  with a warning if no zone is found). (The out-of-band `fp-db-conn` ConfigMap is not
  removed by Helm.)
- **Infrastructure** (from `infrastructure/`): `tofu destroy -var-file="environments/admin/admin.tfvars"`.
  Ensure `kubectl` and the AWS CLI are on `PATH` — the destroy provisioners use them to
  reap the LBC-managed ALB before the VPC is torn down (see [Possible issues](#possible-issues)
  for Windows bash-interpreter caveats and orphan-ALB notes).

## Cost optimization

The infrastructure defaults to a prod-grade, highly-available layout. For a
capstone/dev account most of the spend is always-on fixed cost (NAT Gateways,
RDS Multi-AZ, EKS nodes), so the biggest savings come from trimming HA you don't
need. Opportunities, ordered by impact:

### High impact
- **Dual NAT Gateways → one (or VPC endpoints).** `modules/vpc/main.tf` provisions
  two NAT Gateways (one per AZ), each ~$32/mo fixed + ~$0.045/GB processed.
  Collapsing to one saves ~$32/mo (you lose cross-AZ egress resilience). Better:
  add VPC endpoints for S3 (gateway endpoint is **free**), ECR (api + dkr), STS,
  CloudWatch Logs, and SQS to cut NAT data-processing charges (ECR image pulls are
  the bulk).
- **RDS Multi-AZ + oversized storage.** `modules/rds/main.tf` uses `multi_az = true`
  with `allocated_storage = 100` GB. Setting `multi_az = false` roughly halves
  instance + storage cost; dropping `allocated_storage` to ~20 GB (autoscaling to
  `max_allocated_storage = 1000` still applies) avoids paying for unused gp3.
- **EKS node group: no Spot, `min_size` pinned at 2.** `modules/eks/main.tf` runs a
  single On-Demand `t3.medium` group (`min/desired = 2`, `max = 4`) ≈ $60/mo always
  on. Add a Spot capacity-type group for stateless workloads (~70% off; the
  cluster-autoscaler already supports mixed groups), allow `min_size = 1` so it can
  scale to one node when idle, and evaluate Graviton (`t4g.medium`).

### Medium impact
- **Prometheus stack running prod-grade HA.** `modules/prometheus/main.tf` runs
  Prometheus and Alertmanager at `replicas: 2` plus Grafana (~49 GB EBS, 5 stateful
  pods that can force an extra node). For a capstone, 1 replica each is plenty and
  relieves the topology-spread pressure across AZs.
- **Grafana internet-facing ALB.** Grafana gets its own internet-facing ALB
  (~$16–22/mo + LCUs). Share one ALB across Ingresses via
  `alb.ingress.kubernetes.io/group.name`, or make it `internal` and reach it via
  port-forward/VPN.
- **Lambda on x86_64.** `modules/lambda/main.tf` uses `architectures = ["x86_64"]`.
  Switching to `arm64` (Graviton) is ~20% cheaper with faster cold starts; requires
  rebuilding the `psycopg2` layer for arm64.

### Low impact / housekeeping
- **No ECR lifecycle policy.** `modules/ecr/main.tf` repos retain old/untagged
  images indefinitely at $0.10/GB-mo. Add a rule to expire untagged images after N
  days and cap retained tagged images (e.g. keep last 10).
- **EKS control plane** is a fixed ~$73/mo ($0.10/hr) — unavoidable with EKS short
  of an architectural change (ECS Fargate or a single EC2).

### Quick wins, ranked by $/effort
1. One NAT Gateway
2. RDS single-AZ + smaller storage
3. Spot / `min_size = 1` nodes
4. Single Prometheus/Alertmanager replicas
5. Shared ALB

A good follow-up is to make HA toggleable via variables (e.g. `single_nat_gateway`,
`rds_multi_az`) so prod-grade can be flipped on/off without rewriting the modules.

## Possible issues

### Non-standard Git install on Windows breaks the destroy cleanup

The destroy-time cleanup provisioners (`infrastructure/modules/prometheus/main.tf`,
`infrastructure/modules/alb-controller/main.tf`) run bash scripts. To stay cross-platform they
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
