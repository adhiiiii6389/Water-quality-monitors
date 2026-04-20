import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { SensorDTO } from '../models/sensor.model';

@Injectable({ providedIn: 'root' })
export class SensorService {
  constructor(private readonly api: ApiService) {}

  getByLine(lineId: number): Observable<SensorDTO[]> {
    return this.api.get<SensorDTO[]>(`/lines/${lineId}/sensors`);
  }

  create(lineId: number, sensor: Partial<SensorDTO>): Observable<SensorDTO> {
    return this.api.post<SensorDTO>(`/lines/${lineId}/sensors`, sensor);
  }
}
