#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="${1:-recruitment}"

kubectl rollout undo deployment/recruitment-backend -n "${NAMESPACE}"
kubectl rollout undo deployment/recruitment-frontend -n "${NAMESPACE}"

kubectl rollout status deployment/recruitment-backend -n "${NAMESPACE}"
kubectl rollout status deployment/recruitment-frontend -n "${NAMESPACE}"

echo "Rollback completed in namespace ${NAMESPACE}."

