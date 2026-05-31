# Final Supplementation — Backend

Spring Boot REST API for a supplements / clothing store (products, cart, orders,
checkout). Runs locally against a PostgreSQL container and deploys to AWS EKS with
RDS PostgreSQL, an ALB ingress, and Prometheus metrics.

## Tech stack

- Java 17, Spring Boot 4.1.0-SNAPSHOT, Maven (wrapper included)
- PostgreSQL via Spring Data JPA / Hibernate
- Springdoc OpenAPI (Swagger UI)
- Spring Boot Actuator + Micrometer / Prometheus
- AWS SDK v2 (SQS for payment processing, RDS IAM authentication)
- Docker, Kubernetes (Helm chart in `kubernetes/`), AWS EKS / RDS / ECR / ALB

## Profiles & ports

| Profile | When | DB | Schema / seed | Checkout |
|---|---|---|---|---|
| `local` (default) | local dev | PostgreSQL container | `create-drop` + `data.sql` each start | settled locally (no SQS/Lambda) |
| `prod` | EKS | RDS (IAM auth) | `update`, seeded once by a Job | publishes to SQS |

Ports: application `8080` locally (`8280` in prod via `SERVER_PORT`); actuator/management always `18280`.

---

## Running locally

### Prerequisites
- JDK 17
- Docker (for the PostgreSQL container)

The default profile is `local`, so no profile needs to be set. The local datasource
defaults (`localdatabase`, user/password `postgres`/`postgres`, port `5432`) match
`docker-compose.yaml`.

### Steps

1. **Start PostgreSQL:**
   ```
   docker compose up -d
   ```

2. **Run the app:**
   ```
   ./mvnw spring-boot:run            # Linux/macOS
   mvnw.cmd spring-boot:run          # Windows
   ```
   On startup Hibernate recreates the schema (`create-drop`) and `data.sql` seeds
   demo products, clothes and orders.

3. **Use it:**
   - Swagger UI: http://localhost:8080/swagger-ui/index.html
   - Actuator health: http://localhost:18280/actuator/health

### Build / test

```
./mvnw test                         # unit tests
./mvnw clean package                # builds target/finalSupplementation-0.0.1-SNAPSHOT.jar
```

To stop and wipe the local DB: `docker compose down -v`.

---

## Deploying to the AWS infrastructure

### Required tools (local machine)
- AWS CLI v2 (installed; the scripts prompt for credentials — see below)
- Docker, kubectl, Helm

### AWS authentication
The deployment and teardown scripts **prompt for your AWS Access Key ID and Secret Access
Key**, then verify them with `aws sts get-caller-identity` before running any AWS command. You do not need a pre-configured AWS CLI profile; the
credentials are used only for that shell session (region defaults to `us-east-1`). The
**account ID is derived automatically** from the supplied credentials — the ECR registry,
the service-account `roleArn`, and (via the IaC) every account-scoped ARN follow whichever
account you authenticate as.

### AWS resources that must already exist
These scripts deploy the app onto existing infrastructure; they do **not** create it:

- EKS cluster `final-supplementation-eks` (us-east-1) with the **AWS Load Balancer Controller** installed
- RDS PostgreSQL instance `final-supplementation` (database `final_supplementation`) with a managed master-user secret (`manage_master_user_password`) and **IAM authentication** enabled
- ECR repositories `final-supplementation-be` and `final-supplementation-ui`
- IAM role `final-supplementation-app-rds-role` (IRSA, with `rds-db:connect`) for the `fp-be` service account
- ACM certificate for `carloscloudengineer.com` and a Route 53 hosted zone for the domain
- SQS FIFO queue `payment-process-sqs.fifo`
- *(optional)* `kube-prometheus-stack` in the `monitoring` namespace for `ServiceMonitor` scraping

### Deploy

Run the unified script from the `backend/` directory:

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

It performs, in order:

1. Resolve the SQS queue URL → write into `application.properties`
2. Resolve the ACM certificate ARN → write into `kubernetes/values/dev.yaml`
3. Build the Docker image and push it to ECR
4. Point `kubectl` at the EKS cluster
5. Ensure the `bootcamp` namespace exists
6. Bootstrap RDS: grant `rds_iam` to the master user and create the `fp-db-conn` connection ConfigMap
7. `helm install`/upgrade the `fp-be` release
8. Wait for rollout, then seed the database **once** via a single-writer Job

After it completes:
- API: https://api.carloscloudengineer.com
- Swagger UI: https://api.carloscloudengineer.com/swagger-ui/index.html

### Database seeding & reset (deployed)

- Seeding is automatic (step 8) and **idempotent** — it only inserts when the DB is
  empty, so redeploys keep existing data.
- To wipe and re-seed a clean set (destructive, **manual**):
  ```
  kubectl apply -f kubernetes/bootstrap/rds-reset-job.yaml -n bootcamp
  kubectl wait --for=condition=complete --timeout=120s job/rds-reset -n bootcamp
  ```
  then re-run `finalDeployment`. See `docs/concurrencySharedDB.md` for the rationale
  (single-writer seeding on a shared DB, IAM-token auth for the jobs).

### Supporting scripts (run as needed)

| Script | Purpose |
|---|---|
| `aliasRecordsApplicationCreation.{bat,sh}` | Route 53 alias records (apex + `api.` → ALB) |
| `ingressConfiguration.{bat,sh}` | Resolve/attach the ACM certificate for the ingress |
| `sqsPopulation.{bat,sh}` | Populate the SQS queue URL |
| `deploymentAutomation.{bat,sh}` | Earlier all-in-one deploy (superseded by `finalDeployment`) |

### Teardown

```
destroyDeployment.bat               # Windows
./destroyDeployment.sh              # Linux/macOS
```

Deletes all images from both ECR repositories and uninstalls the `fp-be` and `fp-ui`
Helm releases. Note: the out-of-band `fp-db-conn` ConfigMap is not removed by Helm.
