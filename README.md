# Atlas Platform v2 — CDK Java Edition

A production-grade multi-environment EKS platform on AWS built with CDK (Java), featuring a **single self-mutating pipeline** that promotes through stages (beta → gamma → prod) with integration tests between each stage and DynamoDB-backed CRUD APIs.

## Architecture

```
┌─ GitHub (main branch) ────────────────────────────────────────────────┐
│  git push                                                               │
└──────┬──────────────────────────────────────────────────────────────────┘
       │
       ▼
┌─── CDK Pipeline (Self-Mutating) ──────────────────────────────────────┐
│                                                                         │
│  ┌─────────┐   ┌──────────┐   ┌────────────┐   ┌──────────────────┐   │
│  │ SOURCE  │──►│  BUILD   │──►│ DEPLOY     │──►│ DEPLOY GAMMA     │   │
│  │ GitHub  │   │ Synth    │   │ BETA       │   │ + Integration    │   │
│  │         │   │ Docker   │   │ + Smoke    │   │   Tests          │   │
│  └─────────┘   │ ECR Push │   │   Tests    │   └────────┬─────────┘   │
│                └──────────┘   └────────────┘             │             │
│                                                          ▼             │
│                                              ┌──────────────────┐      │
│                                              │ MANUAL APPROVAL  │      │
│                                              │  ⛔ Human gate   │      │
│                                              └────────┬─────────┘      │
│                                                       │                │
│                                                       ▼                │
│                                              ┌──────────────────┐      │
│                                              │  DEPLOY PROD     │      │
│                                              │  + Smoke Tests   │      │
│                                              │  + Alarm Check   │      │
│                                              └──────────────────┘      │
└─────────────────────────────────────────────────────────────────────────┘
       │
       ▼
┌─ EKS Clusters (per environment) ──────────────────────────────────────┐
│                                                                         │
│  ┌─ Private Subnets ─────────────────────────────────────────────┐     │
│  │  Pods → Spring Boot App → DynamoDB (via VPC Endpoint)          │     │
│  │  HPA auto-scales │ PDB protects │ Probes monitor health        │     │
│  └────────────────────────────────────────────────────────────────┘     │
│                                                                         │
│  NAT Gateway → Outbound (ECR, CloudWatch, Secrets Manager)              │
└─────────────────────────────────────────────────────────────────────────┘
       │
       ▼
┌─ Observability ───────────────────────────────────────────────────────┐
│  CloudWatch Container Insights → Alarms → SNS → Email                   │
│  Dashboard: CPU, Memory, Pods, Network, DynamoDB Read/Write             │
└─────────────────────────────────────────────────────────────────────────┘
```

## Tech Stack

| Category | Technology |
|---|---|
| Cloud | AWS (EKS, ECR, VPC, CodePipeline, CodeBuild, DynamoDB, Secrets Manager, CloudWatch, SNS) |
| IaC | AWS CDK (Java 17, Maven) |
| Container | Docker (multi-stage, amazoncorretto:21-alpine3.21) |
| Orchestration | Kubernetes (EKS) with Kustomize overlays |
| Application | Java 21, Spring Boot 3.3, AWS SDK v2, Spring Actuator |
| Database | DynamoDB (on-demand, per-env tables, VPC endpoint) |
| CI/CD | CDK Pipelines (self-mutating) + CodeBuild |
| Testing | Smoke tests (beta/prod), Integration tests (gamma) |
| Monitoring | CloudWatch Container Insights, Alarms, Dashboards, SNS |
| Security | Private subnets, IRSA, non-root containers, VPC endpoints, Secrets Manager |

## Project Structure

