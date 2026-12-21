export type FleetStatus =
  | "active"
  | "inactive"
  | "maintenance";

export interface Fleet {
  id: string;
  tenantId: string;
  name: string;
  status: FleetStatus | string;
  vehicleCount: number;
}

export interface FleetSummary {
  fleetId: string;
  fleetName: string;
  vehicleCount: number;
  activeVehicles: number;
  averageSocPercent: number;
  chargingVehicles: number;
}

export interface Depot {
  id: string;
  tenantId: string;
  name: string;
  latitude: number;
  longitude: number;
  maxPowerKw: number;
}