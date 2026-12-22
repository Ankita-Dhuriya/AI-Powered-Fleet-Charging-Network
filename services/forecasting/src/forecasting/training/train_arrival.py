from __future__ import annotations

import argparse
from pathlib import Path

import joblib
import numpy as np

from forecasting.models.arrival_model import ArrivalModel


def train(output: Path) -> None:
    rng = np.random.default_rng(42)

    features = rng.normal(
        0,
        1,
        size=(500, 4),
    )

    target = np.maximum(
        30 + features[:, 0] * 5 + rng.normal(0, 3, 500),
        1,
    )

    model = ArrivalModel().fit(
        features,
        target,
    )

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
        default=Path("models/arrival.joblib"),
    )

    train(parser.parse_args().output)


if __name__ == "__main__":
    main()