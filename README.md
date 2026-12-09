
# AI FleetCharge — Intelligent EV Fleet Charging Optimization & Energy Management Platform

An AI-powered, distributed EV fleet charging platform designed to optimize charging schedules, manage energy consumption, and coordinate vehicles, charging stations, and depots under real-world operational constraints.

## Overview

AI FleetCharge enables fleet operators to intelligently manage EV charging operations while balancing electricity costs, battery requirements, station capacity, grid constraints, and vehicle departure deadlines.

Built using a **microservices-based, event-driven architecture**, the platform combines constraint-based optimization, multiple solver strategies, AI-driven demand forecasting, and anomaly detection to generate cost-efficient and operationally feasible charging schedules.

The system is designed around scalability, reliability, fault tolerance, observability, and multi-tenant support.

## Key Features

- **Fleet & Vehicle Management:** Manage fleets, vehicles, depots, battery profiles, and charging requirements.
- **Real-Time Telemetry:** Ingest and process vehicle, battery, and charging telemetry through event-driven pipelines.
- **Charging Session Management:** Coordinate charging operations and track session lifecycles.
- **Intelligent Scheduling:** Generate charging schedules based on vehicle readiness, station availability, and operational deadlines.
- **Constraint-Based Optimization:** Optimize charging decisions while considering battery limits, station capacity, grid constraints, and electricity prices.
- **Multiple Solver Strategies:** Support MILP, CP-SAT, and heuristic-based optimization approaches.
- **AI-Powered Forecasting:** Predict charging demand and vehicle arrivals using machine learning.
- **Anomaly Detection:** Identify unusual operational patterns and potential system anomalies.
- **Energy Cost Optimization:** Minimize charging costs while managing peak power consumption and battery degradation.
- **Operational Analytics:** Monitor fleet readiness, charging utilization, energy consumption, and charging costs.
- **Fault Tolerance:** Incorporate retries, dead-letter processing, event deduplication, and failure-recovery mechanisms.
- **Multi-Tenant Security:** Support tenant isolation, authentication, authorization, and role-based access control.

## Architecture

The platform follows a distributed microservices architecture with asynchronous event processing through Apache Kafka.

### High-Level Architecture

```mermaid
flowchart TB
    U[EV Fleet Operators] --> UI[React Web Dashboard]
    A[Administrators] --> AC[Admin Console]

    UI --> GW[API Gateway]
    AC --> GW

    GW --> ID[Identity Service]
    GW --> FM[Fleet Service]
    GW --> ST[Station Service]
    GW --> CS[Charging Session Service]
    GW --> SCH[Scheduler Service]

    FM --> K[Apache Kafka]
    ST --> K
    CS --> K
    SCH --> K

    T[Telemetry Service] --> K
    K --> VS[Vehicle State Service]

    SCH --> OP[Optimization Engine]
    OP --> FC[Forecasting Service]

    OP --> K
    FC --> K

    K --> N[Notification Service]
    K --> AN[Analytics Service]

    FM --> DB[(PostgreSQL)]
    CS --> DB
    SCH --> DB
    VS --> R[(Redis)]

    AN --> DB
```

### Core Services

| Service | Responsibility |
|---|---|
| Gateway | API routing, authentication, rate limiting |
| Identity | User authentication, JWT, roles, permissions |
| Fleet | Fleet, vehicle, depot, and route management |
| Station | Charging station and connector management |
| Telemetry | Real-time telemetry ingestion and validation |
| Vehicle State | Vehicle and battery state management |
| Charging Session | Charging lifecycle and command management |
| Scheduler | Charging requirements and schedule management |
| Optimizer | Constraint-based charging optimization |
| Forecasting | Demand forecasting, arrival prediction, anomaly detection |
| Notification | Operational alerts and notifications |
| Analytics | Fleet, energy, and cost analytics |

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Kotlin, Spring Boot |
| AI / ML | Python, Machine Learning |
| Frontend | React, TypeScript, Vite |
| Messaging | Apache Kafka |
| Database | PostgreSQL |
| Caching | Redis |
| Optimization | MILP, CP-SAT, Heuristic Solvers |
| APIs | REST, gRPC, OpenAPI, Protocol Buffers |
| Containers | Docker, Docker Compose |
| Orchestration | Kubernetes |
| Infrastructure | Terraform |
| Monitoring | Prometheus, OpenTelemetry |
| Testing | JUnit, Pytest, Integration, Contract, E2E, Load and Chaos Testing |

## AI & Optimization Engine

The optimization engine is a key differentiator of AI FleetCharge.

It combines mathematical optimization and machine learning to generate charging schedules that balance multiple operational objectives.

**Optimization constraints:**
- Battery capacity and charging limits.
- Charging station and connector availability.
- Depot-level grid power constraints.
- Vehicle departure deadlines.
- Charging requirements and energy demand.

**Optimization objectives:**
- Minimize electricity charging costs.
- Reduce peak power consumption.
- Minimize deadline violations.
- Account for battery degradation.

**Solver strategies:**
- Mixed-Integer Linear Programming (MILP).
- Constraint Programming (CP-SAT).
- Heuristic-based optimization.

