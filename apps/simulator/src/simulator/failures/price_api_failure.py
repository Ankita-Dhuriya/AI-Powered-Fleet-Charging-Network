"""Electricity pricing API failure injection."""

from __future__ import annotations

import random


class PriceApiFailure:
    """Simulate intermittent pricing-service failures."""

    def __init__(
        self,
        rng: random.Random,
        probability: float = 1.0,
    ) -> None:
        if not 0 <= probability <= 1:
            raise ValueError(
                "probability must be between 0 and 1."
            )

        self._rng = rng
        self._probability = probability

    def execute(self) -> None:
        if self._rng.random() < self._probability:
            raise ConnectionError(
                "Simulated pricing API outage."
            )