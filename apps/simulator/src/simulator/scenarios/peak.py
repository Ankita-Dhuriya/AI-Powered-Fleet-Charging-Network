"""Peak-demand scenario."""

from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Awaitable, Callable

from simulator.traffic.peak import PeakTraffic

logger = logging.getLogger(__name__)


@dataclass(frozen=True, slots=True)
class PeakScenarioConfig:
    duration_seconds: int = 600
    tick_seconds: float = 1.0


class PeakScenario:
    """Exercise the platform during progressively increasing demand."""

    name = "peak"

    def __init__(
        self,
        traffic: PeakTraffic,
        emit: Callable[[float, float], Awaitable[None]],
        config: PeakScenarioConfig | None = None,
    ) -> None:
        self._traffic = traffic
        self._emit = emit
        self._config = config or PeakScenarioConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
        if self._config.tick_seconds <= 0:
            raise ValueError("tick_seconds must be positive.")

    async def execute(self) -> None:
        elapsed = 0.0

        while elapsed < self._config.duration_seconds:
            rate = self._traffic.next_rate(
                int(elapsed)
            )

            await self._emit(
                rate.requests_per_second,
                rate.telemetry_per_second,
            )

            await asyncio.sleep(self._config.tick_seconds)
            elapsed += self._config.tick_seconds

        logger.info(
            "peak_scenario_completed duration_seconds=%s",
            self._config.duration_seconds,
        )