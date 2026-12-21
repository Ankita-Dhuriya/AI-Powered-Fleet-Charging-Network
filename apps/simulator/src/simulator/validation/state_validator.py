"""Validation of simulated fleet and charging state."""

from __future__ import annotations

from collections.abc import Mapping
from typing import Any


class StateValidationError(ValueError):
    """Raised when simulated state violates domain invariants."""


class StateValidator:
    """Validate vehicle, battery, charging, and power state."""

    def validate_vehicle(
        self,
        state: Mapping[str, Any],
    ) -> None:
        self._required(state, "vehicleId")

        soc = state.get("socPercent")
        if not isinstance(soc, (int, float)) or not 0 <= soc <= 100:
            raise StateValidationError(
                "socPercent must be between 0 and 100."
            )

        battery = state.get("batteryCapacityKwh")
        if not isinstance(battery, (int, float)) or battery <= 0:
            raise StateValidationError(
                "batteryCapacityKwh must be positive."
            )

        power = state.get("maxChargePowerKw")
        if not isinstance(power, (int, float)) or power < 0:
            raise StateValidationError(
                "maxChargePowerKw cannot be negative."
            )

    def validate_charging_session(
        self,
        state: Mapping[str, Any],
    ) -> None:
        self._required(state, "sessionId")

        requested = state.get("requestedEnergyKwh")
        delivered = state.get("deliveredEnergyKwh", 0)

        if not isinstance(requested, (int, float)) or requested <= 0:
            raise StateValidationError(
                "requestedEnergyKwh must be positive."
            )

        if not isinstance(delivered, (int, float)) or delivered < 0:
            raise StateValidationError(
                "deliveredEnergyKwh cannot be negative."
            )

        if delivered > requested + 1e-9:
            raise StateValidationError(
                "deliveredEnergyKwh cannot exceed requestedEnergyKwh."
            )

    def validate_power(
        self,
        actual_power_kw: float,
        maximum_power_kw: float,
    ) -> None:
        if actual_power_kw < 0:
            raise StateValidationError(
                "actual_power_kw cannot be negative."
            )

        if maximum_power_kw < 0:
            raise StateValidationError(
                "maximum_power_kw cannot be negative."
            )

        if actual_power_kw > maximum_power_kw + 1e-9:
            raise StateValidationError(
                "Actual charging power exceeds configured maximum."
            )

    @staticmethod
    def _required(
        state: Mapping[str, Any],
        field: str,
    ) -> None:
        value = state.get(field)

        if value is None or (
            isinstance(value, str) and not value.strip()
        ):
            raise StateValidationError(
                f"{field} is required."
            )