"""Ordered event-sequence construction."""

from __future__ import annotations

import uuid
from collections.abc import Iterable, Iterator

from .event_factory import SimulatorEvent


class EventSequence:
    """Maintain causally ordered events for one simulation flow."""

    def __init__(
        self,
        correlation_id: uuid.UUID | None = None,
    ) -> None:
        self._correlation_id = correlation_id or uuid.uuid4()
        self._events: list[SimulatorEvent] = []

    @property
    def correlation_id(self) -> uuid.UUID:
        return self._correlation_id

    @property
    def last_event_id(self) -> uuid.UUID | None:
        return self._events[-1].event_id if self._events else None

    def append(self, event: SimulatorEvent) -> None:
        if event.correlation_id != self._correlation_id:
            raise ValueError(
                "Event correlation ID does not match sequence."
            )

        if (
            self._events
            and event.occurred_at < self._events[-1].occurred_at
        ):
            raise ValueError(
                "Events cannot be appended out of chronological order."
            )

        self._events.append(event)

    def __iter__(self) -> Iterator[SimulatorEvent]:
        return iter(self._events)

    def __len__(self) -> int:
        return len(self._events)

    def snapshot(self) -> tuple[SimulatorEvent, ...]:
        return tuple(self._events)

    @classmethod
    def from_events(
        cls,
        events: Iterable[SimulatorEvent],
    ) -> "EventSequence":
        events = list(events)

        if not events:
            return cls()

        sequence = cls(events[0].correlation_id)

        for event in events:
            sequence.append(event)

        return sequence