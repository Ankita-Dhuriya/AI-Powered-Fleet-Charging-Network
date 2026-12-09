# Assumptions

# Assumptions

These assumptions require validation and must not be treated as guaranteed properties.

| ID | Assumption | Validation method | Consequence if false |
|---|---|---|---|
| ASM-001 | Customers can provide vehicle identifiers and charging requirements. | Discovery and integration testing. | Requirement capture must be expanded. |
| ASM-002 | Vehicle state data is available often enough for operational decisions. | Telemetry profiling. | Add freshness controls and conservative fallbacks. |
| ASM-003 | Station and connector state can be integrated or simulated. | Adapter proof of concept. | Narrow supported hardware scope. |
| ASM-004 | Departure times are available with useful accuracy. | Historical data analysis. | Introduce uncertainty and confirmation workflows. |
| ASM-005 | Electricity-price data is available for relevant locations and intervals. | Provider validation. | Disable price optimization where data is absent. |
| ASM-006 | Grid limits can be configured or retrieved. | Customer and utility review. | Require explicit operator configuration. |
| ASM-007 | Operators will review recommendations before initial automation. | Usability research. | Revise control and approval workflows. |
| ASM-008 | Historical data is sufficient for useful forecast evaluation. | Data-quality assessment. | Start with simple baselines and simulation. |
| ASM-009 | Multi-tenant isolation is required for hosted deployments. | Architecture and security review. | Preserve isolation regardless of deployment model. |
| ASM-010 | Customers can define acceptable readiness and cost trade-offs. | Product discovery. | Provide explicit policy configuration. |

## Governance

Every assumption must have an owner, status, evidence, and review date. Critical assumptions must be validated before the dependent capability is released.