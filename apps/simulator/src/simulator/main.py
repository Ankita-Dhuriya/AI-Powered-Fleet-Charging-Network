"""Command-line entry point for the fleet charging simulator."""

from __future__ import annotations

import argparse
import asyncio
import json
import logging
import signal
import sys
from pathlib import Path
from typing import Any

from simulator.config.scenario_config import ScenarioConfig
from simulator.config.settings import SimulatorSettings


def configure_logging(log_level: str) -> None:
    """Configure application logging."""
    logging.basicConfig(
        level=getattr(logging, log_level.upper(), logging.INFO),
        format=(
            "%(asctime)s %(levelname)s "
            "%(name)s %(message)s"
        ),
    )


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="AI Fleet Charging Network simulator",
    )

    parser.add_argument(
        "--scenario",
        type=Path,
        help="Path to a JSON/YAML scenario file or scenario directory.",
    )
    parser.add_argument(
        "--traffic-mode",
        choices=("normal", "peak", "burst", "failure"),
        default="normal",
    )
    parser.add_argument(
        "--duration",
        type=int,
        default=None,
        help="Simulation duration in seconds.",
    )
    parser.add_argument(
        "--seed",
        type=int,
        default=None,
        help="Deterministic random seed.",
    )
    parser.add_argument(
        "--log-level",
        default=None,
    )

    return parser.parse_args()


def load_scenario(path: Path) -> dict[str, Any]:
    """Load one scenario document."""
    if not path.exists():
        raise FileNotFoundError(f"Scenario does not exist: {path}")

    if path.is_dir():
        raise ValueError(
            "A single scenario file is required by the simulator entry point."
        )

    if path.suffix.lower() == ".json":
        return json.loads(path.read_text(encoding="utf-8"))

    if path.suffix.lower() in {".yaml", ".yml"}:
        import yaml

        data = yaml.safe_load(path.read_text(encoding="utf-8"))
        if not isinstance(data, dict):
            raise ValueError(f"Scenario must contain an object: {path}")
        return data

    raise ValueError(
        f"Unsupported scenario format: {path.suffix}"
    )


async def run_simulation(
    settings: SimulatorSettings,
    scenario: ScenarioConfig | None,
    stop_event: asyncio.Event,
) -> None:
    """
    Execute the simulation lifecycle.

    Concrete generators and publishers are intentionally injected by
    the simulator implementation in subsequent modules.
    """
    logger = logging.getLogger(__name__)

    logger.info(
        "simulator_started mode=%s duration=%s seed=%s",
        settings.traffic_mode,
        settings.duration_seconds,
        settings.random_seed,
    )

    try:
        await asyncio.wait_for(
            stop_event.wait(),
            timeout=settings.duration_seconds,
        )
    except asyncio.TimeoutError:
        pass
    finally:
        logger.info(
            "simulator_stopped scenario=%s",
            scenario.scenario_id if scenario else None,
        )


def install_signal_handlers(stop_event: asyncio.Event) -> None:
    """Install graceful shutdown handlers where supported."""
    loop = asyncio.get_running_loop()

    def request_shutdown() -> None:
        logging.getLogger(__name__).info(
            "shutdown_signal_received",
        )
        stop_event.set()

    for sig in (signal.SIGINT, signal.SIGTERM):
        try:
            loop.add_signal_handler(sig, request_shutdown)
        except (NotImplementedError, RuntimeError):
            signal.signal(
                sig,
                lambda _signum, _frame: stop_event.set(),
            )


async def async_main(args: argparse.Namespace) -> int:
    settings = SimulatorSettings(
        traffic_mode=args.traffic_mode,
        duration_seconds=(
            args.duration
            if args.duration is not None
            else SimulatorSettings().duration_seconds
        ),
        random_seed=(
            args.seed
            if args.seed is not None
            else SimulatorSettings().random_seed
        ),
        log_level=(
            args.log_level
            if args.log_level is not None
            else SimulatorSettings().log_level
        ),
    )

    configure_logging(settings.log_level)

    scenario = None

    if args.scenario:
        document = load_scenario(args.scenario)
        scenario = ScenarioConfig.model_validate(document)

    stop_event = asyncio.Event()
    install_signal_handlers(stop_event)

    await run_simulation(
        settings=settings,
        scenario=scenario,
        stop_event=stop_event,
    )

    return 0


def main() -> int:
    """Run the simulator CLI."""
    args = parse_args()

    try:
        return asyncio.run(async_main(args))
    except KeyboardInterrupt:
        return 130
    except Exception as exc:
        logging.basicConfig(level=logging.ERROR)
        logging.getLogger(__name__).exception(
            "simulator_failed: %s",
            exc,
        )
        return 1


if __name__ == "__main__":
    sys.exit(main())