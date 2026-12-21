"""Simulator validation tests."""

from __future__ import annotations

import uuid

import pytest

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


def test_scenario_validator_rejects_unknown_category() -> None:
    scenario = {
        "scenarioId": "example",
        "version": 1,
        "category": "unsupported",
        "description": "Invalid scenario",
    }

    with pytest.raises(ScenarioValidationError):
        ScenarioValidator().validate(scenario)


def test_state_validator_rejects_invalid_soc() -> None:
    state = {
        "vehicleId": str(uuid.uuid4()),
        "socPercent": 101,
        "batteryCapacityKwh": 100,
        "maxChargePowerKw": 150,
    }

    with pytest.raises(StateValidationError):
        StateValidator().validate_vehicle(state)


def test_state_validator_rejects_excessive_power() -> None:
    with pytest.raises(StateValidationError):
        StateValidator().validate_power(
            actual_power_kw=200,
            maximum_power_kw=150,
        )