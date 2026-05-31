#!/usr/bin/env bash

# ===================== Configuration =====================
AWS_REGION="us-east-1"
NAMESPACE="bootcamp"
EKS_CLUSTER="final-supplementation-eks"

ECR_REPO_BE="final-supplementation-be"
ECR_REPO_UI="final-supplementation-ui"

RELEASE_BE="fp-be"
RELEASE_UI="fp-ui"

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

echo "Teardown complete."
