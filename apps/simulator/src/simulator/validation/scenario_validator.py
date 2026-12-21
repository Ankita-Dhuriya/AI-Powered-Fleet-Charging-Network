"""Validation of simulator scenario configuration."""

from __future__ import annotations

from collections.abc import Mapping
from typing import Any


class ScenarioValidationError(ValueError):
    """Raised when scenario configuration is invalid."""


class ScenarioValidator:
    """Validate scenario definitions before execution."""

    REQUIRED_FIELDS = {
        "scenarioId",
        "version",
        "category",
        "description",
    }

    VALID_CATEGORIES = {
        "normal",
        "peak",
        "burst",
        "emergency",
        "failure",
    }

    def validate(
        self,
        scenario: Mapping[str, Any],
    ) -> None:
        missing = self.REQUIRED_FIELDS - scenario.keys()

        if missing:
            raise ScenarioValidationError(
                f"Missing scenario fields: {sorted(missing)}"
            )

        scenario_id = scenario["scenarioId"]
        if (
            not isinstance(scenario_id, str)
            or not scenario_id.strip()
        ):
            raise ScenarioValidationError(
                "scenarioId must be a non-empty string."
            )

        version = scenario["version"]
        if not isinstance(version, int) or version < 1:
            raise ScenarioValidationError(
                "version must be a positive integer."
            )

        category = scenario["category"]
        if category not in self.VALID_CATEGORIES:
            raise ScenarioValidationError(
                f"Unsupported scenario category: {category}"
            )

        description = scenario["description"]
        if (
            not isinstance(description, str)
            or not description.strip()
        ):
            raise ScenarioValidationError(
                "description must be a non-empty string."
            )

        duration = scenario.get("durationSeconds")
        if duration is not None:
            if (
                not isinstance(duration, (int, float))
                or duration <= 0
            ):
                raise ScenarioValidationError(
                    "durationSeconds must be positive."
                )

        faults = scenario.get("faults", [])
        if not isinstance(faults, list):
            raise ScenarioValidationError(
                "faults must be an array."
            )

        actions = scenario.get("actions", [])
        if not isinstance(actions, list):
            raise ScenarioValidationError(
                "actions must be an array."
            )