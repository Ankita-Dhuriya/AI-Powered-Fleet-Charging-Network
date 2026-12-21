"""Emergency fleet-demand scenario."""

from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Awaitable, Callable

logger = logging.getLogger(__name__)


@dataclass(frozen=True, slots=True)
class EmergencyScenarioConfig:
    duration_seconds: int = 180
    requests_per_second: float = 50.0
    telemetry_per_second: float = 150.0
    tick_seconds: float = 1.0


class EmergencyScenario:
    """Simulate an emergency requiring immediate fleet response."""

    name = "emergency"

    def __init__(
        self,
        emit: Callable[[float, float], Awaitable[None]],
        config: EmergencyScenarioConfig | None = None,
    ) -> None:
        self._emit = emit
        self._config = config or EmergencyScenarioConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
        if (
            self._config.requests_per_second < 0
            or self._config.telemetry_per_second < 0
        ):
            raise ValueError("Traffic rates cannot be negative.")
        if self._config.tick_seconds <= 0:
            raise ValueError("tick_seconds must be positive.")

    async def execute(self) -> None:
        elapsed = 0.0

        while elapsed < self._config.duration_seconds:
            await self._emit(
                self._config.requests_per_second,
                self._config.telemetry_per_second,
            )

            await asyncio.sleep(self._config.tick_seconds)
            elapsed += self._config.tick_seconds

        logger.info(
            "emergency_scenario_completed duration_seconds=%s",
            self._config.duration_seconds,
        )