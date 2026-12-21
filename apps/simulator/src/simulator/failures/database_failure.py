"""Database failure injection."""

from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timedelta, timezone


@dataclass(slots=True)
class DatabaseFailure:
    """Temporarily make database operations fail."""

    duration_seconds: float
    started_at: datetime | None = None

    def __post_init__(self) -> None:
        if self.duration_seconds <= 0:
            raise ValueError("duration_seconds must be positive.")

    def start(self) -> None:
        self.started_at = datetime.now(timezone.utc)

    def active(self, now: datetime | None = None) -> bool:
        if self.started_at is None:
            return False

        now = now or datetime.now(timezone.utc)

        return now < (
            self.started_at
            + timedelta(seconds=self.duration_seconds)
        )

    def execute(self) -> None:
        if self.active():
            raise ConnectionError(
                "Simulated database outage."
            )