```
atlas-platform-cdk-java/
├── pom.xml                                    # Maven build (CDK dependencies)
├── cdk.json                                   # CDK app config (mvn exec:java)
├── src/main/java/com/atlas/platform/
│   ├── AtlasPlatformApp.java                  # CDK app entry point
│   ├── config/
│   │   ├── EnvironmentConfig.java             # Per-env config POJO
│   │   └── Environments.java                  # beta/gamma/prod definitions
│   ├── constructs/
│   │   ├── VpcConstruct.java                  # VPC + subnets + NAT
│   │   ├── EksConstruct.java                  # EKS cluster + node groups
│   │   ├── EcrConstruct.java                  # ECR repository + lifecycle
│   │   ├── DynamoDbConstruct.java             # DynamoDB table + VPC endpoint
│   │   ├── IrsaConstruct.java                 # IRSA for DynamoDB access
│   │   ├── SecretsConstruct.java              # Secrets Manager + service account
│   │   └── MonitoringConstruct.java           # CloudWatch alarms + dashboard + SNS
│   ├── stacks/
│   │   ├── InfraStack.java                    # VPC + EKS + ECR + DynamoDB + Secrets
│   │   └── PipelineStack.java                 # CDK Pipeline definition
│   └── stages/
│       └── AtlasStage.java                    # CDK Stage (one per environment)
├── app/                                       # Spring Boot application
│   ├── pom.xml
│   ├── Dockerfile
│   ├── .dockerignore
│   └── src/main/
│       ├── java/com/atlas/platform/
│       │   ├── AtlasPlatformApplication.java
│       │   ├── config/DynamoDbConfig.java
│       │   ├── controller/
│       │   │   ├── InfoController.java
│       │   │   └── ItemController.java        # DynamoDB CRUD
│       │   ├── model/Item.java
│       │   └── service/ItemService.java
│       └── resources/
│           ├── application.yml
│           ├── application-beta.yml
│           ├── application-gamma.yml
│           └── application-prod.yml
├── k8s/                                       # Kustomize manifests
│   ├── base/
│   │   ├── namespace.yaml
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── hpa.yaml
│   │   └── pdb.yaml
│   └── overlays/
│       ├── beta/
│       ├── gamma/
│       └── prod/
├── buildspecs/
│   ├── buildspec-build.yml                    # Docker build + ECR push
│   ├── buildspec-deploy.yml                   # kubectl apply to EKS
│   ├── buildspec-smoke-test.yml               # Post-deploy health validation
│   └── buildspec-integration-test.yml         # Full API + load tests (gamma)
└── tests/
    └── integration/
        ├── smoke-tests.sh                     # Health check, pod validation
        └── api-tests.sh                       # Full CRUD integration tests
```

## Environment Comparison

| | Beta | Gamma | Prod |
|---|---|---|---|
| VPC CIDR | 10.10.0.0/16 | 10.20.0.0/16 | 10.30.0.0/16 |
| Availability Zones | 2 | 2 | 3 |
| NAT Gateway | Single | Single | Multi (one per AZ) |
| Node Type | t3.medium | t3.large | t3.large |
| Node Count | 2 (max 3) | 2 (max 3) | 3 (max 6) |
| DynamoDB Table | atlas-platform-beta-items | atlas-platform-gamma-items | atlas-platform-prod-items |
| DynamoDB Mode | On-demand | On-demand | On-demand |
| Pipeline Stage | Auto-promote | Auto-promote | Manual approval |
| Post-Deploy Tests | Smoke tests | Integration + Load | Smoke tests |

## API Endpoints

| Endpoint | Method | Purpose |
|---|---|---|
| `/actuator/health/liveness` | GET | Kubernetes liveness probe |
| `/actuator/health/readiness` | GET | Kubernetes readiness probe |
| `/api/info` | GET | Environment, version info |
| `/api/items` | GET | List all items (DynamoDB) |
| `/api/items` | POST | Create item |
| `/api/items/{id}` | GET | Get item by ID |
| `/api/items/{id}` | PUT | Update item |
| `/api/items/{id}` | DELETE | Delete item |

## Getting Started

### Prerequisites

```bash
# Java 17+ (for CDK)
java -version

# Maven
mvn -version

# Node.js (for CDK CLI)
node --version   # >= 18.x

# AWS CDK CLI
npm install -g aws-cdk
cdk --version    # >= 2.x

# AWS CLI configured
aws sts get-caller-identity

# kubectl
kubectl version --client

# Docker
docker --version
```

### 1. Bootstrap CDK (One-Time)

```bash
cdk bootstrap aws://619759452722/us-east-1
```

### 2. Build the Project

```bash
cd atlas-platform-cdk-java
mvn clean compile
```

### 3. Deploy Pipeline

```bash
# First deploy (creates the pipeline which then manages itself)
cdk deploy AtlasPlatform-Pipeline
```

