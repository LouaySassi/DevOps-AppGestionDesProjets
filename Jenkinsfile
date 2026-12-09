pipeline {
    agent any

    // Start a build when GitHub sends a push webhook (http://<jenkins>/github-webhook/)
    triggers {
        githubPush()
    }

    // Manual builds only ("Build with Parameters"): skip the analysis when SonarQube is stopped
    // to free RAM for Minikube. Webhook builds always use the default (analysis on).
    parameters {
        booleanParam(name: 'SKIP_SONARQUBE', defaultValue: false,
                     description: 'Skip SonarQube + Quality Gate (Kubernetes mode, SonarQube stopped)')
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "/usr/lib/jvm/java-17-openjdk-amd64/bin:${env.PATH}"

        LOCAL_IMAGE  = 'backend-app:latest'
        REMOTE_IMAGE = 'louaysassi/louaysassi-2sde1-gestionprojets:latest'
        // Same image with a unique tag per build, so Kubernetes sees a new version and rolls it out
        BUILD_IMAGE  = "louaysassi/louaysassi-2sde1-gestionprojets:${env.BUILD_NUMBER}"
        K8S_NS       = 'devops'
        NETWORK      = 'app-network'
        DB_NAME      = 'test_db'
        // Jenkins already uses 8080 on this VM, so the backend is published on 8089.
        APP_PORT     = '8089'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/LouaySassi/DevOps-AppGestionDesProjets.git'
            }
        }

        stage('Build') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean compile'
                }
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    // Runs the unit tests; JaCoCo writes target/site/jacoco/jacoco.xml
                    sh 'mvn -B test'
                }
            }
        }

        stage('SonarQube') {
            when { expression { !params.SKIP_SONARQUBE } }
            steps {
                dir('backend') {
                    // Server URL and token are injected by Jenkins (Manage Jenkins > System > SonarQube servers)
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn -B sonar:sonar'
                    }
                }
            }
        }

        stage('Quality Gate') {
            when { expression { !params.SKIP_SONARQUBE } }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh '''
                        docker build -t "$LOCAL_IMAGE" .
                        docker image prune -f
                    '''
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASSWORD')]) {
                    sh '''
                        echo "$DOCKER_PASSWORD" | docker login -u "$DOCKER_USER" --password-stdin
                        docker tag "$LOCAL_IMAGE" "$REMOTE_IMAGE"
                        docker tag "$LOCAL_IMAGE" "$BUILD_IMAGE"
                        docker push "$REMOTE_IMAGE"
                        docker push "$BUILD_IMAGE"
                        docker rmi "$BUILD_IMAGE"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                withCredentials([string(credentialsId: 'mysql-root-password', variable: 'DB_PASSWORD')]) {
                    sh '''
                        docker network inspect "$NETWORK" >/dev/null 2>&1 || docker network create "$NETWORK"

                        if docker ps -a --format '{{.Names}}' | grep -qx mysql; then
                            docker start mysql
                        else
                            docker run -d --name mysql --network "$NETWORK" \
                                -e MYSQL_ROOT_PASSWORD="$DB_PASSWORD" \
                                -e MYSQL_DATABASE="$DB_NAME" \
                                -v mysql-data:/var/lib/mysql \
                                mysql:8.0
                        fi

                        echo "Waiting for MySQL..."
                        for i in $(seq 1 30); do
                            if docker exec -e MYSQL_PWD="$DB_PASSWORD" mysql mysqladmin ping -uroot --silent; then
                                echo "MySQL is ready"; exit 0
                            fi
                            sleep 3
                        done
                        echo "MySQL did not become ready"; docker logs --tail 30 mysql; exit 1
                    '''
                }
            }
        }

        stage('Deploy backend-app') {
            steps {
                withCredentials([string(credentialsId: 'mysql-root-password', variable: 'DB_PASSWORD')]) {
                    sh '''
                        docker rm -f backend-app 2>/dev/null || true
                        docker pull "$REMOTE_IMAGE"
                        docker run -d --name backend-app --network "$NETWORK" \
                            -p "$APP_PORT":8080 \
                            -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/$DB_NAME?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD="$DB_PASSWORD" \
                            "$REMOTE_IMAGE"
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    echo "Waiting for Spring Boot to start..."
                    for i in $(seq 1 30); do
                        if docker logs backend-app 2>&1 | grep -q "Started BackendApplication"; then
                            docker ps
                            docker logs --tail 40 backend-app
                            echo "Health check:"
                            curl -fsS "http://localhost:$APP_PORT/actuator/health" | grep -q '"status":"UP"'
                            exit 0
                        fi
                        sleep 3
                    done
                    echo "Backend did not start"
                    docker ps -a
                    docker logs --tail 80 backend-app
                    exit 1
                '''
            }
        }

        stage('Deploy Monitoring') {
            steps {
                // Prometheus scrapes backend-app:8080/actuator/prometheus; Grafana shows the dashboard on :3000
                sh '''
                    docker compose -f monitoring/docker-compose.yml up -d
                    docker compose -f monitoring/docker-compose.yml ps
                '''
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                // If Minikube is stopped, this stage turns yellow (UNSTABLE) and the build stays SUCCESS.
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    withCredentials([file(credentialsId: 'minikube-kubeconfig', variable: 'KUBECONFIG')]) {
                        sh '''
                            if ! kubectl cluster-info --request-timeout=10s >/dev/null 2>&1; then
                                echo "Minikube is not reachable (run: minikube start). Kubernetes deployment skipped."
                                exit 1
                            fi

                            kubectl apply -f k8s-app/namespace.yaml

                            if ! kubectl get secret mysql-secret -n "$K8S_NS" >/dev/null 2>&1; then
                                echo "Secret mysql-secret is missing (it is not stored in Git). Create it once:"
                                echo "  kubectl apply -f k8s-app/mysql/secret.yaml"
                                exit 1
                            fi

                            echo "=== MySQL ==="
                            kubectl apply -f k8s-app/mysql/configmap.yaml -f k8s-app/mysql/pv.yaml -f k8s-app/mysql/pvc.yaml \
                                          -f k8s-app/mysql/deployment.yaml -f k8s-app/mysql/service.yaml
                            kubectl rollout status deployment/mysql -n "$K8S_NS" --timeout=180s

                            echo "=== Backend: image $BUILD_IMAGE ==="
                            kubectl apply -f k8s-app/backend/configmap.yaml -f k8s-app/backend/service.yaml
                            sed "s#image: spring-backend:1.0#image: $BUILD_IMAGE#" k8s-app/backend/deployment.yaml | kubectl apply -f -
                            kubectl rollout status deployment/spring-backend -n "$K8S_NS" --timeout=300s

                            echo "=== Frontend ==="
                            kubectl apply -f k8s-app/frontend/
                            kubectl rollout status deployment/frontend -n "$K8S_NS" --timeout=300s

                            echo "=== Pods and Services ==="
                            kubectl get pods,svc -n "$K8S_NS" -o wide
                            kubectl rollout history deployment/spring-backend -n "$K8S_NS" | tail -5
                        '''
                    }
                }
            }
        }
    }
}
