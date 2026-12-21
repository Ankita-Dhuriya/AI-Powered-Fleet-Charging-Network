"""Tests for simulator failure injection."""

from __future__ import annotations

import random
import uuid

import pytest

from simulator.failures.database_failure import DatabaseFailure
from simulator.failures.duplicate_events import DuplicateEventsFailure
from simulator.failures.network_latency import NetworkLatencyFailure
from simulator.failures.station_failure import StationFailure


def test_database_failure_starts_inactive_then_fails() -> None:
    failure = DatabaseFailure(duration_seconds=10)

    assert failure.active() is False

    failure.start()

    assert failure.active() is True

    with pytest.raises(ConnectionError):
        failure.execute()


def test_duplicate_events_can_duplicate() -> None:
    failure = DuplicateEventsFailure(
        random.Random(1),
        probability=1.0,
        copies=3,
    )

    event = object()
    result = failure.apply(event)

    assert len(result) == 3
    assert all(item is event for item in result)


def test_station_failure_lifecycle() -> None:
    rng = random.Random(42)
    failure = StationFailure(rng)

    station_id = uuid.uuid4()

    assert failure.is_failed(station_id) is False

    failure.fail(station_id)
    assert failure.is_failed(station_id) is True

    failure.recover(station_id)
    assert failure.is_failed(station_id) is False


@pytest.mark.asyncio
async def test_network_latency_is_non_negative() -> None:
    failure = NetworkLatencyFailure(
        random.Random(42),
        latency_ms=100,
        jitter_ms=200,
    )

    assert failure.sample_delay_seconds() >= 0
    await failure.apply()