# Readme

# Charging Session Service

The Charging Session Service owns the lifecycle of vehicle charging sessions
and translates domain charging commands into charging-station operations.

## Responsibilities

- Session creation
- Start / stop / cancel commands
- Charging state transitions
- Station adapter abstraction
- Completion processing
- Energy and SOC updates
- Idempotent command handling

The station adapter is intentionally isolated so real OCPP/vendor adapters can
replace the simulator without changing the charging domain.