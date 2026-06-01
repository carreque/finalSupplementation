#!/usr/bin/env bash

# Unified deployment: SQS config -> ingress cert -> image build/push -> EKS/RDS bootstrap -> Helm release
# TODO: check that kubectl and helm are installed beforehand

# ===================== Configuration =====================
AWS_REGION="us-east-1"
NAMESPACE="bootcamp"

# ECR_REGISTRY is derived from the authenticated AWS account in Step 0.
ECR_REPO="final-supplementation-be"
IMAGE_NAME="final-supplementation-be"
IMAGE_TAG="latest"

EKS_CLUSTER="final-supplementation-eks"
RELEASE="fp-be"

RDS_INSTANCE_ID="final-supplementation"
RDS_DATABASE="final_supplementation"
BOOTSTRAP_SECRET="rds-bootstrap-credentials"
BOOTSTRAP_JOB="rds-bootstrap"
SEED_JOB="rds-seed"
SEED_CONFIGMAP="fp-seed"
DATA_SQL="src/main/resources/data.sql"
DB_CONN_CONFIGMAP="fp-db-conn"

SQS_QUEUE_NAME="payment-process-sqs.fifo"
PROPS_FILE="src/main/resources/application.properties"
PROPERTY_KEY="aws.sqs.queue-url"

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
export AWS_DEFAULT_REGION="$AWS_REGION"

echo "Verifying AWS credentials"
AWS_ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text 2>/dev/null)
if [ -z "$AWS_ACCOUNT_ID" ] || [ "$AWS_ACCOUNT_ID" = "None" ]; then
    echo "ERROR: AWS authentication failed. Check the credentials and try again."
    exit 1
fi
echo "AWS authentication successful (account $AWS_ACCOUNT_ID)."

# Derive the ECR registry from the authenticated account
ECR_REGISTRY="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

# ===== Step 1: Populate SQS queue URL (must run before the image is built) =====
echo "Looking up SQS queue URL for $SQS_QUEUE_NAME in region $AWS_REGION"

QUEUE_URL=$(aws sqs get-queue-url \
    --queue-name "$SQS_QUEUE_NAME" \
    --region "$AWS_REGION" \
    --query "QueueUrl" \
    --output text 2>/dev/null)

if [ -z "$QUEUE_URL" ] || [ "$QUEUE_URL" = "None" ]; then
    echo "ERROR: SQS queue $SQS_QUEUE_NAME not found in region $AWS_REGION"
    exit 1
fi

echo "Found queue URL: $QUEUE_URL"

if [ ! -f "$PROPS_FILE" ]; then
    echo "ERROR: Properties file $PROPS_FILE not found"
    exit 1
fi

echo "Updating $PROPERTY_KEY in $PROPS_FILE"

KEY_RE="${PROPERTY_KEY//./\\.}"

if grep -q "^${KEY_RE}=" "$PROPS_FILE"; then
    sed -i.bak "s#^${KEY_RE}=.*#${PROPERTY_KEY}=${QUEUE_URL}#" "$PROPS_FILE"
    rm -f "${PROPS_FILE}.bak"
else
    if [ -n "$(tail -c1 "$PROPS_FILE")" ]; then
        echo "" >> "$PROPS_FILE"
    fi
    echo "${PROPERTY_KEY}=${QUEUE_URL}" >> "$PROPS_FILE"
fi

# ===== Step 2: Resolve the ACM certificate ARN (must run before Helm install) =====
echo "Fetching ACM certificate ARN for $CERT_DOMAIN"

CERT_ARN=$(aws acm list-certificates --region "$AWS_REGION" \
    --query "CertificateSummaryList[?DomainName=='$CERT_DOMAIN'].CertificateArn" \
    --output text)

if [ -z "$CERT_ARN" ]; then
    echo "ERROR: No certificate found for domain $CERT_DOMAIN"
    exit 1
fi

echo "Found certificate ARN: $CERT_ARN"

echo "Updating certificateArn field in $DEV_VALUES"

sed -i -E "s|^([[:space:]]*certificateArn:[[:space:]]*).*|\1\"$CERT_ARN\"|" "$DEV_VALUES"

