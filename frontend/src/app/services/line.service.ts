import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Line } from '../models/line.model';

@Injectable({ providedIn: 'root' })
export class LineService {
  constructor(private readonly api: ApiService) {}

  getAll(): Observable<Line[]> {
    return this.api.get<Line[]>('/lines');
  }

  getById(id: number): Observable<Line> {
    return this.api.get<Line>(`/lines/${id}`);
  }

  create(line: Partial<Line>): Observable<Line> {
    return this.api.post<Line>('/lines', line);
  }

  update(id: number, line: Partial<Line>): Observable<Line> {
    return this.api.put<Line>(`/lines/${id}`, line);
  }

  delete(id: number): Observable<void> {
    return this.api.delete<void>(`/lines/${id}`);
  }
}
