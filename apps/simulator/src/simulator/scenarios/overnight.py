"""Overnight charging scenario."""

from __future__ import annotations

import asyncio
from dataclasses import dataclass
from typing import Awaitable, Callable


@dataclass(frozen=True, slots=True)
class OvernightScenarioConfig:
    duration_seconds: int = 1800
    requests_per_second: float = 3.0
    telemetry_per_second: float = 10.0
    tick_seconds: float = 1.0


class OvernightScenario:
    """Simulate low-traffic depot charging overnight."""

    name = "overnight"

    def __init__(
        self,
        emit: Callable[[float, float], Awaitable[None]],
        config: OvernightScenarioConfig | None = None,
    ) -> None:
        self._emit = emit
        self._config = config or OvernightScenarioConfig()

        if self._config.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")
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