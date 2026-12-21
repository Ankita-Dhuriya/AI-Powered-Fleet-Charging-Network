export type StationStatus =
  | "available"
  | "occupied"
  | "offline"
  | "maintenance"
  | "faulted";

export type ConnectorStatus =
  | "available"
  | "occupied"
  | "reserved"
  | "offline"
  | "faulted";

export interface Connector {
  id: string;
  connectorType: string;
  maxPowerKw: number;
  status: ConnectorStatus | string;
}

export interface Station {
  id: string;
  depotId: string;
  name: string;
  status: StationStatus | string;
  connectorCount: number;
  connectors?: Connector[];
}

export interface StationUtilization {
  stationId: string;
  utilizationPercent: number;
  energyDeliveredKwh: number;
  chargingSessions: number;
}