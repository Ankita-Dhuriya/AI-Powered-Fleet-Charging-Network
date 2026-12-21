"""Thread-safe simulator metrics collection."""

from __future__ import annotations

import threading
import time
from dataclasses import dataclass, field


@dataclass(frozen=True, slots=True)
class MetricsSnapshot:
    """Immutable point-in-time metrics."""

    started_at: float
    elapsed_seconds: float
    events_generated: int
    events_published: int
    events_failed: int
    events_duplicated: int
    bytes_published: int
    latency_count: int
    latency_sum_ms: float
    latency_max_ms: float
    custom_counters: dict[str, int]

    @property
    def publish_success_rate(self) -> float:
        attempted = (
            self.events_published
            + self.events_failed
        )

        return (
            self.events_published / attempted
            if attempted
            else 1.0
        )

    @property
    def average_latency_ms(self) -> float:
        return (
            self.latency_sum_ms / self.latency_count
            if self.latency_count
            else 0.0
        )


class MetricsCollector:
    """Concurrent in-process metrics collector."""

    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._started_at = time.monotonic()
        self._events_generated = 0
        self._events_published = 0
        self._events_failed = 0
        self._events_duplicated = 0
        self._bytes_published = 0
        self._latency_count = 0
        self._latency_sum_ms = 0.0
        self._latency_max_ms = 0.0
        self._custom_counters: dict[str, int] = {}

    def increment_generated(self, count: int = 1) -> None:
        self._increment("_events_generated", count)

    def increment_published(
        self,
        count: int = 1,
        bytes_count: int = 0,
    ) -> None:
        if count < 0 or bytes_count < 0:
            raise ValueError("Metric increments cannot be negative.")

        with self._lock:
            self._events_published += count
            self._bytes_published += bytes_count

    def increment_failed(self, count: int = 1) -> None:
        self._increment("_events_failed", count)

    def increment_duplicated(self, count: int = 1) -> None:
        self._increment("_events_duplicated", count)

    def observe_latency(self, milliseconds: float) -> None:
        if milliseconds < 0:
            raise ValueError("Latency cannot be negative.")

        with self._lock:
            self._latency_count += 1
            self._latency_sum_ms += milliseconds
            self._latency_max_ms = max(
                self._latency_max_ms,
                milliseconds,
            )

    def increment_custom(
        self,
        name: str,
        count: int = 1,
    ) -> None:
        if not name.strip():
            raise ValueError("Metric name cannot be blank.")
        if count < 0:
            raise ValueError("Metric increment cannot be negative.")

        with self._lock:
            self._custom_counters[name] = (
                self._custom_counters.get(name, 0) + count
            )

    def snapshot(self) -> MetricsSnapshot:
        with self._lock:
            return MetricsSnapshot(
                started_at=self._started_at,
                elapsed_seconds=time.monotonic() - self._started_at,
                events_generated=self._events_generated,
                events_published=self._events_published,
                events_failed=self._events_failed,
                events_duplicated=self._events_duplicated,
                bytes_published=self._bytes_published,
                latency_count=self._latency_count,
                latency_sum_ms=self._latency_sum_ms,
                latency_max_ms=self._latency_max_ms,
                custom_counters=dict(self._custom_counters),
            )

    def _increment(self, attribute: str, count: int) -> None:
        if count < 0:
            raise ValueError("Metric increment cannot be negative.")

        with self._lock:
            setattr(
                self,
                attribute,
                getattr(self, attribute) + count,
            )