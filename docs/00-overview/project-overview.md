# Project Overview

# AI Fleet Charging Network — Project Overview

## Summary

AI Fleet Charging Network is a portfolio-grade distributed platform for EV fleet charging coordination. It combines operational services, telemetry processing, charging optimization, forecasting, notifications, analytics, and administrative workflows.

## Main capabilities

- Tenant, user, fleet, depot, and vehicle management.
- Station and connector availability.
- Vehicle telemetry ingestion and state projection.
- Charging requirement and session management.
- Constraint-aware schedule generation and reconciliation.
- Electricity-price and grid-constraint awareness.
- Demand, arrival, and anomaly prediction.
- Operational alerts and analytics.

## Architecture

The repository includes Kotlin-based services, Python-based forecasting and optimization components, web interfaces, PostgreSQL persistence, Redis state/cache support, Kafka event messaging, API contracts, container infrastructure, Kubernetes manifests, and Terraform modules.

## Key design principles

- Explicit service boundaries.
- Versioned APIs and event contracts.
- Tenant-scoped authorization.
- Idempotent operations and recoverable event processing.
- Deterministic schedule validation.
- Observable services and auditable decisions.

## Intended audience

Product managers, project managers, software engineers, data/ML engineers, SREs, and technical reviewers.

## Delivery status

The repository structure and design documentation describe intended capabilities. Implementation, tests, deployment readiness, and performance claims must be verified against executable code and measured results.