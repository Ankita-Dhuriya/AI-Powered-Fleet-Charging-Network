"""Telemetry-generation tests."""

from __future__ import annotations

import random
import uuid

from simulator.generators.telemetry_generator import TelemetryGenerator


def test_telemetry_contains_vehicle_identity() -> None:
    tenant_id = uuid.uuid4()
    vehicle_id = uuid.uuid4()

    telemetry = TelemetryGenerator(
        random.Random(42)
    ).generate(
        [(tenant_id, vehicle_id)]
    )[0]

    assert telemetry.tenant_id == tenant_id
    assert telemetry.vehicle_id == vehicle_id
    assert telemetry.timestamp.tzinfo is not None


def test_telemetry_is_reproducible() -> None:
    tenant_id = uuid.uuid4()
    vehicle_id = uuid.uuid4()

    first = TelemetryGenerator(
        random.Random(99)
    ).generate([(tenant_id, vehicle_id)])

    second = TelemetryGenerator(
        random.Random(99)
    ).generate([(tenant_id, vehicle_id)])

    assert first == second