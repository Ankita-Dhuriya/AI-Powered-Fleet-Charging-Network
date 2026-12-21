"""Tests for simulator entity generators."""

from __future__ import annotations

import random

from simulator.generators.depot_generator import DepotGenerator
from simulator.generators.fleet_generator import FleetGenerator
from simulator.generators.telemetry_generator import TelemetryGenerator
from simulator.generators.tenant_generator import TenantGenerator
from simulator.generators.vehicle_generator import VehicleGenerator


def test_tenant_generation_is_deterministic() -> None:
    first = TenantGenerator(random.Random(42)).generate(3)
    second = TenantGenerator(random.Random(42)).generate(3)

    assert first == second
    assert len(first) == 3
    assert len({tenant.id for tenant in first}) == 3


def test_fleet_generation_preserves_tenant() -> None:
    tenants = [
        tenant.id
        for tenant in TenantGenerator(random.Random(1)).generate(2)
    ]

    fleets = FleetGenerator(random.Random(2)).generate(
        tenants,
        fleets_per_tenant=2,
    )

    assert len(fleets) == 4
    assert {fleet.tenant_id for fleet in fleets} == set(tenants)


def test_vehicle_state_is_bounded() -> None:
    tenants = [
        tenant.id
        for tenant in TenantGenerator(random.Random(1)).generate(1)
    ]

    fleets = FleetGenerator(random.Random(2)).generate(
        tenants,
        fleets_per_tenant=1,
    )

    vehicles = VehicleGenerator(random.Random(3)).generate(
        [(fleet.tenant_id, fleet.id) for fleet in fleets],
        count=20,
    )

    assert len(vehicles) == 20

    for vehicle in vehicles:
        assert 0 <= vehicle.soc_percent <= 100
        assert vehicle.battery_capacity_kwh > 0
        assert vehicle.max_charge_power_kw > 0


def test_telemetry_is_bounded() -> None:
    tenant_id = TenantGenerator(random.Random(1)).generate(1)[0].id
    vehicle_id = VehicleGenerator(random.Random(2)).generate(
        [(tenant_id, tenant_id)],
        1,
    )[0].id

    telemetry = TelemetryGenerator(random.Random(3)).generate(
        [(tenant_id, vehicle_id)]
    )[0]

    assert 0 <= telemetry.soc_percent <= 100
    assert telemetry.speed_kph >= 0
    assert 20 <= telemetry.battery_temperature_c <= 48