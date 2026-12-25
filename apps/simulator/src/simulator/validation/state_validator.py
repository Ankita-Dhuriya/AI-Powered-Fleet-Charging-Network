"""Validation of simulated fleet and charging state."""

from __future__ import annotations

import math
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

        soc = self._finite_number(state.get("socPercent"), "socPercent")
        if not 0 <= soc <= 100:
            raise StateValidationError(
                "socPercent must be between 0 and 100."
            )

        battery = self._finite_number(
            state.get("batteryCapacityKwh"),
            "batteryCapacityKwh",
        )
        if battery <= 0:
            raise StateValidationError(
                "batteryCapacityKwh must be positive."
            )

        power = self._finite_number(
            state.get("maxChargePowerKw"),
            "maxChargePowerKw",
        )
        if power < 0:
            raise StateValidationError(
                "maxChargePowerKw cannot be negative."
            )

    def validate_charging_session(
        self,
        state: Mapping[str, Any],
    ) -> None:
        self._required(state, "sessionId")

        requested = self._finite_number(
            state.get("requestedEnergyKwh"),
            "requestedEnergyKwh",
        )
        delivered = self._finite_number(
            state.get("deliveredEnergyKwh", 0),
            "deliveredEnergyKwh",
        )

        if requested <= 0:
            raise StateValidationError(
                "requestedEnergyKwh must be positive."
            )

        if delivered < 0:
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
        actual = self._finite_number(actual_power_kw, "actual_power_kw")
        maximum = self._finite_number(maximum_power_kw, "maximum_power_kw")

        if actual < 0:
            raise StateValidationError(
                "actual_power_kw cannot be negative."
            )

        if maximum < 0:
            raise StateValidationError(
                "maximum_power_kw cannot be negative."
            )

        if actual > maximum + 1e-9:
            raise StateValidationError(
                "Actual charging power exceeds configured maximum."
            )

    @staticmethod
    def _finite_number(value: Any, field: str) -> float:
        if (
            isinstance(value, bool)
            or not isinstance(value, (int, float))
            or not math.isfinite(value)
        ):
            raise StateValidationError(
                f"{field} must be a finite number."
            )
        return float(value)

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