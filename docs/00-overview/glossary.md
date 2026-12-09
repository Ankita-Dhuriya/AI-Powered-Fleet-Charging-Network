# Glossary

# Product and Domain Glossary

| Term | Definition |
|---|---|
| Fleet | A managed collection of electric vehicles belonging to an operator. |
| Tenant | An organization whose users and operational data are isolated from other organizations. |
| Depot | A location where vehicles are parked, managed, or charged. |
| Charging station | Equipment that supplies electrical power to a vehicle. |
| Connector | An individual charging interface with its own availability and capabilities. |
| Charging session | A bounded charging operation with a lifecycle, energy delivery, and status. |
| Charging requirement | The energy, timing, and readiness needs of a vehicle. |
| State of charge (SoC) | The battery's current charge expressed as a percentage of usable capacity. |
| Target SoC | The desired battery charge before a deadline or departure. |
| Grid constraint | An operational limit on electrical power or energy consumption. |
| Charging schedule | A time-indexed plan assigning charging capacity to eligible vehicles. |
| Optimization run | An execution that evaluates constraints and objectives to produce a charging plan. |
| Forecast | A model-generated estimate of future demand, arrivals, energy use, or related variables. |
| Anomaly | An observation or pattern that deviates from expected behavior. |
| Deadline risk | The estimated likelihood that a vehicle will miss its required readiness time. |
| Peak demand | The highest electrical demand observed or planned within a defined interval. |
| Charging power | The instantaneous rate at which energy is transferred, typically measured in kW. |
| Energy delivered | The amount of energy transferred during a session, typically measured in kWh. |
| Idempotency | The property that repeated processing of the same logical request does not duplicate its effect. |
| Event | A record describing a domain occurrence, such as a vehicle-state update or completed session. |
| Rolling horizon | An optimization approach that repeatedly replans over a moving future time window. |
| Readiness | Whether a vehicle can meet its operational energy and departure requirements. |
| Forecast confidence | An estimate of uncertainty associated with a model prediction. |
| Baseline | A documented reference used to evaluate change or improvement. |
| SLO | A service-level objective defining a measurable reliability or performance goal. |
| North-star metric | The primary metric representing recurring customer value. |

## Measurement conventions

- kW measures power; kWh measures energy.
- Percentages must state their denominator and observation window.
- Latency percentiles must identify the operation and measurement boundaries.
- All timestamps must include a timezone or use UTC.
- Forecast metrics must distinguish prediction time from the period being predicted.