"""Simulator validation tests."""

from __future__ import annotations

import asyncio
import uuid
from dataclasses import dataclass

import pytest

from simulator.events.event_publisher import EventPublisher
from simulator.validation.event_validator import (
    EventValidationError,
    EventValidator,
)
from simulator.validation.scenario_validator import (
    ScenarioValidationError,
    ScenarioValidator,
)
from simulator.validation.state_validator import (
    StateValidationError,
    StateValidator,
)


def valid_event() -> dict[str, object]:
    return {
        "eventId": str(uuid.uuid4()),
        "eventType": "vehicle.state_updated",
        "eventVersion": 1,
        "occurredAt": "2026-01-01T00:00:00+00:00",
        "tenantId": str(uuid.uuid4()),
        "aggregate": {
            "type": "vehicle",
            "id": str(uuid.uuid4()),
        },
        "correlationId": str(uuid.uuid4()),
        "data": {},
    }


def test_event_validator_accepts_valid_event() -> None:
    EventValidator().validate(valid_event())


def test_event_validator_rejects_missing_fields() -> None:
    event = valid_event()
    del event["eventId"]

    with pytest.raises(EventValidationError):
        EventValidator().validate(event)


def test_event_validator_rejects_bool_version_and_naive_timestamp() -> None:
    validator = EventValidator()

    bool_event = valid_event()
    bool_event["eventVersion"] = True
    with pytest.raises(EventValidationError):
        validator.validate(bool_event)

    naive_event = valid_event()
    naive_event["occurredAt"] = "2026-01-01T00:00:00"
    with pytest.raises(EventValidationError):
        validator.validate(naive_event)


def test_scenario_validator_rejects_unknown_category() -> None:
    scenario = {
        "scenarioId": "example",
        "version": 1,
        "category": "unsupported",
        "description": "Invalid scenario",
    }

    with pytest.raises(ScenarioValidationError):
        ScenarioValidator().validate(scenario)


def test_scenario_validator_rejects_invalid_duration_and_entries() -> None:
    validator = ScenarioValidator()

    scenario = {
        "scenarioId": "example",
        "version": 1,
        "category": "peak",
        "description": "Valid base scenario",
        "durationSeconds": float("nan"),
    }
    with pytest.raises(ScenarioValidationError):
        validator.validate(scenario)

    scenario["durationSeconds"] = 60
    scenario["faults"] = ["not-an-object"]
    with pytest.raises(ScenarioValidationError):
        validator.validate(scenario)


def test_state_validator_rejects_invalid_soc() -> None:
    state = {
        "vehicleId": str(uuid.uuid4()),
        "socPercent": 101,
        "batteryCapacityKwh": 100,
        "maxChargePowerKw": 150,
    }

    with pytest.raises(StateValidationError):
        StateValidator().validate_vehicle(state)


def test_state_validator_rejects_bool_and_non_finite_values() -> None:
    validator = StateValidator()
    state = {
        "vehicleId": str(uuid.uuid4()),
        "socPercent": True,
        "batteryCapacityKwh": 100,
        "maxChargePowerKw": 150,
    }

    with pytest.raises(StateValidationError):
        validator.validate_vehicle(state)

    with pytest.raises(StateValidationError):
        validator.validate_power(
            actual_power_kw=float("inf"),
            maximum_power_kw=150,
        )


def test_state_validator_rejects_excessive_power() -> None:
    with pytest.raises(StateValidationError):
        StateValidator().validate_power(
            actual_power_kw=200,
            maximum_power_kw=150,
        )


@dataclass
class _FakeEvent:
    event_id: uuid.UUID
    event_type: str
    aggregate_id: uuid.UUID
    payload: dict[str, object]

    def as_dict(self) -> dict[str, object]:
        return dict(self.payload)


class _RecordingSink:
    def __init__(self) -> None:
        self.calls: list[tuple[str, str, bytes]] = []

    async def publish(self, topic: str, key: str, payload: bytes) -> None:
        self.calls.append((topic, key, payload))


def test_event_publisher_validates_topic_and_publishes_envelope() -> None:
    sink = _RecordingSink()
    publisher = EventPublisher(sink, validator=EventValidator())
    envelope = valid_event()
    event = _FakeEvent(
        event_id=uuid.UUID(str(envelope["eventId"])),
        event_type=str(envelope["eventType"]),
        aggregate_id=uuid.UUID(str(envelope["aggregate"]["id"])),  # type: ignore[index]
        payload=envelope,
    )

    with pytest.raises(ValueError):
        asyncio.run(publisher.publish(event, topic="   "))  # type: ignore[arg-type]

    published = asyncio.run(
        publisher.publish(event, topic="simulator.events", key="  custom-key  ")  # type: ignore[arg-type]
    )
    assert published.key == "custom-key"
    assert len(sink.calls) == 1