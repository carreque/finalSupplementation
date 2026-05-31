# final-supplementation-ui

Angular 21 server-side-rendered (SSR) storefront for the Final Supplementation app
(supplements + clothing catalog, cart, checkout, orders). It calls the Spring Boot
backend, runs locally with `ng serve`, and deploys to AWS EKS behind an ALB ingress.

## Tech stack

- Angular 21 (standalone components, SSR via `@angular/ssr` + Express)
- Bootstrap 5
- Vitest for unit tests
- Docker, Kubernetes (Helm chart in `kubernetes/`), AWS EKS / ECR / ALB

## Environments

The API base URL is chosen at build time from `src/environments/`:

| Build | File | `apiBaseUrl` |
|---|---|---|
| development (default `ng serve`) | `environment.development.ts` | `http://localhost:8080` |
| production (`ng build`) | `environment.ts` | `https://api.carloscloudengineer.com` |

---

## Running locally

### Prerequisites
- Node.js 20+ and npm 10+
- The backend running locally on `http://localhost:8080` (see `../backend/README.md`)

### Steps

1. **Install dependencies:**
   ```
   npm install
   ```

2. **Start the dev server:**
   ```
   npm start            # alias for `ng serve`
   ```
   Open http://localhost:4200/. It hot-reloads on source changes and calls the local
   backend at `http://localhost:8080` (from `environment.development.ts`).

### Build / test

```
npm test                 # unit tests (Vitest)
npm run build            # production build into dist/ (SSR client + server bundles)
```

To preview the production SSR server locally:

```
npm run build
npm run serve:ssr:final-supplementation-ui   # serves on http://localhost:4000
```

---

## Deploying to the AWS infrastructure

### Required tools (local machine)
- AWS CLI v2 (installed; the script prompts for credentials — see below)
- Docker, kubectl, Helm

### AWS authentication
The deployment script **prompts for your AWS Access Key ID and Secret Access Key**,
then verifies them with `aws sts get-caller-identity` before running any AWS command. You do not need a pre-configured AWS CLI profile; the credentials
are used only for that shell session (region defaults to `us-east-1`). The **account ID is
derived automatically** from the supplied credentials, so the ECR registry follows whichever
account you authenticate as.

### AWS resources that must already exist
The script deploys onto existing infrastructure; it does **not** create it:

- EKS cluster `final-supplementation-eks` (us-east-1) with the **AWS Load Balancer Controller** installed
- ECR repository `final-supplementation-ui`
- ACM certificate for `carloscloudengineer.com` and a Route 53 hosted zone for the domain

### Deploy

Run from the `frontend/` directory:

```
finalDeployment.bat                 # Windows
./finalDeployment.sh                # Linux/macOS
```

It performs, in order:

1. Resolve the ACM certificate ARN → write into `kubernetes/values/dev.yaml`
2. Build the Docker image (SSR server, listening on port 4000) and push it to ECR
3. Point `kubectl` at the EKS cluster
4. Ensure the `bootcamp` namespace exists
5. `helm install`/upgrade the `fp-ui` release

After it completes, the storefront is served at https://carloscloudengineer.com. The apex
DNS record is created by the backend's `aliasRecordsApplicationCreation.{bat,sh}` script.

### Teardown
The frontend's `fp-ui` Helm release and its ECR images are removed by the backend's
`destroyDeployment.{bat,sh}` script (it tears down both `fp-be` and `fp-ui`).
