"""Normal traffic profile."""

from __future__ import annotations

import random
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class TrafficRate:
    requests_per_second: float
    telemetry_per_second: float


class NormalTraffic:
    """Stable baseline traffic with bounded jitter."""

    def __init__(
        self,
        rng: random.Random,
        base_requests_per_second: float = 10.0,
        base_telemetry_per_second: float = 25.0,
    ) -> None:
        if base_requests_per_second < 0:
            raise ValueError("Request rate cannot be negative.")
        if base_telemetry_per_second < 0:
            raise ValueError("Telemetry rate cannot be negative.")

        self._rng = rng
        self._requests = base_requests_per_second
        self._telemetry = base_telemetry_per_second

    def next_rate(self) -> TrafficRate:
        return TrafficRate(
            requests_per_second=round(
                self._requests * self._jitter(),
                3,
            ),
            telemetry_per_second=round(
                self._telemetry * self._jitter(),
                3,
            ),
        )

    def _jitter(self) -> float:
        return self._rng.uniform(0.85, 1.15)