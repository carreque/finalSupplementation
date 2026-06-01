#!/usr/bin/env bash

# Domain + hosted zone come from the shared ../deploy.env (DOMAIN, HOSTED_ZONE_ID).
if [ -f ../deploy.env ]; then set -a; . ../deploy.env; set +a; fi
DOMAIN="${DOMAIN:-carloscloudengineer.com}"
LB_NAME_PREFIX="k8s-bootcampdev"
AWS_REGION="us-east-1"

# ===== Prompt for AWS credentials and authenticate =====
echo "AWS authentication required."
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

if [ -n "${HOSTED_ZONE_ID:-}" ]; then
    echo "Using hosted zone ID from deploy.env: $HOSTED_ZONE_ID"
else
    echo "Looking up Route53 hosted zone for $DOMAIN"

    HOSTED_ZONE_ID=$(aws route53 list-hosted-zones-by-name \
        --dns-name "$DOMAIN" \
        --query "HostedZones[?Name=='$DOMAIN.'].Id | [0]" \
        --output text)

    if [ -z "$HOSTED_ZONE_ID" ] || [ "$HOSTED_ZONE_ID" = "None" ]; then
        echo "ERROR: Hosted zone for $DOMAIN not found"
        exit 1
    fi

    HOSTED_ZONE_ID="${HOSTED_ZONE_ID#/hostedzone/}"
fi
echo "Hosted zone ID: $HOSTED_ZONE_ID"

echo "Looking up ELB matching prefix $LB_NAME_PREFIX"

read -r ELB_DNS_RAW ELB_ZONE_ID <<< "$(aws elbv2 describe-load-balancers \
    --query "LoadBalancers[?starts_with(LoadBalancerName, '$LB_NAME_PREFIX')] | [0].[DNSName, CanonicalHostedZoneId]" \
    --output text)"

if [ -z "$ELB_DNS_RAW" ] || [ "$ELB_DNS_RAW" = "None" ]; then
    echo "ERROR: No ELB found with name starting with $LB_NAME_PREFIX"
    exit 1
fi

ELB_DNS="dualstack.$ELB_DNS_RAW"
echo "Found ELB: $ELB_DNS"
echo "ELB canonical hosted zone ID: $ELB_ZONE_ID"

ensure_alias() {
    local RECORD_NAME="$1"
    echo "Upserting alias $RECORD_NAME pointing to $ELB_DNS"

    local CHANGE_FILE
    CHANGE_FILE=$(mktemp)

    cat > "$CHANGE_FILE" <<EOF
{
  "Changes": [{
    "Action": "UPSERT",
    "ResourceRecordSet": {
      "Name": "$RECORD_NAME",
      "Type": "A",
      "AliasTarget": {
        "HostedZoneId": "$ELB_ZONE_ID",
        "DNSName": "$ELB_DNS",
        "EvaluateTargetHealth": true
      }
    }
  }]
}
EOF

    aws route53 change-resource-record-sets \
        --hosted-zone-id "$HOSTED_ZONE_ID" \
        --change-batch "file://$CHANGE_FILE"
    local RC=$?

    rm -f "$CHANGE_FILE"
    return $RC
}

ensure_alias "$DOMAIN" || exit 1
ensure_alias "api.$DOMAIN" || exit 1

echo "Done."
