export interface ReadingDTO {
  sensorId: number;
  ph: number;
  turbidity: number;
  conductivity: number;
}

export interface HistoricalDay {
  day: string;
  avgPh: number;
  avgTurbidity: number;
  avgConductivity: number;
}
