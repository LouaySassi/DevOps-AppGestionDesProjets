# Cheat sheet: getting everything running (Ubuntu VM)

The VM cannot comfortably run **everything at once**, so there are **two modes**.
Jenkins starts on its own when the VM boots.

> Zsh note: do not paste lines that start with `#` into the terminal. Zsh does not treat them as comments.

---

## ⚡ Quick switch (validation)
```bash
bash ~/DevOps-AppGestionDesProjets/scripts/mode-pipeline.sh
bash ~/DevOps-AppGestionDesProjets/scripts/mode-k8s.sh
```
- `mode-pipeline.sh` stops Minikube, then starts SonarQube, the Docker app and ngrok.
- `mode-k8s.sh` stops SonarQube, then starts Minikube, the app Pods and the port-forwards.

---

## 🅰️ Pipeline mode
For pushing code, Jenkins, SonarQube and Grafana.

```bash
minikube stop
docker start sonarqube
until curl -s localhost:9000/api/system/status | grep -q '"status":"UP"'; do echo "waiting for SonarQube..."; sleep 5; done; echo "SonarQube ready"
docker start mysql backend-app
nohup ngrok http --url=landfill-showdown-bonsai.ngrok-free.dev 8080 > /tmp/ngrok.log 2>&1 &
```

- `nohup … &` runs ngrok **in the background**, so the terminal can be closed. To stop it: `pkill ngrok`.
- Prometheus, Grafana and node-exporter restart **by themselves** (`restart: unless-stopped`).

### Check everything
```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
curl -s localhost:8089/actuator/health | head -c 60; echo
curl -s localhost:4040/api/tunnels | grep -o '"public_url":"[^"]*"'
```
Expected:
- `sonarqube`, `mysql`, `backend-app`, `prometheus`, `grafana` and `node-exporter` all **Up**
- `{"status":"UP"...`
- the ngrok URL

### Addresses
| What | Address |
|---|---|
| Jenkins | http://localhost:8080 |
| SonarQube | http://localhost:9000 |
| Backend (Docker) | http://localhost:8089/entreprise/all |
| Backend health | http://localhost:8089/actuator/health |
| Prometheus | http://localhost:9090/targets |
| Grafana | http://localhost:3000 (dashboard: DevOps → "AppGestionDesProjets - Backend & VM monitoring") |

### The webhook returns 404 or nothing triggers on push
ngrok is not running. Restart it (command above). Then on GitHub: **Settings → Webhooks → Recent Deliveries →** failed `push` **→ Redeliver**. It should show **200**.

### Generate traffic for the Grafana dashboard
```bash
for i in $(seq 1 300); do curl -s localhost:8089/entreprise/all >/dev/null; curl -s localhost:8089/projet/all >/dev/null; curl -s localhost:8089/equipe/get/999 >/dev/null; sleep 0.2; done
```

---

## 🅱️ Kubernetes mode
For the validation.

> ⚠️ **Do not push while in this mode**: SonarQube is stopped, so the pipeline would fail at the SonarQube stage.

```bash
docker stop sonarqube
minikube start
kubectl get nodes
```

### Is the app still deployed?
```bash
kubectl get all -n devops
```

### If not (`No resources found`), redeploy in order
```bash
cd ~/DevOps-AppGestionDesProjets/k8s-app
kubectl apply -f namespace.yaml
kubectl apply -f mysql/
kubectl rollout status deployment/mysql -n devops
kubectl apply -f backend/
kubectl rollout status deployment/spring-backend -n devops
kubectl apply -f frontend/
kubectl rollout status deployment/frontend -n devops
kubectl get all -n devops
```
`mysql/secret.yaml` must exist (it is ignored by Git). If it is missing:
`cp mysql/secret.example.yaml mysql/secret.yaml`

### A Pod shows `ErrImagePull` / `ImagePullBackOff`
The images are no longer in Minikube. Reload them, then apply again:
```bash
minikube image load spring-backend:1.0
minikube image load angular-frontend:1.0
```
If the images are gone from Docker too, rebuild them (from `~/DevOps-AppGestionDesProjets`):
```bash
docker pull louaysassi/louaysassi-2sde1-gestionprojets:latest
docker tag louaysassi/louaysassi-2sde1-gestionprojets:latest spring-backend:1.0
cp /usr/local/share/ca-certificates/zscaler-root.crt frontend/certs/
docker build -t angular-frontend:1.0 frontend
```

### Open the app (port-forwards in the background)
```bash
kubectl port-forward service/frontend 30080:4200 -n devops > /tmp/pf-front.log 2>&1 &
kubectl port-forward service/spring-backend 30081:8080 -n devops > /tmp/pf-back.log 2>&1 &
```
Then open **http://localhost:30080**.
To stop the port-forwards: `pkill -f "kubectl port-forward"`.

---

## 🔄 Switching from Kubernetes mode back to pipeline mode
```bash
pkill -f "kubectl port-forward"
minikube stop
```
Then run the 🅰️ block.

---

## 🧹 Disk is full (SonarQube says "Not enough free disk space")
Safe cleanup: it only removes unused images, build cache and logs.
```bash
docker image prune -f
docker builder prune -af
sudo apt clean
sudo journalctl --vacuum-size=100M
df -h /
```
SonarQube needs about 10% of the disk free. If that's still not enough, expand the VM disk (VMware → Hard Disk → Expand), then:
```bash
sudo growpart /dev/sda 2
sudo resize2fs /dev/sda2
```

---

## 🎓 Validation runbook

### Part 1: pipeline + SonarQube + monitoring
```bash
bash ~/DevOps-AppGestionDesProjets/scripts/mode-pipeline.sh
```
Then push any small change. The webhook starts the full pipeline: SonarQube + Quality Gate run.
`Deploy to Kubernetes` is **yellow** (Minikube stopped, skipped on purpose); the build is SUCCESS.
Show: Jenkins stages, SonarQube dashboard (0 issues, coverage), Prometheus targets, Grafana dashboard.

### Part 2: Kubernetes + pipeline
```bash
bash ~/DevOps-AppGestionDesProjets/scripts/mode-k8s.sh
```
In Jenkins: job **SpringBoot-Maven-Pipeline → Build with Parameters → tick `SKIP_SONARQUBE` → Build**.
The pipeline skips SonarQube + Quality Gate, and **Deploy to Kubernetes** is **green**: rolling update of the backend Pods.
Do **not** push in this mode (a push builds with SonarQube on, which is stopped).
Show:
```bash
kubectl get all -n devops
kubectl rollout history deployment/spring-backend -n devops
kubectl describe deployment spring-backend -n devops | grep Image
```
and the app at http://localhost:30080.
