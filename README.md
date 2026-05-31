# Final Supplementation — Capstone

The repository has three parts, each with its own detailed README:

| Folder | What it is | Details |
|---|---|---|
| [`backend/`](backend/README.md) | Spring Boot REST API (Java 17, PostgreSQL, SQS, Prometheus) | [backend/README.md](backend/README.md) |
| [`frontend/`](frontend/README.md) | Angular 21 SSR storefront (Bootstrap 5) | [frontend/README.md](frontend/README.md) |
| [`infrastructure/`](infrastructure/README.md) | OpenTofu / Terraform IaC (VPC, EKS, RDS, ECR, SQS, Lambda, add-ons) | [infrastructure/README.md](infrastructure/README.md) |

Architecture diagram: `diagramaEntregable.png` · Demo: `VideoDemo.mp4`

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

---

## Part 1 — Run the application locally

Local mode needs no AWS. The backend runs against a PostgreSQL container; the
frontend's `ng serve` talks to it at `http://localhost:8080`.

### Prerequisites
- JDK 17, Docker
- Node.js 20+ and npm 10+

### Steps

1. **Start the backend** (from `backend/`):
   ```
   docker compose up -d                 # PostgreSQL container
   mvnw.cmd spring-boot:run              # Windows  (./mvnw spring-boot:run on Linux/macOS)
   ```
   On startup Hibernate recreates the schema (`create-drop`) and `data.sql` seeds
   demo data. Verify:
   - Swagger UI: http://localhost:8080/swagger-ui/index.html
   - Health: http://localhost:18280/actuator/health

2. **Start the frontend** (from `frontend/`):
   ```
   npm install
   npm start                            # ng serve
   ```
   Open http://localhost:4200/ — it hot-reloads and calls the local backend.

To stop and wipe the local DB: `docker compose down -v` (in `backend/`).

See [`backend/README.md`](backend/README.md) and [`frontend/README.md`](frontend/README.md)
for build/test commands and the production SSR preview.

---

## Part 2 — Deploy to AWS EKS

Deployment happens in three stages, **in this order**: provision the
infrastructure, deploy the backend, then deploy the frontend.

### Required tools (local machine)
- OpenTofu (`tofu`) or Terraform
- AWS CLI v2, Docker, `kubectl`, Helm

> All deploy scripts and the IaC use region **`us-east-1`**. The backend/frontend
> scripts prompt for your AWS Access Key ID and Secret Access Key, then verify them
> with `aws sts get-caller-identity` — no pre-configured AWS profile is required.
> The **account ID is derived automatically** from those credentials (the scripts read
> it from `sts get-caller-identity`; the IaC uses `data.aws_caller_identity.current`),
> so the deployment targets whichever account you authenticate as.

### Stage 1 — Provision infrastructure (`infrastructure/`)

Creates the VPC, EKS cluster `final-supplementation-eks`, RDS, ECR repositories,
SQS, the payment Lambda, and in-cluster add-ons (AWS Load Balancer Controller,
EBS CSI driver, cluster autoscaler, `kube-prometheus-stack`).

1. Create `terraform.tfvars` with the required secrets (AWS keys, Grafana password,
   Alertmanager SMTP settings) — see [infrastructure/README.md](infrastructure/README.md#required-variables). **Do not commit it.**

2. Apply:
   ```bash
   tofu init                                                    # first run only
   tofu plan  -var-file="environments/admin/admin.tfvars"       # review
   tofu apply -var-file="environments/admin/admin.tfvars"       # provision (~creates EKS, RDS, ECR, add-ons)
   ```

This stage also implies the supporting resources the app scripts expect:
ACM certificate + Route 53 hosted zone for `carloscloudengineer.com`, the
`final-supplementation-be` / `final-supplementation-ui` ECR repos, the
`final-supplementation-app-rds-role` IRSA role, and the
`payment-process-sqs.fifo` queue.

### Stage 2 — Deploy the backend (`backend/`)

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

The script: resolves the SQS URL & ACM ARN into config → builds and pushes the
Docker image to ECR → targets the EKS cluster → ensures the `bootcamp` namespace
→ bootstraps RDS IAM auth + the `fp-db-conn` ConfigMap → `helm upgrade --install`
the `fp-be` release → waits for rollout → seeds the DB **once** via an idempotent
single-writer Job.

After it completes:
- API: https://api.carloscloudengineer.com
- Swagger UI: https://api.carloscloudengineer.com/swagger-ui/index.html

Then create the Route 53 alias records (apex + `api.` → ALB):
```
aliasRecordsApplicationCreation.bat     # Windows  (./aliasRecordsApplicationCreation.sh on Linux/macOS)
```

### Stage 3 — Deploy the frontend (`frontend/`)

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

The script: resolves the ACM ARN → builds and pushes the SSR Docker image
(listening on `:4000`) to ECR → targets the EKS cluster → ensures the `bootcamp`
namespace → `helm upgrade --install` the `fp-ui` release.

After it completes, the storefront is live at https://carloscloudengineer.com.

---

## Teardown

- **Application** (from `backend/`): `destroyDeployment.bat` / `./destroyDeployment.sh`
  removes the ECR images and uninstalls both the `fp-be` and `fp-ui` Helm releases.
  (The out-of-band `fp-db-conn` ConfigMap is not removed by Helm.)
- **Infrastructure** (from `infrastructure/`): `tofu destroy -var-file="environments/admin/admin.tfvars"`. Ensure `kubectl` and
  the AWS CLI are on `PATH` — the destroy provisioners use them to reap the
  LBC-managed ALB before the VPC is torn down. See
  [infrastructure/README.md](infrastructure/README.md#possible-issues) for Windows
  bash-interpreter caveats and orphan-ALB notes.
