from __future__ import annotations

import argparse
from pathlib import Path

import joblib
import numpy as np

from forecasting.models.anomaly_model import AnomalyModel


def train(output: Path) -> None:
    rng = np.random.default_rng(42)

    features = rng.normal(
        0,
        1,
        size=(1000, 6),
    )

    model = AnomalyModel().fit(features)

    output.parent.mkdir(
        parents=True,
        exist_ok=True,
    )

    joblib.dump(model, output)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("models/anomaly.joblib"),
    )

    train(parser.parse_args().output)


if __name__ == "__main__":
    main()