"""Grid API failure injection."""

from __future__ import annotations

from dataclasses import dataclass


@dataclass(slots=True)
class GridApiFailure:
    """Simulate unavailable or degraded grid API behavior."""

    failure_rate: float = 1.0
    timeout_seconds: float = 10.0

    def __post_init__(self) -> None:
        if not 0 <= self.failure_rate <= 1:
            raise ValueError(
                "failure_rate must be between 0 and 1."
            )
        if self.timeout_seconds < 0:
            raise ValueError(
                "timeout_seconds cannot be negative."
            )

    def should_fail(self, random_value: float) -> bool:
        if not 0 <= random_value <= 1:
            raise ValueError("random_value must be in [0, 1].")

        return random_value < self.failure_rate

    def execute(self, random_value: float) -> None:
        if self.should_fail(random_value):
            raise TimeoutError(
                f"Simulated grid API timeout "
                f"after {self.timeout_seconds:.1f}s."
            )