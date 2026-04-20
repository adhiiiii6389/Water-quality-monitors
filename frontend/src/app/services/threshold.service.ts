import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Threshold } from '../models/threshold.model';

@Injectable({ providedIn: 'root' })
export class ThresholdService {
  constructor(private readonly api: ApiService) {}

  getByLine(lineId: number): Observable<Threshold> {
    return this.api.get<Threshold>(`/lines/${lineId}/thresholds`);
  }

  update(lineId: number, threshold: Threshold): Observable<Threshold> {
    return this.api.put<Threshold>(`/lines/${lineId}/thresholds`, threshold);
  }
}
