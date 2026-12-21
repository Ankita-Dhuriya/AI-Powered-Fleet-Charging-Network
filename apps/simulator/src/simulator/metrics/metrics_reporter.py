"""Human-readable simulator metrics reporting."""

from __future__ import annotations

import logging
from dataclasses import dataclass

from .metrics_collector import MetricsSnapshot


@dataclass(frozen=True, slots=True)
class MetricsReporter:
    """Render periodic simulator metrics."""

    logger: logging.Logger

    @classmethod
    def create(
        cls,
        name: str = "simulator.metrics",
    ) -> "MetricsReporter":
        return cls(logging.getLogger(name))

    def report(
        self,
        snapshot: MetricsSnapshot,
    ) -> None:
        self.logger.info(
            (
                "simulation_metrics "
                "elapsed=%.2fs "
                "generated=%d "
                "published=%d "
                "failed=%d "
                "duplicated=%d "
                "bytes=%d "
                "success_rate=%.4f "
                "avg_latency_ms=%.2f "
                "max_latency_ms=%.2f"
            ),
            snapshot.elapsed_seconds,
            snapshot.events_generated,
            snapshot.events_published,
            snapshot.events_failed,
            snapshot.events_duplicated,
            snapshot.bytes_published,
            snapshot.publish_success_rate,
            snapshot.average_latency_ms,
            snapshot.latency_max_ms,
        )

        for name, value in sorted(
            snapshot.custom_counters.items()
        ):
            self.logger.info(
                "simulation_metric counter=%s value=%d",
                name,
                value,
            )