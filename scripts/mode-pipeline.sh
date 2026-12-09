#!/usr/bin/env bash
# Pipeline mode: Jenkins + SonarQube + Docker app + monitoring + ngrok. Minikube is stopped to free RAM.
cd "$(dirname "$0")/.."

echo "=== Stopping Kubernetes ==="
pkill -f "kubectl port-forward" 2>/dev/null
minikube stop

echo "=== Starting SonarQube and the Docker app ==="
docker start sonarqube
docker start mysql backend-app 2>/dev/null || echo "(mysql/backend-app not created yet: the next pipeline run creates them)"
echo "Waiting for SonarQube (1-2 min)..."
until curl -s localhost:9000/api/system/status | grep -q '"status":"UP"'; do sleep 5; done
echo "SonarQube is UP"

echo "=== ngrok (GitHub webhook) ==="
if ! pgrep -x ngrok >/dev/null; then
    nohup ngrok http --url=landfill-showdown-bonsai.ngrok-free.dev 8080 > /tmp/ngrok.log 2>&1 &
    sleep 4
fi
curl -s localhost:4040/api/tunnels | grep -o '"public_url":"[^"]*"'

echo "=== Status ==="
docker ps --format "table {{.Names}}\t{{.Status}}"
free -h | head -2
echo
echo "Pipeline mode ready:"
echo "  Jenkins    http://localhost:8080"
echo "  SonarQube  http://localhost:9000"
echo "  Backend    http://localhost:8089/entreprise/all"
echo "  Prometheus http://localhost:9090/targets"
echo "  Grafana    http://localhost:3000"
