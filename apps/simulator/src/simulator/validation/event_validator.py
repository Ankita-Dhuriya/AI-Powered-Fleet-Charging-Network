"""Validation of generated platform events."""

from __future__ import annotations

from collections.abc import Mapping
from datetime import datetime
from typing import Any
from uuid import UUID


class EventValidationError(ValueError):
    """Raised when a simulator event violates its envelope contract."""


class EventValidator:
    """Validate common event-envelope invariants."""

    REQUIRED_FIELDS = {
        "eventId",
        "eventType",
        "eventVersion",
        "occurredAt",
        "tenantId",
        "aggregate",
        "correlationId",
        "data",
    }

    def validate(
        self,
        event: Mapping[str, Any],
    ) -> None:
        if not isinstance(event, Mapping):
            raise EventValidationError("event must be an object.")

        missing = self.REQUIRED_FIELDS - event.keys()
        if missing:
            raise EventValidationError(
                f"Missing required event fields: {sorted(missing)}"
            )

        self._uuid(event["eventId"], "eventId")
        self._uuid(event["tenantId"], "tenantId")
        self._uuid(event["correlationId"], "correlationId")

        event_type = event["eventType"]
        if not isinstance(event_type, str) or not event_type.strip():
            raise EventValidationError(
                "eventType must be a non-empty string."
            )

        event_version = event["eventVersion"]
        if (
            isinstance(event_version, bool)
            or not isinstance(event_version, int)
            or event_version < 1
        ):
            raise EventValidationError(
                "eventVersion must be a positive integer."
            )

        occurred_at_raw = event["occurredAt"]
        if not isinstance(occurred_at_raw, str) or not occurred_at_raw.strip():
            raise EventValidationError(
                "occurredAt must be an ISO-8601 timestamp."
            )

        try:
            occurred_at = datetime.fromisoformat(
                occurred_at_raw.replace("Z", "+00:00")
            )
        except ValueError as exc:
            raise EventValidationError(
                "occurredAt must be an ISO-8601 timestamp."
            ) from exc

        if occurred_at.tzinfo is None or occurred_at.utcoffset() is None:
            raise EventValidationError(
                "occurredAt must include timezone information."
            )

        aggregate = event["aggregate"]
        if not isinstance(aggregate, Mapping):
            raise EventValidationError("aggregate must be an object.")

        aggregate_type = aggregate.get("type")
        if not isinstance(aggregate_type, str) or not aggregate_type.strip():
            raise EventValidationError("aggregate.type is required.")

        self._uuid(aggregate.get("id"), "aggregate.id")

        if not isinstance(event["data"], Mapping):
            raise EventValidationError("data must be an object.")

        causation_id = event.get("causationId")
        if causation_id is not None:
            self._uuid(causation_id, "causationId")

    @staticmethod
    def _uuid(value: Any, field: str) -> None:
        if value is None or isinstance(value, bool):
            raise EventValidationError(f"{field} must be a valid UUID.")
        try:
            UUID(str(value))
        except (ValueError, TypeError, AttributeError) as exc:
            raise EventValidationError(
                f"{field} must be a valid UUID."
            ) from exc