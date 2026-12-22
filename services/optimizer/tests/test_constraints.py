from optimizer.domain.schedule import ScheduleConstraint, ScheduleWindow


def test_schedule_window_rejects_invalid_range() -> None:
    try:
        ScheduleWindow(start_minute=120, end_minute=60)
        assert False
    except ValueError:
        assert True


def test_constraint_has_positive_limit() -> None:
    constraint = ScheduleConstraint(
        constraint_id="grid-1",
        name="grid-cap",
        maximum_kw=250.0,
    )

    assert constraint.maximum_kw == 250.0