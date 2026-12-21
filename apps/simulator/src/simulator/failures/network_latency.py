"""Network latency injection."""

from __future__ import annotations

import asyncio
import random


class NetworkLatencyFailure:
    """Inject bounded latency with optional jitter."""

    def __init__(
        self,
        rng: random.Random,
        latency_ms: float = 250.0,
        jitter_ms: float = 50.0,
    ) -> None:
        if latency_ms < 0 or jitter_ms < 0:
            raise ValueError(
                "Latency and jitter cannot be negative."
            )

        self._rng = rng
        self._latency_ms = latency_ms
        self._jitter_ms = jitter_ms

    def sample_delay_seconds(self) -> float:
        delay_ms = max(
            0.0,
            self._latency_ms
            + self._rng.uniform(
                -self._jitter_ms,
                self._jitter_ms,
            ),
        )

        return delay_ms / 1_000.0

    async def apply(self) -> None:
        await asyncio.sleep(self.sample_delay_seconds())