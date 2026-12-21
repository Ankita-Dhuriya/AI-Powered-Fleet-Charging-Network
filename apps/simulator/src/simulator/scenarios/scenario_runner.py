"""Scenario orchestration and lifecycle management."""

from __future__ import annotations

import asyncio
import logging
import time
from dataclasses import dataclass
from typing import Awaitable, Callable, Protocol

logger = logging.getLogger(__name__)


class Scenario(Protocol):
    """Contract implemented by every simulator scenario."""

    name: str

    async def execute(self) -> None:
        """Execute the scenario."""


@dataclass(frozen=True, slots=True)
class ScenarioResult:
    """Outcome of a scenario execution."""

    name: str
    duration_seconds: float
    success: bool
    error: str | None = None


class ScenarioRunner:
    """Execute scenarios with cancellation and failure isolation."""

    def __init__(
        self,
        *,
        timeout_seconds: float = 3600.0,
        on_start: Callable[[str], Awaitable[None]] | None = None,
        on_complete: Callable[[ScenarioResult], Awaitable[None]] | None = None,
    ) -> None:
        if timeout_seconds <= 0:
            raise ValueError("timeout_seconds must be positive.")

        self._timeout_seconds = timeout_seconds
        self._on_start = on_start
        self._on_complete = on_complete

    async def run(self, scenario: Scenario) -> ScenarioResult:
        started = time.monotonic()

        if self._on_start:
            await self._on_start(scenario.name)

        try:
            await asyncio.wait_for(
                scenario.execute(),
                timeout=self._timeout_seconds,
            )
            result = ScenarioResult(
                name=scenario.name,
                duration_seconds=time.monotonic() - started,
                success=True,
            )
        except asyncio.CancelledError:
            logger.warning(
                "scenario_cancelled name=%s",
                scenario.name,
            )
            raise
        except Exception as exc:
            result = ScenarioResult(
                name=scenario.name,
                duration_seconds=time.monotonic() - started,
                success=False,
                error=f"{type(exc).__name__}: {exc}",
            )
            logger.exception(
                "scenario_failed name=%s",
                scenario.name,
            )

        if self._on_complete:
            await self._on_complete(result)

        return result

    async def run_many(
        self,
        scenarios: list[Scenario],
        *,
        fail_fast: bool = False,
    ) -> list[ScenarioResult]:
        if not scenarios:
            return []

        if fail_fast:
            results: list[ScenarioResult] = []
            for scenario in scenarios:
                result = await self.run(scenario)
                results.append(result)
                if not result.success:
                    break
            return results

        results = await asyncio.gather(
            *(self.run(scenario) for scenario in scenarios)
        )
        return list(results)