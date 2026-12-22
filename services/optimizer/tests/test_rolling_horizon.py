from optimizer.optimization.rolling_horizon import RollingHorizonConfig, RollingHorizonOptimizer


def test_rolling_horizon_produces_windows() -> None:
    optimizer = RollingHorizonOptimizer(
        RollingHorizonConfig(
            horizon_minutes=60,
            step_minutes=15,
        )
    )

    windows = optimizer.windows(start_minute=0, end_minute=60)

    assert len(windows) == 4
    assert windows[0].start_minute == 0
    assert windows[-1].end_minute == 60