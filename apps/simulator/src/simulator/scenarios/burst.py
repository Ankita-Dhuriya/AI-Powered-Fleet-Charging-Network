"""Burst workload scenario."""

from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Awaitable, Callable

from simulator.traffic.burst import BurstTraffic

logger = logging.getLogger(__name__)


@dataclass(frozen=True, slots=True)
class BurstScenarioConfig:
    duration_seconds: int = 300
    tick_seconds: float = 1.0


class BurstScenario:
    """Generate repeated high-volume traffic bursts."""

    name = "burst"

    def __init__(
        self,
        traffic: BurstTraffic,
        emit: Callable[[float, float], Awaitable[None]],
        config: BurstScenarioConfig | None = None,
    ) -> None:
        self._traffic = traffic
        self._emit = emit
        self._config = config or BurstScenarioConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
        if self._config.tick_seconds <= 0:
            raise ValueError("tick_seconds must be positive.")

    async def execute(self) -> None:
        elapsed = 0.0

        while elapsed < self._config.duration_seconds:
            rate = self._traffic.rate_at(int(elapsed))

            await self._emit(
                rate.requests_per_second,
                rate.telemetry_per_second,
            )

            await asyncio.sleep(self._config.tick_seconds)
            elapsed += self._config.tick_seconds

        logger.info(
            "burst_scenario_completed duration_seconds=%s",
            self._config.duration_seconds,
        )