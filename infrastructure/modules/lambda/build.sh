#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

SOURCE="lambdaPayment.py"
OUTPUT="lambdaPaymentCode.zip"

if [[ ! -f "$SOURCE" ]]; then
  echo "error: $SOURCE not found in $(pwd)" >&2
  exit 1
fi

rm -f "$OUTPUT"
zip -q "$OUTPUT" "$SOURCE"

echo "built $OUTPUT from $SOURCE"