echo "Updating serviceAccount.roleArn account ID in $DEV_VALUES"

sed -i -E "s|(arn:aws:iam::)[0-9]{12}(:role/final-supplementation-app-rds-role)|\1${AWS_ACCOUNT_ID}\2|" "$DEV_VALUES"

echo "Updating ingress host to api.$CERT_DOMAIN in $DEV_VALUES"

# Scope to the ingress: block so the db.host line is left untouched
sed -i -E "/^ingress:/,/^[^[:space:]]/ s|^([[:space:]]*host:[[:space:]]*).*|\1\"api.$CERT_DOMAIN\"|" "$DEV_VALUES"

# ===== Step 3: Build and push the image to ECR =====
echo "Login to ECR"

aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$ECR_REGISTRY"

echo "Building image"

docker build -t "$IMAGE_NAME:$IMAGE_TAG" .

echo "Tagging image"

docker tag "$IMAGE_NAME:$IMAGE_TAG" "$ECR_REGISTRY/$ECR_REPO:$IMAGE_TAG"

echo "Pushing image"

docker push "$ECR_REGISTRY/$ECR_REPO:$IMAGE_TAG"

# ===== Step 4: Point kubectl at the EKS cluster =====
echo "Updating EKS configuration"

aws eks update-kubeconfig --region "$AWS_REGION" --name "$EKS_CLUSTER"

# ===== Step 5: Ensure the namespace exists =====
echo "Checking if namespace exist"

if ! kubectl get namespace "$NAMESPACE" >/dev/null 2>&1; then
    echo "Namespace $NAMESPACE does not exist, creating it"
    kubectl create namespace "$NAMESPACE"
else
    echo "Namespace $NAMESPACE already exists"
fi

# ===== Step 6: Bootstrap RDS (granting rds_iam to master user) =====
echo "Bootstrapping RDS (granting rds_iam to master user)"

SECRET_ARN=$(aws rds describe-db-instances \
    --db-instance-identifier "$RDS_INSTANCE_ID" \
    --query 'DBInstances[0].MasterUserSecret.SecretArn' \
    --output text)

if [ -z "$SECRET_ARN" ] || [ "$SECRET_ARN" = "None" ]; then
    echo "ERROR: RDS instance $RDS_INSTANCE_ID has no managed master user secret. Is manage_master_user_password enabled?"
    exit 1
fi

RDS_ENDPOINT=$(aws rds describe-db-instances \
    --db-instance-identifier "$RDS_INSTANCE_ID" \
    --query 'DBInstances[0].Endpoint.Address' \
    --output text)

SECRET_JSON=$(aws secretsmanager get-secret-value \
    --secret-id "$SECRET_ARN" \
    --query 'SecretString' \
    --output text)

DB_USERNAME=$(echo "$SECRET_JSON" | jq -r '.username')
DB_PASSWORD=$(echo "$SECRET_JSON" | jq -r '.password')

kubectl create secret generic "$BOOTSTRAP_SECRET" \
    --namespace "$NAMESPACE" \
    --from-literal=PGHOST="$RDS_ENDPOINT" \
    --from-literal=PGPORT="5432" \
    --from-literal=PGDATABASE="$RDS_DATABASE" \
    --from-literal=PGUSER="$DB_USERNAME" \
    --from-literal=PGPASSWORD="$DB_PASSWORD" \
    --from-literal=PGSSLMODE="require" \
    --dry-run=client -o yaml | kubectl apply -f -

# Persistent, non-secret DB connection params for the IAM-auth jobs (seed/reset).
# Built from the live RDS endpoint so the job YAMLs never hardcode it. Kept across runs
# so the manual reset job can run any time after a deploy.
kubectl create configmap "$DB_CONN_CONFIGMAP" \
    --namespace "$NAMESPACE" \
    --from-literal=PGHOST="$RDS_ENDPOINT" \
    --from-literal=PGPORT="5432" \
    --from-literal=PGDATABASE="$RDS_DATABASE" \
    --from-literal=PGUSER="$DB_USERNAME" \
    --from-literal=PGSSLMODE="require" \
    --from-literal=AWS_REGION="$AWS_REGION" \
    --dry-run=client -o yaml | kubectl apply -f -

