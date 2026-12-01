# Cloud-Native CI/CD Pipeline

## Lab Overview

This experiment demonstrates the implementation of a cloud-native CI/CD pipeline using Java, Spring Boot, Docker, GitHub Actions, GitHub Container Registry (GHCR), and Kubernetes (k3d).

The pipeline automates unit testing, Docker image building, application verification, container image publishing, and Kubernetes deployment. It also includes automated failure detection and Kubernetes rollback.

## Technologies Used

- **Java 17** – Application development
- **Spring Boot 3.3.5** – REST API development
- **Maven** – Build management and unit testing
- **JUnit 5** – Unit testing
- **Docker** – Containerization
- **GitHub Actions** – CI/CD automation
- **GitHub Container Registry (GHCR)** – Docker image storage
- **Kubernetes** – Container orchestration
- **k3d** – Running a lightweight Kubernetes cluster
- **kubectl** – Kubernetes deployment management

## Lab Structure

```text
cicd-pipeline-lab/
│
├── .github/
│   └── workflows/
│       └── ci-cd.yml
│
├── k8s/
│   ├── deployment.yaml
│   └── service.yaml
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/example/cicdpipeline/
│   │           ├── CicdPipelineApplication.java
│   │           └── StatusController.java
│   │
│   └── test/
│       └── java/
│           └── com/example/cicdpipeline/
│               └── StatusControllerTest.java
│
├── .devcontainer/
│   └── devcontainer.json
│
├── Dockerfile
├── pom.xml
└── README.md
```

## Application Endpoints

The Spring Boot application exposes the following REST endpoints:

| Endpoint | Description |
|---|---|
| `/api/v1/status` | Returns application status |
| `/healthz` | Returns application health |

Example response:

```json
{
  "status": "UP",
  "application": "CI/CD Pipeline Lab"
}
```

## CI/CD Pipeline Workflow

The GitHub Actions workflow consists of three main jobs.

### 1. Unit Test

- Checks out the source code.
- Configures Java 17.
- Runs Maven unit tests.
- Stops the pipeline if tests fail.

### 2. Build and Push Docker Image

- Builds the Docker image.
- Runs the application container.
- Verifies application endpoints.
- Checks that the container runs as a non-root user (`appuser`).
- Publishes the image to GitHub Container Registry.
- Tags the image using the Git commit SHA.

**GHCR Image:**

`ghcr.io/ananya1192/cicd-pipeline-lab`

### 3. Deploy Application to Kubernetes

- Installs k3d and kubectl.
- Creates a Kubernetes cluster.
- Imports the Docker image into the cluster.
- Deploys Kubernetes Deployment and Service manifests.
- Verifies the rollout and running pods.
- Tests application accessibility using curl.
- Performs a Kubernetes rollback using `kubectl rollout undo`.

## Kubernetes Configuration

The application is deployed with:

- 2 replicas.
- Rolling update deployment strategy.
- Readiness probe.
- Liveness probe.
- CPU and memory resource requests and limits.
- NodePort service exposing the application on port `30080`.

## Verification Commands

The following commands can be used to verify the different components of the project in an environment with the required tools and services configured.

### 1. Unit Testing

```bash
mvn -B clean test
```

Runs the Maven unit tests.

### 2. Docker Image Build

```bash
docker build -t cicd-pipeline:local .
```

Builds the application Docker image.

### 3. Run Docker Container

```bash
docker run -d --name cicd-pipeline-test -p 8080:8080 cicd-pipeline:local
```

Starts the application container.

### 4. Verify Application Endpoints

```bash
curl http://localhost:8080/healthz
curl http://localhost:8080/api/v1/status
```

Checks application health and status.

### 5. Verify Non-Root Container Execution

```bash
docker exec cicd-pipeline-test whoami
```

Expected output:

```text
appuser
```

### 6. Kubernetes Deployment Verification

```bash
kubectl get deployments
kubectl get pods
kubectl get services
kubectl rollout status deployment/cicd-pipeline
```

Checks Kubernetes deployment status, pods, services, and rollout completion.

### 7. Kubernetes Application Verification

```bash
curl http://localhost:8081/api/v1/status
```

Checks application accessibility through the Kubernetes service.

### 8. Kubernetes Rollback Verification

```bash
kubectl rollout history deployment/cicd-pipeline
kubectl rollout undo deployment/cicd-pipeline
kubectl rollout status deployment/cicd-pipeline
kubectl get pods
```

Displays deployment history, restores the previous working revision, and verifies the deployment after rollback.

### 9. CI/CD Failure Verification

A faulty pull request was created by modifying a unit test's expected application status from `UP` to `DOWN`.

The automated testing stage detected the failure and prevented the dependent Docker build and deployment stages from proceeding.

## Container Security

The Docker image uses a multi-stage build to separate application compilation from runtime execution.

The final container runs using a non-root Linux user named `appuser`, improving container security by avoiding root privileges.

## Repository

**GitHub Repository:**  
https://github.com/ananya1192/cicd-pipeline-lab

**Docker Image (GHCR):**  
https://github.com/ananya1192/cicd-pipeline-lab/pkgs/container/cicd-pipeline-lab

## Conclusion

This experiment demonstrates an automated cloud-native CI/CD workflow integrating source code testing, Docker containerization, image publishing, Kubernetes deployment, application health verification, failure detection, and deployment rollback using GitHub Actions.
