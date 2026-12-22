from __future__ import annotations

from pathlib import Path
from typing import Any

import joblib


class ModelLoader:
    """Loads trusted serialized artifacts from a controlled directory."""

    def __init__(self, allowed_root: str) -> None:
        self.allowed_root = Path(
            allowed_root,
        ).resolve()

    def load(self, artifact_path: str) -> Any:
        path = Path(artifact_path).resolve()

        if self.allowed_root not in path.parents and path != self.allowed_root:
            raise ValueError(
                "Model artifact is outside the configured model directory.",
            )

        if not path.is_file():
            raise FileNotFoundError(
                f"Model artifact not found: {path}",
            )

        return joblib.load(path)