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
        missing = self.REQUIRED_FIELDS - event.keys()

        if missing:
            raise EventValidationError(
                f"Missing required event fields: "
                f"{sorted(missing)}"
            )

        self._uuid(event["eventId"], "eventId")
        self._uuid(event["tenantId"], "tenantId")
        self._uuid(event["correlationId"], "correlationId")

        if not isinstance(event["eventType"], str) or not event[
            "eventType"
        ].strip():
            raise EventValidationError(
                "eventType must be a non-empty string."
            )

        if (
            not isinstance(event["eventVersion"], int)
            or event["eventVersion"] < 1
        ):
            raise EventValidationError(
                "eventVersion must be a positive integer."
            )

        try:
            occurred_at = datetime.fromisoformat(
                str(event["occurredAt"]).replace(
                    "Z",
                    "+00:00",
                )
            )
        except ValueError as exc:
            raise EventValidationError(
                "occurredAt must be an ISO-8601 timestamp."
            ) from exc

        if occurred_at.tzinfo is None:
            raise EventValidationError(
                "occurredAt must include timezone information."
            )

        aggregate = event["aggregate"]

        if not isinstance(aggregate, Mapping):
            raise EventValidationError(
                "aggregate must be an object."
            )

        if not aggregate.get("type"):
            raise EventValidationError(
                "aggregate.type is required."
            )

        self._uuid(aggregate.get("id"), "aggregate.id")

        if not isinstance(event["data"], Mapping):
            raise EventValidationError(
                "data must be an object."
            )

        causation_id = event.get("causationId")
        if causation_id is not None:
            self._uuid(causation_id, "causationId")

    @staticmethod
    def _uuid(value: Any, field: str) -> None:
        try:
            UUID(str(value))
        except (ValueError, TypeError, AttributeError) as exc:
            raise EventValidationError(
                f"{field} must be a valid UUID."
            ) from exc