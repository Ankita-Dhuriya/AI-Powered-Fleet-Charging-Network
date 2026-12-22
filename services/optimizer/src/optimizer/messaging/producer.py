from __future__ import annotations

import json
import logging
from collections.abc import Mapping
from typing import Any, Protocol

LOGGER = logging.getLogger(__name__)


class MessagePublisher(Protocol):
    """Transport abstraction implemented by the Kafka integration layer."""

    def publish(
        self,
        *,
        topic: str,
        key: str,
        payload: bytes,
        headers: Mapping[str, str],
    ) -> None:
        ...


class OptimizationEventProducer:
    """Publishes optimizer domain events through an injected transport."""

    def __init__(
        self,
        *,
        publisher: MessagePublisher,
    ) -> None:
        self._publisher = publisher

    def publish(
        self,
        *,
        topic: str,
        key: str,
        event: Mapping[str, Any],
    ) -> None:
        if not topic.strip():
            raise ValueError("topic must not be blank")

        if not key.strip():
            raise ValueError("key must not be blank")

        self._validate_event(event)

        payload = json.dumps(
            event,
            separators=(",", ":"),
            ensure_ascii=False,
            sort_keys=True,
        ).encode("utf-8")

        event_id = str(event["eventId"])
        correlation_id = str(event["correlationId"])

        self._publisher.publish(
            topic=topic,
            key=key,
            payload=payload,
            headers={
                "event-type": str(event["eventType"]),
                "event-version": str(event["eventVersion"]),
                "event-id": event_id,
                "correlation-id": correlation_id,
                "content-type": "application/json",
            },
        )

        LOGGER.info(
            "Published optimizer event topic=%s eventType=%s eventId=%s",
            topic,
            event["eventType"],
            event_id,
        )

    @staticmethod
    def _validate_event(event: Mapping[str, Any]) -> None:
        required = (
            "eventId",
            "eventType",
            "eventVersion",
            "occurredAt",
            "tenantId",
            "aggregate",
            "correlationId",
            "data",
        )

        missing = [
            field
            for field in required
            if field not in event
        ]

        if missing:
            raise ValueError(
                f"Optimizer event is missing required fields: {missing}"
            )

        if not isinstance(event["aggregate"], Mapping):
            raise ValueError("aggregate must be an object")

        if not isinstance(event["data"], Mapping):
            raise ValueError("data must be an object")