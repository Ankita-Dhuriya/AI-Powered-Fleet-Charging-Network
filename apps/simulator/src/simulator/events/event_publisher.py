"""Asynchronous event publication abstraction."""

from __future__ import annotations

import asyncio
import json
import logging
from dataclasses import dataclass
from typing import Protocol

from simulator.validation.event_validator import EventValidator

from .event_factory import SimulatorEvent


logger = logging.getLogger(__name__)


class EventSink(Protocol):
    """External event transport contract."""

    async def publish(
        self,
        topic: str,
        key: str,
        payload: bytes,
    ) -> None:
        ...


@dataclass(frozen=True, slots=True)
class PublishedEvent:
    event_id: str
    topic: str
    key: str


class EventPublisher:
    """Serialize and publish simulator events."""

    def __init__(
        self,
        sink: EventSink,
        *,
        max_concurrency: int = 100,
        validator: EventValidator | None = None,
    ) -> None:
        if isinstance(max_concurrency, bool) or max_concurrency < 1:
            raise ValueError(
                "max_concurrency must be positive."
            )

        self._sink = sink
        self._semaphore = asyncio.Semaphore(max_concurrency)
        self._validator = validator

    async def publish(
        self,
        event: SimulatorEvent,
        topic: str,
        key: str | None = None,
    ) -> PublishedEvent:
        if not isinstance(topic, str) or not topic.strip():
            raise ValueError("topic must be a non-empty string.")

        envelope = event.as_dict()
        if self._validator is not None:
            self._validator.validate(envelope)

        resolved_key = (
            key.strip()
            if isinstance(key, str) and key.strip()
            else str(event.aggregate_id)
        )
        event_id = str(event.event_id)

        payload = json.dumps(
            envelope,
            separators=(",", ":"),
            ensure_ascii=False,
        ).encode("utf-8")

        async with self._semaphore:
            await self._sink.publish(
                topic=topic,
                key=resolved_key,
                payload=payload,
            )

        logger.debug(
            "simulator_event_published event_id=%s type=%s topic=%s",
            event_id,
            event.event_type,
            topic,
        )

        return PublishedEvent(
            event_id=event_id,
            topic=topic,
            key=resolved_key,
        )