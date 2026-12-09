#!/usr/bin/env bash
# Kubernetes mode: Minikube + the app on Kubernetes. SonarQube is stopped to free RAM.
# Do not push in this mode: the pipeline needs SonarQube.
cd "$(dirname "$0")/.."

echo "=== Stopping SonarQube ==="
docker stop sonarqube

echo "=== Starting Minikube ==="
minikube start
kubectl get nodes

if ! kubectl get namespace devops >/dev/null 2>&1; then
    echo "=== Namespace devops missing: deploying the app ==="
    [ -f k8s-app/mysql/secret.yaml ] || cp k8s-app/mysql/secret.example.yaml k8s-app/mysql/secret.yaml
    kubectl apply -f k8s-app/namespace.yaml
    kubectl apply -f k8s-app/mysql/secret.yaml -f k8s-app/mysql/configmap.yaml -f k8s-app/mysql/pv.yaml \
                  -f k8s-app/mysql/pvc.yaml -f k8s-app/mysql/deployment.yaml -f k8s-app/mysql/service.yaml
    kubectl apply -f k8s-app/backend/
    kubectl apply -f k8s-app/frontend/
fi

echo "=== Waiting for the Pods ==="
kubectl rollout status deployment/mysql -n devops --timeout=300s
kubectl rollout status deployment/spring-backend -n devops --timeout=300s
kubectl rollout status deployment/frontend -n devops --timeout=300s
kubectl get all -n devops

echo "=== Port-forwards ==="
pkill -f "kubectl port-forward" 2>/dev/null
nohup kubectl port-forward service/frontend 30080:4200 -n devops > /tmp/pf-front.log 2>&1 &
nohup kubectl port-forward service/spring-backend 30081:8080 -n devops > /tmp/pf-back.log 2>&1 &
sleep 2
free -h | head -2
echo
echo "Kubernetes mode ready: open http://localhost:30080"
