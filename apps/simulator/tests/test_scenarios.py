"""Tests for simulator scenarios."""

from __future__ import annotations

import pytest

from simulator.scenarios.emergency import EmergencyScenario
from simulator.scenarios.overnight import OvernightScenario


@pytest.mark.asyncio
async def test_emergency_scenario_emits_configured_rates() -> None:
    calls: list[tuple[float, float]] = []

    async def emit(
        requests: float,
        telemetry: float,
    ) -> None:
        calls.append((requests, telemetry))

    scenario = EmergencyScenario(
        emit,
        config=__import__(
            "simulator.scenarios.emergency",
            fromlist=["EmergencyScenarioConfig"],
        ).EmergencyScenarioConfig(
            duration_seconds=1,
            tick_seconds=1,
            requests_per_second=100,
            telemetry_per_second=200,
        ),
    )

    await scenario.execute()

    assert calls == [(100, 200)]


@pytest.mark.asyncio
async def test_overnight_scenario_has_low_stable_load() -> None:
    calls: list[tuple[float, float]] = []

    async def emit(
        requests: float,
        telemetry: float,
    ) -> None:
        calls.append((requests, telemetry))

    scenario = OvernightScenario(
        emit,
        config=__import__(
            "simulator.scenarios.overnight",
            fromlist=["OvernightScenarioConfig"],
        ).OvernightScenarioConfig(
            duration_seconds=2,
            tick_seconds=1,
        ),
    )

    await scenario.execute()

    assert len(calls) == 2
    assert all(requests == 3 for requests, _ in calls)
    assert all(telemetry == 10 for _, telemetry in calls)