kubectl delete job "$BOOTSTRAP_JOB" -n "$NAMESPACE" --ignore-not-found
kubectl apply -f ./kubernetes/bootstrap/rds-bootstrap-job.yaml -n "$NAMESPACE"

if kubectl wait --for=condition=complete --timeout=180s "job/$BOOTSTRAP_JOB" -n "$NAMESPACE"; then
    kubectl logs -n "$NAMESPACE" "job/$BOOTSTRAP_JOB" --tail=20 || true
else
    echo "WARNING: rds-bootstrap did not report completion. The grant may already have been applied on a previous run. Logs:"
    kubectl logs -n "$NAMESPACE" "job/$BOOTSTRAP_JOB" --tail=200 || true
    echo "Continuing with deployment."
fi

kubectl delete job "$BOOTSTRAP_JOB" -n "$NAMESPACE" --ignore-not-found
kubectl delete secret "$BOOTSTRAP_SECRET" -n "$NAMESPACE" --ignore-not-found

# ===== Step 7: Install or upgrade the Helm release =====
echo "Checking if previous helm releases already exist on the cluster"

if ! helm list -n "$NAMESPACE" | grep -q "$RELEASE"; then
    echo "Release $RELEASE does not exist, creating it"
    helm install "$RELEASE" \
        --set-string ecrRepo="$ECR_REGISTRY/$ECR_REPO" \
        --set-string imageTag="$IMAGE_TAG" \
        ./kubernetes/ \
        -f ./kubernetes/values/common.yaml \
        -f ./kubernetes/values/dev.yaml \
        -n "$NAMESPACE"
else
    echo "Release $RELEASE already exists. Uninstalling the current version"
    helm uninstall "$RELEASE" -n "$NAMESPACE"

    echo "Installing new release version with Helm"
    helm install "$RELEASE" \
        --set-string ecrRepo="$ECR_REGISTRY/$ECR_REPO" \
        --set-string imageTag="$IMAGE_TAG" \
        ./kubernetes/ \
        -f ./kubernetes/values/common.yaml \
        -f ./kubernetes/values/dev.yaml \
        -n "$NAMESPACE"
fi

# ===== Step 8: Seed the database once (after the schema exists) =====
# App pods create the schema via ddl-auto=update; they no longer seed (sql.init.mode=never).
# Seeding runs here as a single writer so the 2 replicas cannot race on data.sql.
echo "Waiting for the deployment to become available"
if ! kubectl rollout status deployment/"$RELEASE" -n "$NAMESPACE" --timeout=300s; then
    echo "ERROR: Deployment $RELEASE did not become available. Skipping seed. Check pod logs:"
    kubectl get pods -n "$NAMESPACE" -l app="$RELEASE"
    exit 1
fi

echo "Publishing data.sql as configmap $SEED_CONFIGMAP"
kubectl create configmap "$SEED_CONFIGMAP" --from-file=data.sql="$DATA_SQL" -n "$NAMESPACE" --dry-run=client -o yaml | kubectl apply -f -

echo "Running seed job $SEED_JOB"
kubectl delete job "$SEED_JOB" -n "$NAMESPACE" --ignore-not-found
kubectl apply -f ./kubernetes/bootstrap/rds-seed-job.yaml -n "$NAMESPACE"

if kubectl wait --for=condition=complete --timeout=180s "job/$SEED_JOB" -n "$NAMESPACE"; then
    kubectl logs -n "$NAMESPACE" "job/$SEED_JOB" --tail=20 || true
else
    echo "WARNING: seed job did not report completion. Logs:"
    kubectl logs -n "$NAMESPACE" "job/$SEED_JOB" --tail=200 || true
fi

echo "Cleaning up seed resources"
kubectl delete job "$SEED_JOB" -n "$NAMESPACE" --ignore-not-found
kubectl delete configmap "$SEED_CONFIGMAP" -n "$NAMESPACE" --ignore-not-found

echo "Deployment complete."
