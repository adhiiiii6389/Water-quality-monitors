export interface LineMetric {
  lineId: number;
  lineName: string;
  location: string;
  latestPh: number;
  latestTurbidity: number;
  latestConductivity: number;
  phAlert: boolean;
  turbidityAlert: boolean;
  conductivityAlert: boolean;
  healthOk: boolean;
  lastReading: string | null;
}

export interface DashboardStatus {
  lines: LineMetric[];
  activeIncidentCount: number;
  totalSensorCount: number;
  systemTime: string;
}
