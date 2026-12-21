"""Failure-injection primitives for simulator scenarios."""

from .database_failure import DatabaseFailure
from .duplicate_events import DuplicateEventsFailure
from .grid_api_failure import GridApiFailure
from .kafka_failure import KafkaFailure
from .network_latency import NetworkLatencyFailure
from .price_api_failure import PriceApiFailure
from .station_failure import StationFailure

__all__ = [
    "DatabaseFailure",
    "DuplicateEventsFailure",
    "GridApiFailure",
    "KafkaFailure",
    "NetworkLatencyFailure",
    "PriceApiFailure",
    "StationFailure",
]