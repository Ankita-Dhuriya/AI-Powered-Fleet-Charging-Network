"""Traffic-profile implementations for the simulator."""

from .burst import BurstTraffic
from .normal import NormalTraffic
from .peak import PeakTraffic

__all__ = [
    "BurstTraffic",
    "NormalTraffic",
    "PeakTraffic",
]