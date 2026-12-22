from __future__ import annotations

from dataclasses import dataclass
from typing import Any, Sequence

from optimizer.domain.station import Station
from optimizer.domain.vehicle import Vehicle


@dataclass(frozen=True, slots=True)
class OptimizationProblem:
    vehicles: list[Any]
    stations: list[Any]
    grid_limit_kw: float

    def __post_init__(self) -> None:
        if self.grid_limit_kw <= 0:
            raise ValueError("grid_limit_kw must be positive")


class OptimizationProblemBuilder:
    """Converts API/domain inputs into an immutable solver problem."""

    def build(
        self,
        *,
        vehicles: Sequence[Any],
        stations: Sequence[Any],
        grid_limit_kw: float,
    ) -> OptimizationProblem:
        if grid_limit_kw <= 0:
            raise ValueError("grid_limit_kw must be positive")

        normalized_vehicles = [
            self._normalize_vehicle(vehicle)
            for vehicle in vehicles
        ]

        normalized_stations = [
            self._normalize_station(station)
            for station in stations
        ]

        return OptimizationProblem(
            vehicles=normalized_vehicles,
            stations=normalized_stations,
            grid_limit_kw=float(grid_limit_kw),
        )

    @staticmethod
    def _normalize_vehicle(vehicle: Any) -> Any:
        if isinstance(vehicle, Vehicle):
            return vehicle

        if isinstance(vehicle, dict):
            return Vehicle(
                vehicle_id=str(vehicle["vehicle_id"]),
                battery_capacity_kwh=float(vehicle["battery_capacity_kwh"]),
                current_soc_percent=float(vehicle["current_soc_percent"]),
                target_soc_percent=float(vehicle["target_soc_percent"]),
                departure_minute=int(vehicle["departure_minute"]),
                required_energy_kwh=float(vehicle["required_energy_kwh"]),
            )

        return vehicle

    @staticmethod
    def _normalize_station(station: Any) -> Any:
        if isinstance(station, Station):
            return station

        if isinstance(station, dict):
            return Station(
                station_id=str(station["station_id"]),
                available_power_kw=float(station["available_power_kw"]),
                connector_count=int(station["connector_count"]),
            )

        return station