"""Burst traffic profile."""

from __future__ import annotations

import random

from .normal import TrafficRate


class BurstTraffic:
    """Produce short, high-intensity traffic bursts."""

    def __init__(
        self,
        rng: random.Random,
        base_requests_per_second: float = 10.0,
        base_telemetry_per_second: float = 25.0,
        burst_multiplier: float = 10.0,
        burst_duration_seconds: int = 30,
        quiet_duration_seconds: int = 90,
    ) -> None:
        if burst_multiplier < 1:
            raise ValueError("burst_multiplier must be >= 1.")
        if burst_duration_seconds < 1:
            raise ValueError("burst_duration_seconds must be positive.")
        if quiet_duration_seconds < 0:
            raise ValueError("quiet_duration_seconds cannot be negative.")

        self._rng = rng
        self._base_requests = base_requests_per_second
        self._base_telemetry = base_telemetry_per_second
        self._burst_multiplier = burst_multiplier
        self._burst_duration = burst_duration_seconds
        self._cycle = (
            burst_duration_seconds + quiet_duration_seconds
        )

    def rate_at(self, elapsed_seconds: int) -> TrafficRate:
        if elapsed_seconds < 0:
            raise ValueError("elapsed_seconds cannot be negative.")

        in_burst = (
            elapsed_seconds % self._cycle
        ) < self._burst_duration

        multiplier = (
            self._burst_multiplier if in_burst else 1.0
        )

        jitter = self._rng.uniform(0.9, 1.1)

        return TrafficRate(
            requests_per_second=round(
                self._base_requests * multiplier * jitter,
                3,
            ),
            telemetry_per_second=round(
                self._base_telemetry * multiplier * jitter,
                3,
            ),
        )