"""Normal operating scenario."""

from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Awaitable, Callable

from simulator.traffic.normal import NormalTraffic

logger = logging.getLogger(__name__)


@dataclass(frozen=True, slots=True)
class NormalScenarioConfig:
    duration_seconds: int = 300
    tick_seconds: float = 1.0


class NormalScenario:
    """Run a stable baseline charging-network workload."""

    name = "normal"

    def __init__(
        self,
        traffic: NormalTraffic,
        emit: Callable[[float, float], Awaitable[None]],
        config: NormalScenarioConfig | None = None,
    ) -> None:
        self._traffic = traffic
        self._emit = emit
        self._config = config or NormalScenarioConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
        if self._config.tick_seconds <= 0:
            raise ValueError("tick_seconds must be positive.")

    async def execute(self) -> None:
        elapsed = 0.0

        while elapsed < self._config.duration_seconds:
            rate = self._traffic.next_rate()
            await self._emit(
                rate.requests_per_second,
                rate.telemetry_per_second,
            )

            await asyncio.sleep(self._config.tick_seconds)
            elapsed += self._config.tick_seconds

        logger.info(
            "normal_scenario_completed duration_seconds=%s",
            self._config.duration_seconds,
        )