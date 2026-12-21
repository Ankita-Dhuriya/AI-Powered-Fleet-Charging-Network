import { apiClient } from "./apiClient";

export interface DashboardSummary {
  fleetCount: number;
  vehicleCount: number;
  activeChargingSessions: number;
  availableConnectors: number;
  energyDeliveredKwh: number;
  averageUtilizationPercent: number;
}

export interface FleetSummary {
  fleetId: string;
  fleetName: string;
  vehicleCount: number;
  activeVehicles: number;
  averageSocPercent: number;
  chargingVehicles: number;
}

export const analyticsApi = {
  getDashboard(
    signal?: AbortSignal,
  ): Promise<DashboardSummary> {
    return apiClient.get<DashboardSummary>(
      "/analytics/dashboard",
      signal,
    );
  },

  getFleetSummary(
    signal?: AbortSignal,
  ): Promise<FleetSummary[]> {
    return apiClient.get<FleetSummary[]>(
      "/analytics/fleet-summary",
      signal,
    );
  },
};