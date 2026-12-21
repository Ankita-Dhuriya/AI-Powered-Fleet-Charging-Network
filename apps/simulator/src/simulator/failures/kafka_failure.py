"""Kafka failure injection."""

from __future__ import annotations

from dataclasses import dataclass


@dataclass(slots=True)
class KafkaFailure:
    """Simulate broker or producer availability failures."""

    unavailable: bool = True
    error_message: str = "Simulated Kafka broker outage."

    def enable(self) -> None:
        self.unavailable = True

    def disable(self) -> None:
        self.unavailable = False

    def publish(self) -> None:
        if self.unavailable:
            raise ConnectionError(self.error_message)