After this, every `git push` to main triggers the pipeline automatically.

### 4. Manual Deploy (for development)

```bash
# Synth to verify
cdk synth

# Deploy a specific stage
cdk deploy AtlasPlatform-Pipeline/Beta/Infra

# Deploy all
cdk deploy --all
```

### 5. Verify

```bash
aws eks update-kubeconfig --name atlas-platform-beta --region us-east-1
kubectl get pods -n atlas
kubectl port-forward svc/atlas-platform 8080:80 -n atlas

# Test endpoints
curl http://localhost:8080/api/info
curl http://localhost:8080/api/items
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "test-item", "description": "hello from atlas"}'
```

## Pipeline Stages

```
git push origin main
    │
    ▼
┌── 1. Source ────────────────────────────────────────────────────────┐
│   GitHub → CodeStar Connection                                       │
└──────────────────────────────────────────────────────┬───────────────┘
                                                       │
┌── 2. Build ──────────────────────────────────────────▼───────────────┐
│   CDK Synth (mvn package + cdk synth)                                 │
└──────────────────────────────────────────────────────┬───────────────┘
                                                       │
┌── 3. Deploy Beta ────────────────────────────────────▼───────────────┐
│   CDK Deploy (infra) → kubectl apply → Smoke Tests ✅ → Auto-promote │
└──────────────────────────────────────────────────────┬───────────────┘
                                                       │
┌── 4. Deploy Gamma ───────────────────────────────────▼───────────────┐
│   CDK Deploy → kubectl apply → Integration Tests ✅ → Auto-promote   │
└──────────────────────────────────────────────────────┬───────────────┘
                                                       │
┌── 5. Manual Approval ────────────────────────────────▼───────────────┐
│   ⛔ SNS notification sent → Human reviews → Clicks "Approve"        │
└──────────────────────────────────────────────────────┬───────────────┘
                                                       │
┌── 6. Deploy Prod ────────────────────────────────────▼───────────────┐
│   CDK Deploy → kubectl apply → Smoke Tests → CloudWatch Alarm Check   │
└──────────────────────────────────────────────────────────────────────┘
```

## Integration Test Strategy

### Smoke Tests (beta + prod)
- `GET /actuator/health` → 200 OK
- `GET /api/info` → correct environment name
- Pod count >= minReplicas
- No CrashLoopBackOff pods

### Integration Tests (gamma only)
- Full CRUD lifecycle: Create → Read → Update → Delete item
- Error handling: 404 for missing item
- DynamoDB connectivity verification
- Load test: 20 concurrent requests, avg response < 500ms

## Security Practices

- **No public IPs** on EKS nodes (private subnets only)
- **VPC Endpoint** for DynamoDB (no NAT cost, private traffic)
- **IRSA** for pod-level DynamoDB access (least privilege)
- **Non-root container** user in Dockerfile
- **Secrets Manager** for credentials (never hardcoded)
- **Manual approval** before production deployment
- **Self-mutating pipeline** (infrastructure changes go through same gates)

## CDK Commands Reference

| Command | Purpose |
|---|---|
| `cdk bootstrap` | One-time account setup (creates CDKToolkit stack) |
| `cdk synth` | Generate CloudFormation templates |
| `cdk diff` | Preview changes (like `terraform plan`) |
| `cdk deploy` | Deploy stack (like `terraform apply`) |
| `cdk destroy` | Tear down stack (like `terraform destroy`) |
| `cdk list` | List all stacks |
| `mvn compile` | Compile CDK Java code |
| `mvn test` | Run CDK unit tests |

## Cost Estimate (Monthly)

| Resource | Beta | Gamma | Prod |
|---|---|---|---|
| EKS Control Plane | $73 | $73 | $73 |
| NAT Gateway | $32 | $32 | $96 (3x) |
| EC2 Nodes | ~$60 | ~$120 | ~$180 |
| DynamoDB (on-demand) | ~$1 | ~$5 | ~$20 |
| VPC Endpoint (DynamoDB) | $7 | $7 | $11 |
| ECR + S3 + CloudWatch | ~$10 | ~$10 | ~$15 |
| **Total** | **~$183** | **~$247** | **~$395** |

## Author

**Tonmoy Dhar** — DevOps Engineer 2, Amazon

## License

MIT
