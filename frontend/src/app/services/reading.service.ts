import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { HistoricalDay, ReadingDTO } from '../models/reading.model';

@Injectable({ providedIn: 'root' })
export class ReadingService {
  constructor(private readonly api: ApiService) {}

  ingest(lineId: number, reading: ReadingDTO): Observable<{ reading: unknown; violations: unknown[] }> {
    return this.api.post<{ reading: unknown; violations: unknown[] }>(`/lines/${lineId}/readings`, reading);
  }

  getHistory(lineId: number, days: number): Observable<HistoricalDay[]> {
    return this.api.get<HistoricalDay[]>(`/lines/${lineId}/historical?days=${days}`);
  }
}
