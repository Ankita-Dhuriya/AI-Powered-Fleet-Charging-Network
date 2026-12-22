from __future__ import annotations

import json
import logging
from collections.abc import Callable, Mapping
from typing import Any

LOGGER = logging.getLogger(__name__)


class OptimizationEventConsumer:
    """
    Framework-independent optimizer event consumer.

    The transport layer is deliberately injected so the optimization domain
    does not depend directly on a Kafka client implementation.
    """

    def __init__(
        self,
        *,
        handler: Callable[[Mapping[str, Any]], None],
    ) -> None:
        self._handler = handler

    def handle_message(
        self,
        payload: bytes | str | Mapping[str, Any],
    ) -> None:
        event = self._decode(payload)

        event_type = event.get("eventType")
        if not isinstance(event_type, str) or not event_type.strip():
            raise ValueError("Event must contain a non-empty eventType")

        event_id = event.get("eventId")
        if not isinstance(event_id, str) or not event_id.strip():
            raise ValueError("Event must contain a non-empty eventId")

        LOGGER.info(
            "Processing optimizer event eventType=%s eventId=%s",
            event_type,
            event_id,
        )

        self._handler(event)

    @staticmethod
    def _decode(
        payload: bytes | str | Mapping[str, Any],
    ) -> Mapping[str, Any]:
        if isinstance(payload, Mapping):
            return payload

        if isinstance(payload, bytes):
            payload = payload.decode("utf-8")

        if not isinstance(payload, str) or not payload.strip():
            raise ValueError("Event payload must not be empty")

        try:
            decoded = json.loads(payload)
        except json.JSONDecodeError as exc:
            raise ValueError("Event payload is not valid JSON") from exc

        if not isinstance(decoded, dict):
            raise ValueError("Event payload must be a JSON object")

        return decoded