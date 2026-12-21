export type VehicleStatus =
  | "available"
  | "in_service"
  | "charging"
  | "idle"
  | "maintenance"
  | "offline";

export interface Vehicle {
  id: string;
  fleetId: string;
  status: VehicleStatus | string;
  batteryCapacityKwh: number;
  socPercent: number;
  maxChargePowerKw: number;
  latitude?: number;
  longitude?: number;
}

export interface VehicleTelemetry {
  vehicleId: string;
  timestamp: string;
  socPercent: number;
  batteryTemperatureC: number;
  speedKph: number;
  latitude: number;
  longitude: number;
  odometerKm: number;
}

export interface VehicleReadiness {
  vehicleId: string;
  ready: boolean;
  socPercent: number;
  requiredSocPercent: number;
  nextDepartureTime?: string;
  riskLevel: "low" | "medium" | "high";
}