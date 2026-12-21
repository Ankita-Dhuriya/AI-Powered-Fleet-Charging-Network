"""Metrics export implementations."""

from __future__ import annotations

import json
from pathlib import Path
from typing import TextIO

from .metrics_collector import MetricsSnapshot


class MetricsExporter:
    """Export simulator metrics to durable machine-readable formats."""

    def to_dict(
        self,
        snapshot: MetricsSnapshot,
    ) -> dict[str, object]:
        return {
            "elapsedSeconds": round(
                snapshot.elapsed_seconds,
                3,
            ),
            "eventsGenerated": snapshot.events_generated,
            "eventsPublished": snapshot.events_published,
            "eventsFailed": snapshot.events_failed,
            "eventsDuplicated": snapshot.events_duplicated,
            "bytesPublished": snapshot.bytes_published,
            "publishSuccessRate": round(
                snapshot.publish_success_rate,
                6,
            ),
            "averageLatencyMs": round(
                snapshot.average_latency_ms,
                3,
            ),
            "maxLatencyMs": round(
                snapshot.latency_max_ms,
                3,
            ),
            "customCounters": snapshot.custom_counters,
        }

    def json(
        self,
        snapshot: MetricsSnapshot,
        *,
        indent: int | None = 2,
    ) -> str:
        return json.dumps(
            self.to_dict(snapshot),
            indent=indent,
            sort_keys=True,
        )

    def write_json(
        self,
        snapshot: MetricsSnapshot,
        destination: Path,
    ) -> None:
        destination.parent.mkdir(
            parents=True,
            exist_ok=True,
        )

        temporary = destination.with_suffix(
            destination.suffix + ".tmp"
        )

        temporary.write_text(
            self.json(snapshot),
            encoding="utf-8",
        )

        temporary.replace(destination)

    def write_prometheus(
        self,
        snapshot: MetricsSnapshot,
        stream: TextIO,
    ) -> None:
        metrics = self.to_dict(snapshot)

        stream.write(
            "# TYPE simulator_events_generated counter\n"
            f"simulator_events_generated "
            f"{metrics['eventsGenerated']}\n"
        )

        stream.write(
            "# TYPE simulator_events_published counter\n"
            f"simulator_events_published "
            f"{metrics['eventsPublished']}\n"
        )

        stream.write(
            "# TYPE simulator_events_failed counter\n"
            f"simulator_events_failed "
            f"{metrics['eventsFailed']}\n"
        )

        stream.write(
            "# TYPE simulator_events_duplicated counter\n"
            f"simulator_events_duplicated "
            f"{metrics['eventsDuplicated']}\n"
        )

        stream.write(
            "# TYPE simulator_bytes_published counter\n"
            f"simulator_bytes_published "
            f"{metrics['bytesPublished']}\n"
        )

        stream.write(
            "# TYPE simulator_average_latency_ms gauge\n"
            f"simulator_average_latency_ms "
            f"{metrics['averageLatencyMs']}\n"
        )

        stream.write(
            "# TYPE simulator_max_latency_ms gauge\n"
            f"simulator_max_latency_ms "
            f"{metrics['maxLatencyMs']}\n"
        )