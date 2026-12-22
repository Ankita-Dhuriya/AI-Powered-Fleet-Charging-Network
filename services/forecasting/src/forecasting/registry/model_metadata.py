from __future__ import annotations

from dataclasses import dataclass
from datetime import datetime, timezone


@dataclass(frozen=True)
class ModelMetadata:
    name: str
    version: str
    artifact_path: str
    feature_schema_version: str
    trained_at: datetime
    metrics: dict[str, float]

    def __post_init__(self) -> None:
        if not self.name.strip():
            raise ValueError("Model name is required.")

        if not self.version.strip():
            raise ValueError("Model version is required.")

        if self.trained_at.tzinfo is None:
            raise ValueError(
                "trained_at must be timezone-aware.",
            )

    @property
    def age_days(self) -> float:
        now = datetime.now(timezone.utc)
        return max(
            0.0,
            (now - self.trained_at).total_seconds() / 86400,
        )