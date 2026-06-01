#!/usr/bin/env bash
set -euo pipefail

# Unified deployment: ingress cert -> image build/push -> EKS bootstrap -> Helm release
# TODO: check that kubectl and helm are installed beforehand

# ===================== Configuration =====================
AWS_REGION="us-east-1"
NAMESPACE="bootcamp"

# ECR_REGISTRY is derived from the authenticated AWS account in Step 0.
ECR_REPO="final-supplementation-ui"
IMAGE_NAME="final-supplementation-ui"
IMAGE_TAG="latest"

EKS_CLUSTER="final-supplementation-eks"
RELEASE="fp-ui"

# Domain comes from the shared ../deploy.env (DOMAIN). Falls back to the
# reference domain if the file or value is absent.
if [ -f ../deploy.env ]; then set -a; . ../deploy.env; set +a; fi
CERT_DOMAIN="${DOMAIN:-carloscloudengineer.com}"
DEV_VALUES="kubernetes/values/dev.yaml"

# ===== Step 0: Prompt for AWS credentials and authenticate =====
echo "AWS authentication required before deployment."
read -r -p "AWS Access Key ID: " AWS_ACCESS_KEY_ID
read -r -s -p "AWS Secret Access Key: " AWS_SECRET_ACCESS_KEY
echo
export AWS_ACCESS_KEY_ID AWS_SECRET_ACCESS_KEY
export AWS_DEFAULT_REGION="${AWS_REGION}"

echo "Verifying AWS credentials"
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text 2>/dev/null || true)
if [[ -z "${AWS_ACCOUNT_ID}" || "${AWS_ACCOUNT_ID}" == "None" ]]; then
    echo "ERROR: AWS authentication failed. Check the credentials and try again."
    exit 1
fi
echo "AWS authentication successful (account ${AWS_ACCOUNT_ID})."

# Derive the ECR registry from the authenticated account
ECR_REGISTRY="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

# ===== Step 1: Resolve the ACM certificate ARN (must run before Helm install) =====
echo "Fetching ACM certificate ARN for ${CERT_DOMAIN}"

CERT_ARN="$(aws acm list-certificates --region "${AWS_REGION}" --query "CertificateSummaryList[?DomainName=='${CERT_DOMAIN}'].CertificateArn" --output text)"

if [[ -z "${CERT_ARN}" || "${CERT_ARN}" == "None" ]]; then
    echo "ERROR: No certificate found for domain ${CERT_DOMAIN}"
    exit 1
fi

echo "Found certificate ARN: ${CERT_ARN}"

echo "Updating certificateArn field in ${DEV_VALUES}"

sed -i -E "s|^([[:space:]]*certificateArn:[[:space:]]*).*|\1\"${CERT_ARN}\"|" "${DEV_VALUES}"

echo "Updating ingress host to ${CERT_DOMAIN} in ${DEV_VALUES}"

sed -i -E "s|^([[:space:]]*host:[[:space:]]*).*|\1\"${CERT_DOMAIN}\"|" "${DEV_VALUES}"

# ===== Step 1b: Bake the domain into the frontend source (compiled into the image) =====
echo "Injecting domain into frontend build config (api.${CERT_DOMAIN})"

sed -i -E "s|(apiBaseUrl:[[:space:]]*')[^']*(')|\1https://api.${CERT_DOMAIN}\2|" src/environments/environment.ts
sed -i -E "s|(const allowedHost = ')[^']*(')|\1${CERT_DOMAIN}\2|" src/server.ts

# ===== Step 2: Build and push the image to ECR =====
echo "Login to ECR"

aws ecr get-login-password --region "${AWS_REGION}" | docker login --username AWS --password-stdin "${ECR_REGISTRY}"

echo "Building image"

docker build -t "${IMAGE_NAME}:${IMAGE_TAG}" .

echo "Tagging image"

docker tag "${IMAGE_NAME}:${IMAGE_TAG}" "${ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG}"

echo "Pushing image"

docker push "${ECR_REGISTRY}/${ECR_REPO}:${IMAGE_TAG}"

# ===== Step 3: Point kubectl at the EKS cluster =====
echo "Updating EKS configuration"

aws eks update-kubeconfig --region "${AWS_REGION}" --name "${EKS_CLUSTER}"

# ===== Step 4: Ensure the namespace exists =====
echo "Checking if namespace exist"

if ! kubectl get namespace "${NAMESPACE}" >/dev/null 2>&1; then
    echo "Namespace ${NAMESPACE} does not exist, creating it"
    kubectl create namespace "${NAMESPACE}"
else
    echo "Namespace ${NAMESPACE} already exists"
fi

# ===== Step 5: Install or upgrade the Helm release =====
echo "Checking if previous helm releases already exist on the cluster"

if ! helm list -n "${NAMESPACE}" | grep -q "${RELEASE}"; then
    echo "Release ${RELEASE} does not exist, creating it"
    helm install "${RELEASE}" --set-string ecrRepo="${ECR_REGISTRY}/${ECR_REPO}" --set-string imageTag="${IMAGE_TAG}" ./kubernetes/ -f ./kubernetes/values/common.yaml -f ./kubernetes/values/dev.yaml -n "${NAMESPACE}"
else
    echo "Release ${RELEASE} already exists. Uninstalling the current version"
    helm uninstall "${RELEASE}" -n "${NAMESPACE}"

    echo "Installing new release version with Helm"
    helm install "${RELEASE}" --set-string ecrRepo="${ECR_REGISTRY}/${ECR_REPO}" --set-string imageTag="${IMAGE_TAG}" ./kubernetes/ -f ./kubernetes/values/common.yaml -f ./kubernetes/values/dev.yaml -n "${NAMESPACE}"
fi

echo "Deployment complete."
