"""Morning fleet-departure scenario."""

from __future__ import annotations

import asyncio
import math
from dataclasses import dataclass
from typing import Awaitable, Callable


@dataclass(frozen=True, slots=True)
class MorningDepartureConfig:
    duration_seconds: int = 900
    minimum_requests_per_second: float = 5.0
    peak_requests_per_second: float = 80.0
    minimum_telemetry_per_second: float = 15.0
    peak_telemetry_per_second: float = 250.0
    tick_seconds: float = 1.0


class MorningDepartureScenario:
    """Model fleet charging demand before morning dispatch."""

    name = "morning-departure"

    def __init__(
        self,
        emit: Callable[[float, float], Awaitable[None]],
        config: MorningDepartureConfig | None = None,
    ) -> None:
        self._emit = emit
        self._config = config or MorningDepartureConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
        if self._config.tick_seconds <= 0:
            raise ValueError("tick_seconds must be positive.")

    async def execute(self) -> None:
        elapsed = 0.0

        while elapsed < self._config.duration_seconds:
            progress = min(
                elapsed / self._config.duration_seconds,
                1.0,
            )

            # Smooth bell-shaped departure demand.
            intensity = math.sin(math.pi * progress)

            requests = (
                self._config.minimum_requests_per_second
                + (
                    self._config.peak_requests_per_second
                    - self._config.minimum_requests_per_second
                )
                * intensity
            )

            telemetry = (
                self._config.minimum_telemetry_per_second
                + (
                    self._config.peak_telemetry_per_second
                    - self._config.minimum_telemetry_per_second
                )
                * intensity
            )

            await self._emit(requests, telemetry)

            await asyncio.sleep(self._config.tick_seconds)
            elapsed += self._config.tick_seconds