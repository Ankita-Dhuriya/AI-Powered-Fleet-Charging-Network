export type ChargingSessionStatus =
  | "requested"
  | "scheduled"
  | "active"
  | "completed"
  | "cancelled"
  | "failed";

export interface ChargingSession {
  id: string;
  tenantId: string;
  vehicleId: string;
  stationId: string;
  connectorId: string;
  status: ChargingSessionStatus;
  requestedEnergyKwh: number;
  deliveredEnergyKwh: number;
  startedAt?: string;
  completedAt?: string;
}

export interface ChargingRequirement {
  id: string;
  vehicleId: string;
  targetSocPercent: number;
  requiredEnergyKwh: number;
  earliestStartTime: string;
  deadline: string;
  priority: number;
}

export interface ChargingScheduleAssignment {
  id: string;
  scheduleId: string;
  vehicleId: string;
  stationId: string;
  connectorId: string;
  startTime: string;
  endTime: string;
  powerKw: number;
  energyKwh: number;
}