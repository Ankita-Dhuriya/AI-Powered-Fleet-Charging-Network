"""Peak traffic profile."""

from __future__ import annotations

import math
import random

from .normal import TrafficRate


class PeakTraffic:
    """Smoothly increase traffic toward a configured peak."""

    def __init__(
        self,
        rng: random.Random,
        base_requests_per_second: float = 10.0,
        base_telemetry_per_second: float = 25.0,
        multiplier: float = 3.0,
        ramp_seconds: int = 300,
    ) -> None:
        if multiplier < 1:
            raise ValueError("Peak multiplier must be >= 1.")
        if ramp_seconds < 1:
            raise ValueError("ramp_seconds must be positive.")

        self._rng = rng
        self._base_requests = base_requests_per_second
        self._base_telemetry = base_telemetry_per_second
        self._multiplier = multiplier
        self._ramp_seconds = ramp_seconds
        self._elapsed = 0

    def next_rate(self, elapsed_seconds: int | None = None) -> TrafficRate:
        elapsed = (
            self._elapsed
            if elapsed_seconds is None
            else max(0, elapsed_seconds)
        )

        progress = min(elapsed / self._ramp_seconds, 1.0)
        factor = 1.0 + (
            self._multiplier - 1.0
        ) * (0.5 - 0.5 * math.cos(math.pi * progress))

        self._elapsed = elapsed + 1

        return TrafficRate(
            requests_per_second=round(
                self._base_requests
                * factor
                * self._rng.uniform(0.9, 1.1),
                3,
            ),
            telemetry_per_second=round(
                self._base_telemetry
                * factor
                * self._rng.uniform(0.9, 1.1),
                3,
            ),
        )