# Readme
# Station Service

Station and connector management service for the AI Fleet Charging Network.

## Responsibilities

- Register charging stations.
- Manage connector inventory and status.
- Expose station availability.
- Integrate with physical or simulated charging-station protocols.
- Publish station and connector state changes.
- Prevent invalid connector state transitions.
- Maintain tenant isolation.

## Adapter architecture

The domain service depends on `ChargingStationAdapter`.

`SimulatedStationAdapter` provides deterministic local/test behavior without requiring physical charging infrastructure.

A production protocol adapter can be introduced behind the same interface.

## Availability

A station is available only when:

1. the station is operational;
2. at least one connector is available;
3. the connector is not faulted or unavailable.

Power availability is calculated from currently usable connectors.