"""Asynchronous event publication abstraction."""

from __future__ import annotations

import asyncio
import logging
from dataclasses import dataclass
from typing import Protocol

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
    ) -> None:
        if max_concurrency < 1:
            raise ValueError(
                "max_concurrency must be positive."
            )

        self._sink = sink
        self._semaphore = asyncio.Semaphore(max_concurrency)

    async def publish(
        self,
        event: SimulatorEvent,
        topic: str,
        key: str | None = None,
    ) -> PublishedEvent:
        import json

        payload = json.dumps(
            event.as_dict(),
            separators=(",", ":"),
            ensure_ascii=False,
        ).encode("utf-8")

        async with self._semaphore:
            await self._sink.publish(
                topic=topic,
                key=key or str(event.aggregate_id),
                payload=payload,
            )

        logger.debug(
            "simulator_event_published event_id=%s type=%s topic=%s",
            event.event_id,
            event.event_type,
            topic,
        )

        return PublishedEvent(
            event_id=str(event.event_id),
            topic=topic,
            key=key or str(event.aggregate_id),
        )