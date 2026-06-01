#!/usr/bin/env bash

# ===================== Configuration =====================
AWS_REGION="us-east-1"
NAMESPACE="bootcamp"
EKS_CLUSTER="final-supplementation-eks"

ECR_REPO_BE="final-supplementation-be"
ECR_REPO_UI="final-supplementation-ui"

RELEASE_BE="fp-be"
RELEASE_UI="fp-ui"

# Domain + hosted zone come from the shared ../deploy.env (DOMAIN, HOSTED_ZONE_ID),
# matching aliasRecordsApplicationCreation. Falls back to the reference domain.
if [ -f ../deploy.env ]; then set -a; . ../deploy.env; set +a; fi
DOMAIN="${DOMAIN:-carloscloudengineer.com}"

# ===================== Subroutines =====================
delete_images() {
    repo="$1"
    echo "Deleting all images in ECR repository $repo"
    ids=$(aws ecr list-images --repository-name "$repo" --region "$AWS_REGION" --query 'imageIds[*]' --output json 2>/dev/null) || {
        echo "Could not list images for $repo (does the repository exist?)"
        return 0
    }
    if [ -z "$ids" ] || [ "$ids" = "[]" ]; then
        echo "No images to delete in $repo"
        return 0
    fi
    aws ecr batch-delete-image --repository-name "$repo" --region "$AWS_REGION" --image-ids "$ids" >/dev/null
    echo "Deleted images from $repo"
}

# Deletes the Route53 A-alias record created by aliasRecordsApplicationCreation.
# Reads the live record set back from Route53 and deletes it verbatim, so the
# exact alias target is matched even after the ALB has already been torn down.
delete_alias() {
    record_name="$1"
    echo "Looking up Route53 A record for $record_name"
    rrset=$(aws route53 list-resource-record-sets \
        --hosted-zone-id "$HOSTED_ZONE_ID" \
        --query "ResourceRecordSets[?Name=='${record_name}.' && Type=='A'] | [0]" \
        --output json)
    if [ -z "$rrset" ] || [ "$rrset" = "null" ]; then
        echo "No A record found for $record_name; skipping"
        return 0
    fi
    change_file=$(mktemp)
    cat > "$change_file" <<EOF
{ "Changes": [ { "Action": "DELETE", "ResourceRecordSet": $rrset } ] }
EOF
    echo "Deleting alias record $record_name"
    aws route53 change-resource-record-sets \
        --hosted-zone-id "$HOSTED_ZONE_ID" \
        --change-batch "file://$change_file"
    rc=$?
    rm -f "$change_file"
    return $rc
}

# ===================== Confirmation =====================
echo "This will DELETE every image in ECR repos $ECR_REPO_BE and $ECR_REPO_UI,"
echo "and UNINSTALL Helm releases $RELEASE_BE and $RELEASE_UI from namespace $NAMESPACE."
read -r -p "Type YES to continue: " CONFIRM
case "$CONFIRM" in
    [Yy][Ee][Ss]) ;;
    *) echo "Aborted."; exit 0 ;;
esac

# ===== Prompt for AWS credentials and authenticate =====
echo "AWS authentication required before teardown."
read -r -p "AWS Access Key ID: " AWS_ACCESS_KEY_ID
read -r -s -p "AWS Secret Access Key: " AWS_SECRET_ACCESS_KEY
echo
export AWS_ACCESS_KEY_ID AWS_SECRET_ACCESS_KEY
export AWS_DEFAULT_REGION="$AWS_REGION"

echo "Verifying AWS credentials"
if ! aws sts get-caller-identity >/dev/null 2>&1; then
    echo "ERROR: AWS authentication failed. Check the credentials and try again."
    exit 1
fi
echo "AWS authentication successful."

# ===== Point kubectl/helm at the EKS cluster =====
echo "Updating EKS configuration"
aws eks update-kubeconfig --region "$AWS_REGION" --name "$EKS_CLUSTER"

# ===== Step 1: Delete all images in each ECR repository =====
delete_images "$ECR_REPO_BE"
delete_images "$ECR_REPO_UI"

# ===== Step 2: Uninstall the Helm releases =====
echo "Uninstalling Helm release $RELEASE_BE"
helm uninstall "$RELEASE_BE" -n "$NAMESPACE"

echo "Uninstalling Helm release $RELEASE_UI"
helm uninstall "$RELEASE_UI" -n "$NAMESPACE"

# ===== Step 3: Delete the Route53 alias records created by aliasRecordsApplicationCreation =====
if [ -n "${HOSTED_ZONE_ID:-}" ]; then
    echo "Using hosted zone ID from deploy.env: $HOSTED_ZONE_ID"
else
    echo "Looking up Route53 hosted zone for $DOMAIN"
    HOSTED_ZONE_ID=$(aws route53 list-hosted-zones-by-name \
        --dns-name "$DOMAIN" \
        --query "HostedZones[?Name=='$DOMAIN.'].Id | [0]" \
        --output text)
    HOSTED_ZONE_ID="${HOSTED_ZONE_ID#/hostedzone/}"
fi

if [ -z "$HOSTED_ZONE_ID" ] || [ "$HOSTED_ZONE_ID" = "None" ]; then
    echo "WARNING: Could not resolve a hosted zone for $DOMAIN; skipping Route53 record cleanup."
else
    echo "Hosted zone ID: $HOSTED_ZONE_ID"
    delete_alias "$DOMAIN"
    delete_alias "api.$DOMAIN"
fi

echo "Teardown complete."
