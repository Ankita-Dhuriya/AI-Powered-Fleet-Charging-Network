"""Creation of events matching the platform event envelope."""

from __future__ import annotations

import uuid
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import Any


@dataclass(frozen=True, slots=True)
class SimulatorEvent:
    event_id: uuid.UUID
    event_type: str
    event_version: int
    occurred_at: datetime
    tenant_id: uuid.UUID
    aggregate_type: str
    aggregate_id: uuid.UUID
    correlation_id: uuid.UUID
    causation_id: uuid.UUID | None
    data: dict[str, Any]

    def as_dict(self) -> dict[str, Any]:
        return {
            "eventId": str(self.event_id),
            "eventType": self.event_type,
            "eventVersion": self.event_version,
            "occurredAt": self.occurred_at.isoformat(),
            "tenantId": str(self.tenant_id),
            "aggregate": {
                "type": self.aggregate_type,
                "id": str(self.aggregate_id),
            },
            "correlationId": str(self.correlation_id),
            "causationId": (
                str(self.causation_id)
                if self.causation_id
                else None
            ),
            "data": self.data,
        }


class EventFactory:
    """Build immutable simulator events."""

    def __init__(self, event_version: int = 1) -> None:
        if event_version < 1:
            raise ValueError("event_version must be positive.")

        self._version = event_version

    def create(
        self,
        *,
        event_type: str,
        tenant_id: uuid.UUID,
        aggregate_type: str,
        aggregate_id: uuid.UUID,
        data: dict[str, Any],
        correlation_id: uuid.UUID | None = None,
        causation_id: uuid.UUID | None = None,
        event_id: uuid.UUID | None = None,
        occurred_at: datetime | None = None,
    ) -> SimulatorEvent:
        if not event_type.strip():
            raise ValueError("event_type cannot be blank.")
        if not aggregate_type.strip():
            raise ValueError("aggregate_type cannot be blank.")

        timestamp = occurred_at or datetime.now(timezone.utc)

        if timestamp.tzinfo is None:
            raise ValueError(
                "occurred_at must contain timezone information."
            )

        return SimulatorEvent(
            event_id=event_id or uuid.uuid4(),
            event_type=event_type,
            event_version=self._version,
            occurred_at=timestamp,
            tenant_id=tenant_id,
            aggregate_type=aggregate_type,
            aggregate_id=aggregate_id,
            correlation_id=correlation_id or uuid.uuid4(),
            causation_id=causation_id,
            data=dict(data),
        )