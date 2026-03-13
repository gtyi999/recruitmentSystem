#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="${1:-recruitment}"

kubectl create namespace "${NAMESPACE}" --dry-run=client -o yaml | kubectl apply -f -

kubectl apply -n "${NAMESPACE}" -f ../k8s/backend-configmap.yaml
kubectl apply -n "${NAMESPACE}" -f ../k8s/frontend-configmap.yaml

echo "Please create secret from backend-secret.example.yaml before deployment:"
echo "kubectl apply -n ${NAMESPACE} -f ../k8s/backend-secret.example.yaml"

kubectl apply -n "${NAMESPACE}" -f ../k8s/backend-deployment.yaml
kubectl apply -n "${NAMESPACE}" -f ../k8s/backend-service.yaml
kubectl apply -n "${NAMESPACE}" -f ../k8s/frontend-deployment.yaml
kubectl apply -n "${NAMESPACE}" -f ../k8s/frontend-service.yaml

kubectl rollout status deployment/recruitment-backend -n "${NAMESPACE}"
kubectl rollout status deployment/recruitment-frontend -n "${NAMESPACE}"

echo "Deployment completed in namespace ${NAMESPACE}."

