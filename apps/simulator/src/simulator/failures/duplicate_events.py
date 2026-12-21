"""Duplicate-event failure injection."""

from __future__ import annotations

import random
from typing import TypeVar


T = TypeVar("T")


class DuplicateEventsFailure:
    """Duplicate selected events according to a probability."""

    def __init__(
        self,
        rng: random.Random,
        probability: float = 0.1,
        copies: int = 2,
    ) -> None:
        if not 0 <= probability <= 1:
            raise ValueError(
                "probability must be between 0 and 1."
            )
        if copies < 2:
            raise ValueError("copies must be at least 2.")

        self._rng = rng
        self._probability = probability
        self._copies = copies

    def apply(self, event: T) -> list[T]:
        if self._rng.random() >= self._probability:
            return [event]

        return [event] * self._copies