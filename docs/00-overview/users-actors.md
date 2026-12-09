# Users Actors

# Users and System Actors

## Human actors

| Actor | Primary responsibilities | Typical permissions |
|---|---|---|
| Platform administrator | Platform-wide administration | Explicitly scoped platform administration |
| Tenant administrator | Tenant configuration and user access | Tenant user and policy administration |
| Fleet manager | Fleet, depot, and vehicle operations | Authorized fleet and asset management |
| Operations manager | Charging operations and incident response | Schedule review, operational actions |
| Dispatcher | Daily vehicle readiness and assignments | Operational read/write within assigned scope |
| Energy analyst | Cost, consumption, and forecasting analysis | Read-only energy and analytics access |
| Driver or vehicle operator | Vehicle-specific status and requirements | Restricted vehicle-specific access |
| Service account | Machine-to-machine integration | Narrow, explicitly granted permissions |
| Technical operator | Platform reliability and incident response | Infrastructure and observability access |

## System actors

- Vehicle telemetry producer.
- Charging-station adapter.
- Electricity-price provider.
- Grid-constraint provider.
- Kafka event consumers and producers.
- Forecasting service.
- Optimization service.
- Notification delivery provider.
- Monitoring and alerting systems.

## Authorization rules

- Every request must be authenticated unless explicitly designed for a public health endpoint.
- Tenant-scoped users may access only authorized tenant resources.
- Platform-wide privileges require explicit grants and auditability.
- Service accounts must use dedicated credentials and least-privilege permissions.
- A supplied tenant identifier is not proof of authorization.
- Administrative and high-impact operational actions must be auditable.