from optimizer.optimization.schedule_validator import ScheduleValidator


def test_schedule_validator_accepts_valid_schedule() -> None:
    result = ScheduleValidator().validate(
        schedule_kw=[10.0, 20.0],
        capacity_kw=30.0,
    )

    assert result.valid
    assert result.violations == []


def test_schedule_validator_detects_capacity_violation() -> None:
    result = ScheduleValidator().validate(
        schedule_kw=[20.0, 20.0],
        capacity_kw=30.0,
    )

    assert not result.valid
    assert result.violations