**AI/ML capabilities:**
- Charging demand forecasting.
- Vehicle arrival prediction.
- Operational anomaly detection.
- Feature engineering and model evaluation.
- Model registry and inference management.

## Event-Driven Processing

Apache Kafka enables asynchronous communication between services.

Key domain events include:

- `vehicle-telemetry`
- `vehicle-state-updated`
- `charging-session-created`
- `charging-started`
- `charging-completed`
- `optimization-requested`
- `optimization-completed`
- `schedule-created`
- `forecast-generated`
- `anomaly-detected`

The event-driven architecture supports service decoupling, asynchronous processing, and independent service scaling.

## Reliability & Testing

The project incorporates engineering practices for validating distributed system behavior.

- Unit and integration testing.
- API and event contract testing.
- End-to-end workflow testing.
- Concurrent scheduling and idempotency testing.
- Performance, load, and stress testing.
- Chaos and failure-injection testing.
- Security and tenant-isolation testing.

Failure scenarios include Kafka outages, database failures, Redis outages, station failures, network latency, duplicate events, and external API failures.

## Infrastructure & Observability

The infrastructure layer includes:

- Docker-based service containerization.
- Kubernetes deployments, horizontal autoscaling, and disruption budgets.
- Terraform-based infrastructure provisioning.
- Environment-specific configurations for development, testing, staging, and production.
- Prometheus metrics and OpenTelemetry distributed tracing.
- Centralized logging, dashboards, and alerting.

## Repository Structure

```text
ai-fleet-charging-network/
│
├── apps/
│   ├── simulator/
│   ├── web-dashboard/
│   └── admin-console/
│
├── services/
│   ├── gateway/
│   ├── identity/
│   ├── fleet/
│   ├── station/
│   ├── telemetry/
│   ├── vehicle-state/
│   ├── charging-session/
│   ├── scheduler/
│   ├── optimizer/
│   ├── forecasting/
│   ├── notification/
│   └── analytics/
│
├── shared/
│   ├── auth/
│   ├── errors/
│   ├── idempotency/
│   ├── logging/
│   ├── tracing/
│   ├── events/
│   ├── kafka/
│   └── validation/
│
├── api/
│   ├── openapi/
│   ├── grpc/
│   └── postman/
│
├── events/
├── db/
├── ml/
├── infra/
│   ├── docker/
│   ├── terraform/
│   └── kubernetes/
│
├── config/
├── scenarios/
├── scripts/
├── tests/
├── docs/
├── adrs/
├── diagrams/
│
├── docker-compose.yml
├── Makefile
├── .env.example
└── README.md
```

## Local Development

### Prerequisites

- JDK (compatible with the configured Kotlin/Spring Boot projects).
- Python 3.
- Node.js and npm.
- Docker and Docker Compose.
- Git.

### Setup

**1. Clone the repository**

```bash
git clone https://github.com/<your-username>/ai-fleet-charging-network.git

cd ai-fleet-charging-network
```

**2. Configure environment variables**

```bash
cp .env.example .env
```

Update the environment variables according to your local configuration.

**3. Initialize the development environment**

```bash
chmod +x scripts/setup/setup-local.sh

./scripts/setup/setup-local.sh
```

**4. Start local services**

```bash
./scripts/local/start.sh
```

**5. Run the simulator**

```bash
./scripts/simulator/run-normal.sh
```

**6. Run unit tests**

```bash
./scripts/testing/unit-tests.sh
```

**7. Stop local services**

```bash
./scripts/local/stop.sh
```

Refer to the individual service READMEs and Makefile for module-specific commands and configuration.

## Engineering Challenges

This project explores several challenging distributed systems and AI engineering problems:

- Coordinating charging schedules across multiple vehicles and charging stations.
- Handling concurrent scheduling and shared grid capacity constraints.
- Maintaining consistent vehicle state across asynchronous event streams.
- Designing reliable event processing with retries and duplicate-event handling.
- Balancing optimization quality, computational complexity, and scheduling latency.
- Integrating machine learning predictions with constraint-based optimization.
- Recovering from infrastructure and external dependency failures.
- Maintaining observability across distributed microservices.

## Project Documentation

Detailed technical documentation is organized under `docs/` and includes:

- System architecture and design decisions.
- Functional and non-functional requirements.
- API and event contracts.
- Database and domain modeling.
- Capacity planning and scalability.
- Security and reliability.
- AI/ML architecture and model lifecycle.
- Infrastructure, deployment, and CI/CD.
- Testing and simulation strategies.
- Operational readiness and runbooks.
- Architecture Decision Records (ADRs).

Architecture diagrams are maintained under `diagrams/`.

## Project Goals

The primary goal is to demonstrate the design and engineering of a scalable, intelligent EV fleet charging platform that combines:

- Distributed systems and microservices.
- Event-driven architecture.
- Real-time data processing.
- Mathematical optimization.
- AI/ML-powered forecasting.
- Cloud-native infrastructure.
- Reliability and observability engineering.

---

**Project:** AI FleetCharge — Intelligent EV Fleet Charging Optimization & Energy Management Platform

**Repository:** `ai-fleet-charging-network`

**Architecture:** Distributed Microservices | Event-Driven | AI-Powered Optimization