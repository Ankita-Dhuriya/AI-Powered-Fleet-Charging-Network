from __future__ import annotations

from dataclasses import dataclass, field

from forecasting.registry.model_metadata import ModelMetadata


@dataclass
class ModelRegistry:
    """In-process registry abstraction for immutable model metadata."""

    _models: dict[str, dict[str, ModelMetadata]] = field(
        default_factory=dict,
    )

    def register(
        self,
        metadata: ModelMetadata,
    ) -> None:
        versions = self._models.setdefault(
            metadata.name,
            {},
        )

        if metadata.version in versions:
            raise ValueError(
                f"Model already registered: "
                f"{metadata.name}:{metadata.version}"
            )

        versions[metadata.version] = metadata

    def get(
        self,
        name: str,
        version: str | None = None,
    ) -> ModelMetadata:
        versions = self._models.get(name)

        if not versions:
            raise KeyError(f"Unknown model: {name}")

        if version is not None:
            try:
                return versions[version]
            except KeyError as exc:
                raise KeyError(
                    f"Unknown model version: {name}:{version}",
                ) from exc

        return max(
            versions.values(),
            key=lambda item: item.version,
        )